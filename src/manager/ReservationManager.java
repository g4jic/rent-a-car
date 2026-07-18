package manager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import enums.ReservationStatus;
import models.Rental;
import models.Reservation;
import models.Vehicle;
import utils.AppSettings;

public class ReservationManager {

	protected ArrayList<Reservation> rezervacije;
	protected static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy.");

	public ReservationManager() {
		this.rezervacije = new ArrayList<>();
	}

	public void load() {
		String fajl = AppSettings.getInstance().getBasePath() + "reservations.csv";
		try {
			List<String> linije = Files.readAllLines(Paths.get(fajl));
			boolean sacuvajPonovo = false;
			for (String linija : linije) {
				if (linija.trim().isEmpty()) continue;
				String[] delovi = linija.split(";");
				int id = Integer.parseInt(delovi[0]);
				int klijentId = Integer.parseInt(delovi[1]);
				int modelId = Integer.parseInt(delovi[2]);
				LocalDate datumKreiranja = LocalDate.parse(delovi[3], formatter);
				LocalDate datumPreuzimanja = LocalDate.parse(delovi[4], formatter);
				LocalDate datumVracanja = LocalDate.parse(delovi[5], formatter);
				ReservationStatus status = ReservationStatus.valueOf(delovi[6]);
				double cenaNajma = Double.parseDouble(delovi[7]);
				String dodatneUsluge = delovi.length > 8 ? delovi[8] : "";
				double cenaDodatnihUsluga = delovi.length > 9 ? Double.parseDouble(delovi[9]) : 0.0;
				double kazna = delovi.length > 10 ? Double.parseDouble(delovi[10]) : 0.0;
				if (status == ReservationStatus.PENDING && datumPreuzimanja.isBefore(LocalDate.now())) {
					status = ReservationStatus.REJECTED;
					sacuvajPonovo = true;
				}
				
				rezervacije.add(new Reservation(id, klijentId, modelId, datumKreiranja, datumPreuzimanja, datumVracanja, status, cenaNajma, dodatneUsluge, cenaDodatnihUsluga, kazna));
			}
			if (sacuvajPonovo) {
				save();
			}
		} catch (IOException e) {
			System.out.println("Greska pri ucitavanju rezervacija.");
		}
	}

	public void save() {
		String fajl = AppSettings.getInstance().getBasePath() + "reservations.csv";
		ArrayList<String> linije = new ArrayList<>();
		for (Reservation r : rezervacije) {
			linije.add(r.toString());
		}
		try {
			Files.write(Paths.get(fajl), linije);
		} catch (IOException e) {
			System.out.println("Greska pri cuvanju rezervacija: " + e.getMessage());
		}
	}

	public int generisiId() {
		int maxId = 0;
		for (Reservation r : rezervacije) {
			if (r.getId() > maxId) {
				maxId = r.getId();
			}
		}
		return maxId + 1;
	}

	public void add(Reservation r) {
		r.setId(generisiId());
		rezervacije.add(r);
		save();
	}

	public void edit(Reservation r) {
		for (int i = 0; i < rezervacije.size(); i++) {
			if (rezervacije.get(i).getId() == r.getId()) {
				rezervacije.set(i, r);
				break;
			}
		}
		save();
	}

	public Reservation findById(int id) {
		for (Reservation r : rezervacije) {
			if (r.getId() == id) {
				return r;
			}
		}
		return null;
	}

	public ArrayList<Reservation> getRezervacijeKlijenta(int klijentId) {
		ArrayList<Reservation> rezultat = new ArrayList<>();
		for (Reservation r : rezervacije) {
			if (r.getKlijentId() == klijentId) {
				rezultat.add(r);
			}
		}
		return rezultat;
	}

	public ArrayList<Reservation> getRezervacijeNaCekanju() {
		ArrayList<Reservation> rezultat = new ArrayList<>();
		for (Reservation r : rezervacije) {
			if (r.getStatus() == ReservationStatus.PENDING) {
				rezultat.add(r);
			}
		}
		return rezultat;
	}

	public void kreirajRezervaciju(int klijentId, int modelId, LocalDate datumPreuzimanja, LocalDate datumVracanja, String dodatneUsluge, double cenaNajma, double cenaDodatnihUsluga) {
		Reservation r = new Reservation(generisiId(), klijentId, modelId, LocalDate.now(), datumPreuzimanja, datumVracanja, ReservationStatus.PENDING, cenaNajma, dodatneUsluge, cenaDodatnihUsluga, 0.0);
		rezervacije.add(r);
		save();
	}

	public void delete(int id) {
		rezervacije.removeIf(r -> r.getId() == id);
		save();
	}



	public void potvrdi(int id) {
		Reservation r = findById(id);
		if (r != null) {
			r.setStatus(ReservationStatus.CONFIRMED);
			save();
		}
	}

	public void odbij(int id) {
		Reservation r = findById(id);
		if (r != null) {
			r.setStatus(ReservationStatus.REJECTED);
			save();
		}
	}

	public void otkazi(int id) {
		Reservation r = findById(id);
		if (r != null) {
			r.setStatus(ReservationStatus.CANCELLED);
			save();
		}
	}

	public void proveriIstekleRezervacije() {
		LocalDate danas = LocalDate.now();
		boolean menjano = false;
		for (Reservation r : rezervacije) {
			if (r.getStatus() == ReservationStatus.PENDING && !r.getDatumPreuzimanja().isAfter(danas)) {
				r.setStatus(ReservationStatus.REJECTED);
				menjano = true;
			}
		}
		if (menjano) {
			save();
		}
	}

	public boolean jeDostupanModel(int modelId, LocalDate od_datum, LocalDate do_datum, ArrayList<Vehicle> svaVozila, ArrayList<Rental> izdavanja) {
		int ukupnoVozila = 0;
		for (Vehicle v : svaVozila) {
			if (v.getModelId() == modelId) {
				ukupnoVozila++;
			}
		}
		if (ukupnoVozila == 0) return false;

		int zauzetaVozila = 0;
		for (Reservation r : rezervacije) {
			if (r.getModelId() == modelId && (r.getStatus() == ReservationStatus.CONFIRMED || r.getStatus() == ReservationStatus.PENDING)) {
				if (!(r.getDatumVracanja().isBefore(od_datum) || r.getDatumPreuzimanja().isAfter(do_datum))) {
					zauzetaVozila++;
				}
			}
		}
		return zauzetaVozila < ukupnoVozila;
	}

	public ArrayList<Reservation> getRezervacije() {
		return rezervacije;
	}
}

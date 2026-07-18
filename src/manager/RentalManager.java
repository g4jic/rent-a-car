package manager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import models.Rental;
import utils.AppSettings;

public class RentalManager {

	protected ArrayList<Rental> izdavanja;
	protected static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy.");

	public RentalManager() {
		this.izdavanja = new ArrayList<>();
	}

	public void load() {
		String fajl = AppSettings.getInstance().getBasePath() + "rentals.csv";
		try {
			List<String> linije = Files.readAllLines(Paths.get(fajl));
			for (String linija : linije) {
				if (linija.trim().isEmpty()) continue;
				String[] delovi = linija.split(";");
				int id = Integer.parseInt(delovi[0]);
				int rezervacijaId = Integer.parseInt(delovi[1]);
				int voziloId = Integer.parseInt(delovi[2]);
				int agentId = Integer.parseInt(delovi[3]);
				LocalDate datumIzdavanja = LocalDate.parse(delovi[4], formatter);
				double kmPreuzimanje = Double.parseDouble(delovi[5]);
				LocalDate datumVracanja = delovi[6].isEmpty() ? null : LocalDate.parse(delovi[6], formatter);
				double kmVracanje = Double.parseDouble(delovi[7]);
				String dodatneUslugeIzdavanje = delovi.length > 8 ? delovi[8] : "";
				double cenaDodatnihUslugaIzdavanje = delovi.length > 9 ? Double.parseDouble(delovi[9]) : 0.0;
				
				izdavanja.add(new Rental(id, rezervacijaId, voziloId, agentId, datumIzdavanja, kmPreuzimanje, datumVracanja, kmVracanje, dodatneUslugeIzdavanje, cenaDodatnihUslugaIzdavanje));
			}
		} catch (IOException e) {
			System.out.println("Greska pri ucitavanju izdavanja.");
		}
	}

	public void save() {
		String fajl = AppSettings.getInstance().getBasePath() + "rentals.csv";
		ArrayList<String> linije = new ArrayList<>();
		for (Rental i : izdavanja) {
			linije.add(i.toString());
		}
		try {
			Files.write(Paths.get(fajl), linije);
		} catch (IOException e) {
			System.out.println("Greska pri cuvanju izdavanja: " + e.getMessage());
		}
	}

	public void delete(int id) {
		izdavanja.removeIf(i -> i.getId() == id);
		save();
	}

	public void edit(Rental izmenjeno) {
		for (int k = 0; k < izdavanja.size(); k++) {
			if (izdavanja.get(k).getId() == izmenjeno.getId()) {
				izdavanja.set(k, izmenjeno);
				break;
			}
		}
		save();
	}

	public int generisiId() {
		int maxId = 0;
		for (Rental i : izdavanja) {
			if (i.getId() > maxId) {
				maxId = i.getId();
			}
		}
		return maxId + 1;
	}

	public void add(Rental i) {
		i.setId(generisiId());
		izdavanja.add(i);
		save();
	}

	public Rental findById(int id) {
		for (Rental i : izdavanja) {
			if (i.getId() == id) {
				return i;
			}
		}
		return null;
	}

	public Rental pronadjiPoRezervaciji(int rezervacijaId) {
		for (Rental i : izdavanja) {
			if (i.getRezervacijaId() == rezervacijaId) {
				return i;
			}
		}
		return null;
	}

	public void izdajVozilo(int rezervacijaId, int voziloId, int agentId, double kmPreuzimanje, String dodatneUsluge, double cenaDodatnih) {
		Rental i = new Rental(generisiId(), rezervacijaId, voziloId, agentId, LocalDate.now(), kmPreuzimanje, null, 0.0, dodatneUsluge, cenaDodatnih);
		izdavanja.add(i);
		save();
	}

	public void vratiVozilo(int izdavanjeId, double kmVracanje, LocalDate datumVracanja) {
		Rental i = findById(izdavanjeId);
		if (i != null) {
			i.setDatumVracanja(datumVracanja);
			i.setKmVracanje(kmVracanje);
			save();
		}
	}

	public ArrayList<Rental> getAktivnaIzdavanja() {
		ArrayList<Rental> rezultat = new ArrayList<>();
		for (Rental i : izdavanja) {
			if (i.getDatumVracanja() == null) {
				rezultat.add(i);
			}
		}
		return rezultat;
	}

	public ArrayList<Rental> getIzdavanjaAgenta(int agentId) {
		ArrayList<Rental> rezultat = new ArrayList<>();
		for (Rental i : izdavanja) {
			if (i.getAgentId() == agentId) {
				rezultat.add(i);
			}
		}
		return rezultat;
	}

	public ArrayList<Rental> getIzdavanja() {
		return izdavanja;
	}
}

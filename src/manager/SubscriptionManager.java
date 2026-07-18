package manager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import models.Subscription;
import utils.AppSettings;

public class SubscriptionManager {

	protected ArrayList<Subscription> pretplate;
	protected static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy.");

	public SubscriptionManager() {
		this.pretplate = new ArrayList<>();
	}

	public void load() {
		String fajl = AppSettings.getInstance().getBasePath() + "subscriptions.csv";
		try {
			List<String> linije = Files.readAllLines(Paths.get(fajl));
			for (String linija : linije) {
				if (linija.trim().isEmpty()) continue;
				String[] delovi = linija.split(";");
				int id = Integer.parseInt(delovi[0]);
				int klijentId = Integer.parseInt(delovi[1]);
				LocalDate datumPocetka = LocalDate.parse(delovi[2], formatter);
				LocalDate datumKraja = LocalDate.parse(delovi[3], formatter);
				double cena = Double.parseDouble(delovi[4]);
				enums.RequestStatus status;
				if (delovi[5].equals("true")) {
					status = enums.RequestStatus.ODOBRENA;
				} else if (delovi[5].equals("false")) {
					status = enums.RequestStatus.REJECTED;
				} else {
					status = enums.RequestStatus.valueOf(delovi[5]);
				}
				
				pretplate.add(new Subscription(id, klijentId, datumPocetka, datumKraja, cena, status));
			}
		} catch (IOException e) {
			System.out.println("Greska pri ucitavanju pretplata.");
		}
	}

	public void save() {
		String fajl = AppSettings.getInstance().getBasePath() + "subscriptions.csv";
		ArrayList<String> linije = new ArrayList<>();
		for (Subscription p : pretplate) {
			linije.add(p.toString());
		}
		try {
			Files.write(Paths.get(fajl), linije);
		} catch (IOException e) {
			System.out.println("Greska pri cuvanju pretplata: " + e.getMessage());
		}
	}

	public int generisiId() {
		int maxId = 0;
		for (Subscription p : pretplate) {
			if (p.getId() > maxId) {
				maxId = p.getId();
			}
		}
		return maxId + 1;
	}

	public void add(Subscription p) {
		p.setId(generisiId());
		pretplate.add(p);
		save();
	}

	public void edit(Subscription izmenjena) {
		for (int i = 0; i < pretplate.size(); i++) {
			if (pretplate.get(i).getId() == izmenjena.getId()) {
				pretplate.set(i, izmenjena);
				break;
			}
		}
		save();
	}



	public Subscription findById(int id) {
		for (Subscription p : pretplate) {
			if (p.getId() == id) {
				return p;
			}
		}
		return null;
	}

	public void delete(int id) {
		Subscription p = findById(id);
		if (p != null) {
			pretplate.remove(p);
			save();
		}
	}

	public ArrayList<Subscription> getPretplateKlijenta(int klijentId) {
		ArrayList<Subscription> rezultat = new ArrayList<>();
		for (Subscription p : pretplate) {
			if (p.getKlijentId() == klijentId) {
				rezultat.add(p);
			}
		}
		return rezultat;
	}
	
	public Subscription getAktivnaPretplata(int klijentId) {
		for (Subscription p : pretplate) {
			if (p.getKlijentId() == klijentId && p.getStatus() == enums.RequestStatus.ODOBRENA && !p.jeIstekla()) {
				return p;
			}
		}
		return null;
	}
	
	public void podnesiZahtevZaPretplatu(int klijentId, double cena) {
		models.Customer k = (models.Customer) ManagerFactory.getInstance().getKorisnikManager().findById(klijentId);
		enums.RequestStatus status = enums.RequestStatus.PENDING;
		if (k != null && k.getLateReturnsCount() > 5) {
			status = enums.RequestStatus.REJECTED;
		}
		
		LocalDate danas = LocalDate.now();
		Subscription p = new Subscription(generisiId(), klijentId, danas, danas.plusYears(1), cena, status);
		pretplate.add(p);
		save();
	}
	
	public void promeniStatus(int pretplataId, enums.RequestStatus noviStatus) {
		Subscription p = findById(pretplataId);
		if (p != null) {
			p.setStatus(noviStatus);
			if (noviStatus == enums.RequestStatus.ODOBRENA) {
				for (Subscription stara : pretplate) {
					if (stara.getKlijentId() == p.getKlijentId() && stara.getId() != p.getId() && stara.getStatus() == enums.RequestStatus.ODOBRENA) {
						stara.setStatus(enums.RequestStatus.REJECTED);
					}
				}
			}
			save();
		}
	}

	public ArrayList<Subscription> getPretplate() {
		return pretplate;
	}
}

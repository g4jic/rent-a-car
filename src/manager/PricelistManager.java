package manager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import models.PricelistItem;
import utils.AppSettings;

public class PricelistManager {

	protected ArrayList<PricelistItem> stavke;
	protected static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy.");

	public PricelistManager() {
		this.stavke = new ArrayList<>();
	}

	public void load() {
		String fajl = AppSettings.getInstance().getBasePath() + "pricelist.csv";
		try {
			List<String> linije = Files.readAllLines(Paths.get(fajl));
			for (String linija : linije) {
				if (linija.trim().isEmpty()) continue;
				String[] delovi = linija.split(";");
				int id = Integer.parseInt(delovi[0]);
				String tip = delovi[1];
				double cena = Double.parseDouble(delovi[2]);
				LocalDate datumPocetka = LocalDate.parse(delovi[3], formatter);
				LocalDate datumKraja = LocalDate.parse(delovi[4], formatter);
				
				stavke.add(new PricelistItem(id, tip, cena, datumPocetka, datumKraja));
			}
		} catch (IOException e) {
			System.out.println("Greska pri ucitavanju cenovnika.");
		}
	}

	public void save() {
		String fajl = AppSettings.getInstance().getBasePath() + "pricelist.csv";
		ArrayList<String> linije = new ArrayList<>();
		for (PricelistItem s : stavke) {
			linije.add(s.toString());
		}
		try {
			Files.write(Paths.get(fajl), linije);
		} catch (IOException e) {
			System.out.println("Greska pri cuvanju cenovnika: " + e.getMessage());
		}
	}

	public int generisiId() {
		int maxId = 0;
		for (PricelistItem s : stavke) {
			if (s.getId() > maxId) {
				maxId = s.getId();
			}
		}
		return maxId + 1;
	}

	public void add(PricelistItem s) {
		s.setId(generisiId());
		stavke.add(s);
		save();
	}

	public void edit(PricelistItem s) {
		for (int i = 0; i < stavke.size(); i++) {
			if (stavke.get(i).getId() == s.getId()) {
				stavke.set(i, s);
				break;
			}
		}
		save();
	}

	public void delete(int id) {
		for (int i = 0; i < stavke.size(); i++) {
			if (stavke.get(i).getId() == id) {
				stavke.remove(i);
				break;
			}
		}
		save();
	}

	public PricelistItem findById(int id) {
		for (PricelistItem s : stavke) {
			if (s.getId() == id) {
				return s;
			}
		}
		return null;
	}
	
	public double getVazecaCena(String tip) {
		for (PricelistItem s : stavke) {
			if (s.getTip().equals(tip) && s.jeVazeca()) {
				return s.getCena();
			}
		}
		return 0.0;
	}

	public ArrayList<PricelistItem> getStavke() {
		return stavke;
	}
}

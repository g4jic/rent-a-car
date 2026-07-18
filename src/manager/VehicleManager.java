package manager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import enums.VehicleStatus;
import models.Rental;
import models.Vehicle;
import utils.AppSettings;

public class VehicleManager {

	protected ArrayList<Vehicle> vozila;

	public VehicleManager() {
		this.vozila = new ArrayList<>();
	}

	public void load() {
		String fajl = AppSettings.getInstance().getBasePath() + "vehicles.csv";
		try {
			List<String> linije = Files.readAllLines(Paths.get(fajl));
			for (String linija : linije) {
				if (linija.trim().isEmpty()) continue;
				String[] delovi = linija.split(";");
				int id = Integer.parseInt(delovi[0]);
				int modelId = Integer.parseInt(delovi[1]);
				String registarskaOznaka = delovi[2];
				VehicleStatus status = VehicleStatus.valueOf(delovi[3]);
				double kilometraza = Double.parseDouble(delovi[4]);
				
				vozila.add(new Vehicle(id, modelId, registarskaOznaka, status, kilometraza));
			}
		} catch (IOException e) {
			System.out.println("Greska pri ucitavanju vozila.");
		}
	}

	public void save() {
		String fajl = AppSettings.getInstance().getBasePath() + "vehicles.csv";
		ArrayList<String> linije = new ArrayList<>();
		for (Vehicle v : vozila) {
			linije.add(v.toString());
		}
		try {
			Files.write(Paths.get(fajl), linije);
		} catch (IOException e) {
			System.out.println("Greska pri cuvanju vozila: " + e.getMessage());
		}
	}

	public int generisiId() {
		int maxId = 0;
		for (Vehicle v : vozila) {
			if (v.getId() > maxId) {
				maxId = v.getId();
			}
		}
		return maxId + 1;
	}

	public void add(Vehicle v) {
		v.setId(generisiId());
		vozila.add(v);
		save();
	}

	public void edit(Vehicle v) {
		for (int i = 0; i < vozila.size(); i++) {
			if (vozila.get(i).getId() == v.getId()) {
				vozila.set(i, v);
				break;
			}
		}
		save();
	}

	public void delete(int id) {
		for (int i = 0; i < vozila.size(); i++) {
			if (vozila.get(i).getId() == id) {
				vozila.remove(i);
				break;
			}
		}
		save();
	}

	public Vehicle findById(int id) {
		for (Vehicle v : vozila) {
			if (v.getId() == id) {
				return v;
			}
		}
		return null;
	}

	public ArrayList<Vehicle> getVozila() {
		return vozila;
	}
	
	public ArrayList<Vehicle> pronadjiPoModelu(int modelId) {
		ArrayList<Vehicle> rezultat = new ArrayList<>();
		for (Vehicle v : vozila) {
			if (v.getModelId() == modelId) {
				rezultat.add(v);
			}
		}
		return rezultat;
	}
	
	public ArrayList<Vehicle> getSlobodnaVozilaZaModel(int modelId, ArrayList<Rental> izdavanja) {
		ArrayList<Vehicle> slobodna = new ArrayList<>();
		for (Vehicle v : vozila) {
			if (v.getModelId() == modelId && v.getStatus() == VehicleStatus.DOSTUPNO) {
				slobodna.add(v);
			}
		}
		return slobodna;
	}
}

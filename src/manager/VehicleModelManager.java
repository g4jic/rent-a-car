package manager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import enums.VehicleCategory;
import models.VehicleModel;
import utils.AppSettings;

public class VehicleModelManager {

	protected ArrayList<VehicleModel> models;

	public VehicleModelManager() {
		this.models = new ArrayList<>();
	}

	public void load() {
		String fajl = AppSettings.getInstance().getBasePath() + "vehicle_models.csv";
		try {
			List<String> linije = Files.readAllLines(Paths.get(fajl));
			for (String linija : linije) {
				if (linija.trim().isEmpty()) continue;
				String[] delovi = linija.split(";");
				int id = Integer.parseInt(delovi[0]);
				String naziv = delovi[1];
				String proizvodjac = delovi[2];
				VehicleCategory category = VehicleCategory.valueOf(delovi[3]);
				
				models.add(new VehicleModel(id, naziv, proizvodjac, category));
			}
		} catch (IOException e) {
			System.out.println("Greska pri ucitavanju modela vozila.");
		}
	}

	public void save() {
		String fajl = AppSettings.getInstance().getBasePath() + "vehicle_models.csv";
		ArrayList<String> linije = new ArrayList<>();
		for (VehicleModel m : models) {
			linije.add(m.toString());
		}
		try {
			Files.write(Paths.get(fajl), linije);
		} catch (IOException e) {
			System.out.println("Greska pri cuvanju modela vozila: " + e.getMessage());
		}
	}

	public int generisiId() {
		int maxId = 0;
		for (VehicleModel m : models) {
			if (m.getId() > maxId) {
				maxId = m.getId();
			}
		}
		return maxId + 1;
	}

	public void add(VehicleModel m) {
		m.setId(generisiId());
		models.add(m);
		save();
	}

	public void edit(VehicleModel m) {
		for (int i = 0; i < models.size(); i++) {
			if (models.get(i).getId() == m.getId()) {
				models.set(i, m);
				break;
			}
		}
		save();
	}

	public void delete(int id) {
		for (int i = 0; i < models.size(); i++) {
			if (models.get(i).getId() == id) {
				models.remove(i);
				break;
			}
		}
		save();
	}

	public VehicleModel findById(int id) {
		for (VehicleModel m : models) {
			if (m.getId() == id) {
				return m;
			}
		}
		return null;
	}

	public ArrayList<VehicleModel> getModeli() {
		return models;
	}
}

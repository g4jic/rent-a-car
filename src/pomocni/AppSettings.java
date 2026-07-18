package utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class AppSettings {
	
	private static AppSettings instance;
	
	protected String basePath = "data/";
	protected double osnovaPlate = 100000.0;
	protected int trajanjeNajma = 3;
	
	private AppSettings() {
		load();
	}
	
	public static AppSettings getInstance() {
		if (instance == null) {
			instance = new AppSettings();
		}
		return instance;
	}
	
	public void load() {
		try {
			List<String> linije = Files.readAllLines(Paths.get(basePath + "settings.csv"));
			for (String linija : linije) {
				if (linija.trim().isEmpty()) continue;
				String[] delovi = linija.split(";");
				if (delovi[0].equals("trajanjeNajma")) {
					trajanjeNajma = Integer.parseInt(delovi[1]);
				} else if (delovi[0].equals("osnovaPlate")) {
					osnovaPlate = Double.parseDouble(delovi[1]);
				}
			}
		} catch (IOException e) {
			System.out.println("Nije moguce ucitati podesavanja, koriste se default vrednosti.");
		}
	}
	
	public void save() {
		String sadrzaj = "trajanjeNajma;" + trajanjeNajma + "\n" + "osnovaPlate;" + osnovaPlate + "\n";
		try {
			Files.write(Paths.get(basePath + "settings.csv"), sadrzaj.getBytes());
		} catch (IOException e) {
			System.out.println("Greska pri cuvanju podesavanja: " + e.getMessage());
		}
	}

	public String getBasePath() {
		return basePath;
	}

	public void setBasePath(String basePath) {
		this.basePath = basePath;
	}

	public double getOsnovaPlate() {
		return osnovaPlate;
	}

	public void setOsnovaPlate(double osnovaPlate) {
		this.osnovaPlate = osnovaPlate;
	}

	public int getTrajanjeNajma() {
		return trajanjeNajma;
	}

	public void setTrajanjeNajma(int trajanjeNajma) {
		this.trajanjeNajma = trajanjeNajma;
	}

}

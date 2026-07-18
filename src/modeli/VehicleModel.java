package models;

import enums.VehicleCategory;

public class VehicleModel {
	protected int id;
	protected String naziv;
	protected String proizvodjac;
	protected VehicleCategory category;

	public VehicleModel() {
	}

	public VehicleModel(int id, String naziv, String proizvodjac, VehicleCategory category) {
		this.id = id;
		this.naziv = naziv;
		this.proizvodjac = proizvodjac;
		this.category = category;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getNaziv() {
		return naziv;
	}

	public void setNaziv(String naziv) {
		this.naziv = naziv;
	}

	public String getProizvodjac() {
		return proizvodjac;
	}

	public void setProizvodjac(String proizvodjac) {
		this.proizvodjac = proizvodjac;
	}

	public VehicleCategory getKategorija() {
		return category;
	}

	public void setKategorija(VehicleCategory category) {
		this.category = category;
	}

	@Override
	public String toString() {
		return id + ";" + naziv + ";" + proizvodjac + ";" + category;
	}
}

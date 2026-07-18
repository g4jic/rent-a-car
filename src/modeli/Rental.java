package models;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Rental {
	protected static final DateTimeFormatter FORMAT_DATUMA = DateTimeFormatter.ofPattern("dd.MM.yyyy.");

	protected int id;
	protected int rezervacijaId;
	protected int voziloId;
	protected int agentId;
	protected LocalDate datumIzdavanja;
	protected double kmPreuzimanje;
	protected LocalDate datumVracanja;
	protected double kmVracanje;
	protected String dodatneUslugeIzdavanje;
	protected double cenaDodatnihUslugaIzdavanje;

	public Rental() {
	}

	public Rental(int id, int rezervacijaId, int voziloId, int agentId,
			LocalDate datumIzdavanja, double kmPreuzimanje, LocalDate datumVracanja,
			double kmVracanje, String dodatneUslugeIzdavanje, double cenaDodatnihUslugaIzdavanje) {
		this.id = id;
		this.rezervacijaId = rezervacijaId;
		this.voziloId = voziloId;
		this.agentId = agentId;
		this.datumIzdavanja = datumIzdavanja;
		this.kmPreuzimanje = kmPreuzimanje;
		this.datumVracanja = datumVracanja;
		this.kmVracanje = kmVracanje;
		this.dodatneUslugeIzdavanje = dodatneUslugeIzdavanje;
		this.cenaDodatnihUslugaIzdavanje = cenaDodatnihUslugaIzdavanje;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public int getRezervacijaId() {
		return rezervacijaId;
	}

	public void setRezervacijaId(int rezervacijaId) {
		this.rezervacijaId = rezervacijaId;
	}

	public int getVoziloId() {
		return voziloId;
	}

	public void setVoziloId(int voziloId) {
		this.voziloId = voziloId;
	}

	public int getAgentId() {
		return agentId;
	}

	public void setAgentId(int agentId) {
		this.agentId = agentId;
	}

	public LocalDate getDatumIzdavanja() {
		return datumIzdavanja;
	}

	public void setDatumIzdavanja(LocalDate datumIzdavanja) {
		this.datumIzdavanja = datumIzdavanja;
	}

	public double getKmPreuzimanje() {
		return kmPreuzimanje;
	}

	public void setKmPreuzimanje(double kmPreuzimanje) {
		this.kmPreuzimanje = kmPreuzimanje;
	}

	public LocalDate getDatumVracanja() {
		return datumVracanja;
	}

	public void setDatumVracanja(LocalDate datumVracanja) {
		this.datumVracanja = datumVracanja;
	}

	public double getKmVracanje() {
		return kmVracanje;
	}

	public void setKmVracanje(double kmVracanje) {
		this.kmVracanje = kmVracanje;
	}

	public String getDodatneUslugeIzdavanje() {
		return dodatneUslugeIzdavanje;
	}

	public void setDodatneUslugeIzdavanje(String dodatneUslugeIzdavanje) {
		this.dodatneUslugeIzdavanje = dodatneUslugeIzdavanje;
	}

	public double getCenaDodatnihUslugaIzdavanje() {
		return cenaDodatnihUslugaIzdavanje;
	}

	public void setCenaDodatnihUslugaIzdavanje(double cenaDodatnihUslugaIzdavanje) {
		this.cenaDodatnihUslugaIzdavanje = cenaDodatnihUslugaIzdavanje;
	}

	@Override
	public String toString() {
		return id + ";" + rezervacijaId + ";" + voziloId + ";" + agentId + ";" +
				(datumIzdavanja != null ? datumIzdavanja.format(FORMAT_DATUMA) : "") + ";" +
				kmPreuzimanje + ";" +
				(datumVracanja != null ? datumVracanja.format(FORMAT_DATUMA) : "") + ";" +
				kmVracanje + ";" + dodatneUslugeIzdavanje + ";" + cenaDodatnihUslugaIzdavanje;
	}
}

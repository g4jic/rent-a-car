package models;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import enums.ReservationStatus;

public class Reservation {
	protected static final DateTimeFormatter FORMAT_DATUMA = DateTimeFormatter.ofPattern("dd.MM.yyyy.");

	protected int id;
	protected int klijentId;
	protected int modelId;
	protected LocalDate datumKreiranja;
	protected LocalDate datumPreuzimanja;
	protected LocalDate datumVracanja;
	protected ReservationStatus status;
	protected double cenaNajma;
	protected String dodatneUsluge;
	protected double cenaDodatnihUsluga;
	protected double kazna;

	public Reservation() {
	}

	public Reservation(int id, int klijentId, int modelId, LocalDate datumKreiranja,
			LocalDate datumPreuzimanja, LocalDate datumVracanja, ReservationStatus status,
			double cenaNajma, String dodatneUsluge, double cenaDodatnihUsluga, double kazna) {
		this.id = id;
		this.klijentId = klijentId;
		this.modelId = modelId;
		this.datumKreiranja = datumKreiranja;
		this.datumPreuzimanja = datumPreuzimanja;
		this.datumVracanja = datumVracanja;
		this.status = status;
		this.cenaNajma = cenaNajma;
		this.dodatneUsluge = dodatneUsluge;
		this.cenaDodatnihUsluga = cenaDodatnihUsluga;
		this.kazna = kazna;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public int getKlijentId() {
		return klijentId;
	}

	public void setKlijentId(int klijentId) {
		this.klijentId = klijentId;
	}

	public int getModelId() {
		return modelId;
	}

	public void setModelId(int modelId) {
		this.modelId = modelId;
	}

	public LocalDate getDatumKreiranja() {
		return datumKreiranja;
	}

	public void setDatumKreiranja(LocalDate datumKreiranja) {
		this.datumKreiranja = datumKreiranja;
	}

	public LocalDate getDatumPreuzimanja() {
		return datumPreuzimanja;
	}

	public void setDatumPreuzimanja(LocalDate datumPreuzimanja) {
		this.datumPreuzimanja = datumPreuzimanja;
	}

	public LocalDate getDatumVracanja() {
		return datumVracanja;
	}

	public void setDatumVracanja(LocalDate datumVracanja) {
		this.datumVracanja = datumVracanja;
	}

	public ReservationStatus getStatus() {
		return status;
	}

	public void setStatus(ReservationStatus status) {
		this.status = status;
	}

	public double getCenaNajma() {
		return cenaNajma;
	}

	public void setCenaNajma(double cenaNajma) {
		this.cenaNajma = cenaNajma;
	}

	public String getDodatneUsluge() {
		return dodatneUsluge;
	}

	public void setDodatneUsluge(String dodatneUsluge) {
		this.dodatneUsluge = dodatneUsluge;
	}

	public double getCenaDodatnihUsluga() {
		return cenaDodatnihUsluga;
	}

	public void setCenaDodatnihUsluga(double cenaDodatnihUsluga) {
		this.cenaDodatnihUsluga = cenaDodatnihUsluga;
	}

	public double getKazna() {
		return kazna;
	}

	public void setKazna(double kazna) {
		this.kazna = kazna;
	}

	@Override
	public String toString() {
		return id + ";" + klijentId + ";" + modelId + ";" +
				(datumKreiranja != null ? datumKreiranja.format(FORMAT_DATUMA) : "") + ";" +
				(datumPreuzimanja != null ? datumPreuzimanja.format(FORMAT_DATUMA) : "") + ";" +
				(datumVracanja != null ? datumVracanja.format(FORMAT_DATUMA) : "") + ";" +
				status + ";" + cenaNajma + ";" + dodatneUsluge + ";" + cenaDodatnihUsluga + ";" + kazna;
	}
}

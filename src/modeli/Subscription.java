package models;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Subscription {
	protected static final DateTimeFormatter FORMAT_DATUMA = DateTimeFormatter.ofPattern("dd.MM.yyyy.");

	protected int id;
	protected int klijentId;
	protected LocalDate datumPocetka;
	protected LocalDate datumKraja;
	protected double cena;
	protected enums.RequestStatus status;

	public Subscription() {
	}

	public Subscription(int id, int klijentId, LocalDate datumPocetka, LocalDate datumKraja,
			double cena, enums.RequestStatus status) {
		this.id = id;
		this.klijentId = klijentId;
		this.datumPocetka = datumPocetka;
		this.datumKraja = datumKraja;
		this.cena = cena;
		this.status = status;
	}

	public boolean jeIstekla() {
		return datumKraja != null && datumKraja.isBefore(LocalDate.now());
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

	public LocalDate getDatumPocetka() {
		return datumPocetka;
	}

	public void setDatumPocetka(LocalDate datumPocetka) {
		this.datumPocetka = datumPocetka;
	}

	public LocalDate getDatumKraja() {
		return datumKraja;
	}

	public void setDatumKraja(LocalDate datumKraja) {
		this.datumKraja = datumKraja;
	}

	public double getCena() {
		return cena;
	}

	public void setCena(double cena) {
		this.cena = cena;
	}

	public enums.RequestStatus getStatus() {
		return status;
	}

	public void setStatus(enums.RequestStatus status) {
		this.status = status;
	}

	@Override
	public String toString() {
		return id + ";" + klijentId + ";" +
				(datumPocetka != null ? datumPocetka.format(FORMAT_DATUMA) : "") + ";" +
				(datumKraja != null ? datumKraja.format(FORMAT_DATUMA) : "") + ";" +
				cena + ";" + status;
	}
}

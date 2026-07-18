package models;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class PricelistItem {
	protected static final DateTimeFormatter FORMAT_DATUMA = DateTimeFormatter.ofPattern("dd.MM.yyyy.");

	protected int id;
	protected String tip;
	protected double cena;
	protected LocalDate datumPocetka;
	protected LocalDate datumKraja;

	public PricelistItem() {
	}

	public PricelistItem(int id, String tip, double cena, LocalDate datumPocetka, LocalDate datumKraja) {
		this.id = id;
		this.tip = tip;
		this.cena = cena;
		this.datumPocetka = datumPocetka;
		this.datumKraja = datumKraja;
	}

	public boolean jeVazeca() {
		LocalDate danas = LocalDate.now();
		boolean posle = datumPocetka == null || !danas.isBefore(datumPocetka);
		boolean pre = datumKraja == null || !danas.isAfter(datumKraja);
		return posle && pre;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getTip() {
		return tip;
	}

	public void setTip(String tip) {
		this.tip = tip;
	}

	public double getCena() {
		return cena;
	}

	public void setCena(double cena) {
		this.cena = cena;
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

	@Override
	public String toString() {
		return id + ";" + tip + ";" + cena + ";" +
				(datumPocetka != null ? datumPocetka.format(FORMAT_DATUMA) : "") + ";" +
				(datumKraja != null ? datumKraja.format(FORMAT_DATUMA) : "");
	}
}

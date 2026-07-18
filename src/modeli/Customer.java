package models;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

import enums.ClientCategory;
import enums.Gender;
import enums.Role;

public class Customer extends User {
	protected static final DateTimeFormatter FORMAT_DATUM_VREME = DateTimeFormatter.ofPattern("dd.MM.yyyy. HH:mm");

	protected LocalDate datumVozacke;
	protected ClientCategory category;
	protected LocalDateTime datumPoslednjeOtkazane;
	protected int lateReturnsCount;

	public Customer() {
	}

	public Customer(int id, String firstName, String lastName, Gender pol, LocalDate birthDate,
			String phone, String address, String username, String password, boolean aktivan,
			LocalDate datumVozacke, ClientCategory category,
			LocalDateTime datumPoslednjeOtkazane, int lateReturnsCount) {
		super(id, firstName, lastName, pol, birthDate, phone, address, username, password, aktivan);
		this.datumVozacke = datumVozacke;
		this.category = category;
		this.datumPoslednjeOtkazane = datumPoslednjeOtkazane;
		this.lateReturnsCount = lateReturnsCount;
	}

	@Override
	public Role getUloga() {
		return Role.CLIENT;
	}

	public boolean mozeRezervisati() {
		if (datumVozacke == null) {
			return false;
		}
		long godineVozacke = ChronoUnit.YEARS.between(datumVozacke, LocalDate.now());
		if (godineVozacke < 2) {
			return false;
		}
		if (datumPoslednjeOtkazane != null) {
			long satiOdOtkaza = ChronoUnit.HOURS.between(datumPoslednjeOtkazane, LocalDateTime.now());
			if (satiOdOtkaza < 24) {
				return false;
			}
		}
		return true;
	}

	public LocalDate getDatumVozacke() {
		return datumVozacke;
	}

	public void setDatumVozacke(LocalDate datumVozacke) {
		this.datumVozacke = datumVozacke;
	}

	public ClientCategory getKategorija() {
		return category;
	}

	public void setKategorija(ClientCategory category) {
		this.category = category;
	}

	public LocalDateTime getDatumPoslednjeOtkazane() {
		return datumPoslednjeOtkazane;
	}

	public void setDatumPoslednjeOtkazane(LocalDateTime datumPoslednjeOtkazane) {
		this.datumPoslednjeOtkazane = datumPoslednjeOtkazane;
	}

	public int getLateReturnsCount() {
		return lateReturnsCount;
	}

	public void setLateReturnsCount(int lateReturnsCount) {
		this.lateReturnsCount = lateReturnsCount;
	}

	@Override
	public String toString() {
		return super.toString() + ";" +
				(datumVozacke != null ? datumVozacke.format(FORMAT_DATUMA) : "") + ";" +
				category + ";" +
				(datumPoslednjeOtkazane != null ? datumPoslednjeOtkazane.format(FORMAT_DATUM_VREME) : "") + ";" +
				lateReturnsCount;
	}
}

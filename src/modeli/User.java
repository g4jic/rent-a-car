package models;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import enums.Gender;
import enums.Role;

public abstract class User {
	protected static final DateTimeFormatter FORMAT_DATUMA = DateTimeFormatter.ofPattern("dd.MM.yyyy.");

	protected int id;
	protected String firstName;
	protected String lastName;
	protected Gender pol;
	protected LocalDate birthDate;
	protected String phone;
	protected String address;
	protected String username;
	protected String password;
	protected boolean aktivan;

	public User() {
	}

	public User(int id, String firstName, String lastName, Gender pol, LocalDate birthDate,
			String phone, String address, String username, String password, boolean aktivan) {
		this.id = id;
		this.firstName = firstName;
		this.lastName = lastName;
		this.pol = pol;
		this.birthDate = birthDate;
		this.phone = phone;
		this.address = address;
		this.username = username;
		this.password = password;
		this.aktivan = aktivan;
	}

	public abstract Role getUloga();

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public Gender getPol() {
		return pol;
	}

	public void setPol(Gender pol) {
		this.pol = pol;
	}

	public LocalDate getBirthDate() {
		return birthDate;
	}

	public void setBirthDate(LocalDate birthDate) {
		this.birthDate = birthDate;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public boolean isAktivan() {
		return aktivan;
	}

	public void setAktivan(boolean aktivan) {
		this.aktivan = aktivan;
	}

	@Override
	public String toString() {
		return id + ";" + getUloga() + ";" + firstName + ";" + lastName + ";" + pol + ";" +
				(birthDate != null ? birthDate.format(FORMAT_DATUMA) : "") + ";" +
				phone + ";" + address + ";" + username + ";" + password + ";" + aktivan;
	}
}

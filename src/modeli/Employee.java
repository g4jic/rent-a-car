package models;

import java.time.LocalDate;

import enums.Gender;
import enums.EducationLevel;

public abstract class Employee extends User {
	protected EducationLevel strucnaSprema;
	protected int yearsOfExperience;

	public Employee() {
	}

	public Employee(int id, String firstName, String lastName, Gender pol, LocalDate birthDate,
			String phone, String address, String username, String password, boolean aktivan,
			EducationLevel strucnaSprema, int yearsOfExperience) {
		super(id, firstName, lastName, pol, birthDate, phone, address, username, password, aktivan);
		this.strucnaSprema = strucnaSprema;
		this.yearsOfExperience = yearsOfExperience;
	}

	public double izracunajPlatu(double osnova) {
		return osnova * (strucnaSprema.getKoeficijent() + 0.004 * yearsOfExperience);
	}

	public EducationLevel getStrucnaSprema() {
		return strucnaSprema;
	}

	public void setStrucnaSprema(EducationLevel strucnaSprema) {
		this.strucnaSprema = strucnaSprema;
	}

	public int getYearsOfExperience() {
		return yearsOfExperience;
	}

	public void setYearsOfExperience(int yearsOfExperience) {
		this.yearsOfExperience = yearsOfExperience;
	}

	@Override
	public String toString() {
		return super.toString() + ";" + strucnaSprema + ";" + yearsOfExperience;
	}
}

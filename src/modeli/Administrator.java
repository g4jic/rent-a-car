package models;

import java.time.LocalDate;

import enums.Gender;
import enums.EducationLevel;
import enums.Role;

public class Administrator extends Employee {

	public Administrator() {
	}

	public Administrator(int id, String firstName, String lastName, Gender pol, LocalDate birthDate,
			String phone, String address, String username, String password, boolean aktivan,
			EducationLevel strucnaSprema, int yearsOfExperience) {
		super(id, firstName, lastName, pol, birthDate, phone, address, username, password, aktivan,
				strucnaSprema, yearsOfExperience);
	}

	@Override
	public Role getUloga() {
		return Role.ADMINISTRATOR;
	}
}

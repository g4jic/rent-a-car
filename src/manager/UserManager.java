package manager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import enums.ClientCategory;
import enums.Gender;
import enums.EducationLevel;
import enums.Role;
import models.Administrator;
import models.Agent;
import models.Customer;
import models.User;
import utils.AppSettings;

public class UserManager {

	protected ArrayList<User> korisnici;
	protected static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy.");
	protected static DateTimeFormatter formatterDT = DateTimeFormatter.ofPattern("dd.MM.yyyy. HH:mm");

	public UserManager() {
		this.korisnici = new ArrayList<>();
	}

	public void load() {
		String fajl = AppSettings.getInstance().getBasePath() + "users.csv";
		try {
			List<String> linije = Files.readAllLines(Paths.get(fajl));
			for (String linija : linije) {
				if (linija.trim().isEmpty()) continue;
				String[] delovi = linija.split(";");
				
				int id = Integer.parseInt(delovi[0]);
				Role tip = Role.valueOf(delovi[1]);
				String firstName = delovi[2];
				String lastName = delovi[3];
				Gender pol = Gender.valueOf(delovi[4]);
				LocalDate birthDate = LocalDate.parse(delovi[5], formatter);
				String phone = delovi[6];
				String address = delovi[7];
				String username = delovi[8];
				String password = delovi[9];
				boolean aktivan = Boolean.parseBoolean(delovi[10]);

				if (tip == Role.ADMINISTRATOR || tip == Role.AGENT) {
					EducationLevel sprema = EducationLevel.valueOf(delovi[11]);
					int yearsOfExperience = Integer.parseInt(delovi[12]);
					
					if (tip == Role.ADMINISTRATOR) {
						korisnici.add(new Administrator(id, firstName, lastName, pol, birthDate, phone, address, username, password, aktivan, sprema, yearsOfExperience));
					} 
					else {
						korisnici.add(new Agent(id, firstName, lastName, pol, birthDate, phone, address, username, password, aktivan, sprema, yearsOfExperience));
					}
				}
				else if (tip == Role.CLIENT) {
					LocalDate datumVozacke = LocalDate.parse(delovi[11], formatter);
					ClientCategory category = ClientCategory.valueOf(delovi[12]);
					
					LocalDateTime datumOtkaz = null;
					if (delovi.length > 13 && !delovi[13].isEmpty()) {
						datumOtkaz = LocalDateTime.parse(delovi[13], formatterDT);
					}
					
					int lateReturnsCount = 0;
					if (delovi.length > 14) {
						lateReturnsCount = Integer.parseInt(delovi[14]);
					}
					
					korisnici.add(new Customer(id, firstName, lastName, pol, birthDate, phone, address, username, password, aktivan, datumVozacke, category, datumOtkaz, lateReturnsCount));
				}
			}
		} catch (IOException e) {
			System.out.println("Greska pri ucitavanju korisnika.");
		}
	}

	public void save() {
		String fajl = AppSettings.getInstance().getBasePath() + "users.csv";
		ArrayList<String> linije = new ArrayList<>();
		for (User k : korisnici) {
			linije.add(k.toString());
		}
		try {
			Files.write(Paths.get(fajl), linije);
		} catch (IOException e) {
			System.out.println("Greska pri cuvanju korisnika: " + e.getMessage());
		}
	}

	public User login(String username, String password) {
		for (User k : korisnici) {
			if (k.getUsername().equals(username) && k.getPassword().equals(password) && k.isAktivan()) {
				return k;
			}
		}
		return null;
	}

	public int generisiId() {
		int maxId = 0;
		for (User k : korisnici) {
			if (k.getId() > maxId) {
				maxId = k.getId();
			}
		}
		return maxId + 1;
	}

	public void add(User k) {
		k.setId(generisiId());
		korisnici.add(k);
		save();
	}

	public void edit(User k) {
		for (int i = 0; i < korisnici.size(); i++) {
			if (korisnici.get(i).getId() == k.getId()) {
				korisnici.set(i, k);
				break;
			}
		}
		save();
	}

	public void delete(int id) {
		User k = findById(id);
		if (k != null) {
			k.setAktivan(false);
			save();
		}
	}

	public User findById(int id) {
		for (User k : korisnici) {
			if (k.getId() == id) {
				return k;
			}
		}
		return null;
	}

	public User findByUsername(String username) {
		for (User k : korisnici) {
			if (k.getUsername().equals(username)) {
				return k;
			}
		}
		return null;
	}

	public ArrayList<User> getKorisnici() {
		return korisnici;
	}
	
	public ArrayList<User> getAktivniKorisnici() {
		ArrayList<User> rezultat = new ArrayList<>();
		for (User k : korisnici) {
			if (k.isAktivan()) {
				rezultat.add(k);
			}
		}
		return rezultat;
	}

	public ArrayList<Administrator> getAdministratori() {
		ArrayList<Administrator> rezultat = new ArrayList<>();
		for (User k : getAktivniKorisnici()) {
			if (k instanceof Administrator) {
				rezultat.add((Administrator) k);
			}
		}
		return rezultat;
	}

	public ArrayList<Agent> getAgenti() {
		ArrayList<Agent> rezultat = new ArrayList<>();
		for (User k : getAktivniKorisnici()) {
			if (k instanceof Agent) {
				rezultat.add((Agent) k);
			}
		}
		return rezultat;
	}

	public ArrayList<Customer> getKlijenti() {
		ArrayList<Customer> rezultat = new ArrayList<>();
		for (User k : getAktivniKorisnici()) {
			if (k instanceof Customer) {
				rezultat.add((Customer) k);
			}
		}
		return rezultat;
	}
}

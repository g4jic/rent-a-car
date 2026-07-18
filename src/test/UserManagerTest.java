package test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import enums.ClientCategory;
import enums.Gender;
import enums.Role;
import manager.UserManager;
import models.Customer;
import models.User;

import java.time.LocalDate;

public class UserManagerTest {

    private UserManager korisnikManager;

    @Before
    public void setUp() {
        korisnikManager = new UserManager();
        Customer k = new Customer(1, "Petar", "Petrovic", Gender.MALE, LocalDate.of(1995, 5, 5), "0641122334", "Novi Sad", "petar@gmail.com", "lozinka123", true, LocalDate.of(2020, 1, 1), ClientCategory.NONE, null, 0);
        korisnikManager.getKorisnici().add(k);
    }

    @Test
    public void testPronadjiPoKorisnickomImenu() {
        User k = korisnikManager.findByUsername("petar@gmail.com");
        assertNotNull("User bi trebalo da bude pronadjen", k);
        assertEquals("Ime treba da bude Petar", "Petar", k.getFirstName());
    }

    @Test
    public void testPronadjiPoKorisnickomImenuNepostojeci() {
        User k = korisnikManager.findByUsername("nepostojeci@gmail.com");
        assertNull("User ne bi trebalo da bude pronadjen", k);
    }

    @Test
    public void testPrijavaUspesna() {
        User k = korisnikManager.login("petar@gmail.com", "lozinka123");
        assertNotNull("Prijava treba da bude uspesna", k);
    }

    @Test
    public void testPrijavaPogresnaLozinka() {
        User k = korisnikManager.login("petar@gmail.com", "pogresna");
        assertNull("Prijava sa pogresnom lozinkom ne treba da uspe", k);
    }

    @Test
    public void testDodajKorisnika() {
        int pocetniBroj = korisnikManager.getKorisnici().size();
        Customer novi = new Customer(2, "Ana", "Anic", Gender.FEMALE, LocalDate.of(1990, 1, 1), "061234567", "Beograd", "ana@gmail.com", "ana123", true, LocalDate.of(2015, 1, 1), ClientCategory.STUDENT, null, 0);
        korisnikManager.getKorisnici().add(novi); 
        
        assertEquals("Broj korisnika treba da se poveca za 1", pocetniBroj + 1, korisnikManager.getKorisnici().size());
        assertNotNull(korisnikManager.findById(2));
    }
}

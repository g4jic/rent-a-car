package test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.time.LocalDate;

import org.junit.Before;
import org.junit.Test;

import enums.ReservationStatus;
import manager.ReservationManager;
import models.Reservation;

public class ReservationManagerTest {

    private ReservationManager rezervacijaManager;

    @Before
    public void setUp() {
        rezervacijaManager = new ReservationManager();
        Reservation r1 = new Reservation(1, 1, 1, LocalDate.now(), LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 5), ReservationStatus.PENDING, 100.0, "GPS", 20.0, 0.0);
        Reservation r2 = new Reservation(2, 1, 2, LocalDate.now(), LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 5), ReservationStatus.CONFIRMED, 150.0, "", 0.0, 0.0);
        rezervacijaManager.getRezervacije().add(r1);
        rezervacijaManager.getRezervacije().add(r2);
    }

    @Test
    public void testPronadjiPoIdPostojeci() {
        Reservation r = rezervacijaManager.findById(1);
        assertNotNull("Reservation bi trebalo da bude pronadjena", r);
        assertEquals("Status treba da bude PENDING", ReservationStatus.PENDING, r.getStatus());
    }

    @Test
    public void testPronadjiPoIdNepostojeci() {
        Reservation r = rezervacijaManager.findById(999);
        assertNull("Reservation ne bi trebalo da bude pronadjena", r);
    }

    @Test
    public void testKreirajRezervaciju() {
        int pocetniBroj = rezervacijaManager.getRezervacije().size();
        
        Reservation r3 = new Reservation(3, 2, 2, LocalDate.now(), LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 3), ReservationStatus.PENDING, 50.0, "GPS", 10.0, 0.0);
        rezervacijaManager.getRezervacije().add(r3);
        
        assertEquals("Broj rezervacija treba da se poveca za 1", pocetniBroj + 1, rezervacijaManager.getRezervacije().size());
        assertNotNull(rezervacijaManager.findById(3));
    }
}

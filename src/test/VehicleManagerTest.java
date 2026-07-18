package test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Before;
import org.junit.Test;

import enums.VehicleStatus;
import manager.VehicleManager;
import models.Vehicle;

public class VehicleManagerTest {

    private VehicleManager voziloManager;

    @Before
    public void setUp() {
        voziloManager = new VehicleManager();
        Vehicle v1 = new Vehicle(1, 1, "BG-123-AB", VehicleStatus.DOSTUPNO, 15000);
        Vehicle v2 = new Vehicle(2, 2, "NS-456-CD", VehicleStatus.RENTED, 25000);
        voziloManager.getVozila().add(v1);
        voziloManager.getVozila().add(v2);
    }

    @Test
    public void testPronadjiPoIdPostojeci() {
        Vehicle v = voziloManager.findById(1);
        assertNotNull("Model bi trebalo da bude pronadjen", v);
        assertEquals("Registracija treba da bude BG-123-AB", "BG-123-AB", v.getRegistarskaOznaka());
    }

    @Test
    public void testPronadjiPoIdNepostojeci() {
        Vehicle v = voziloManager.findById(999);
        assertNull("Model ne bi trebalo da bude pronadjen", v);
    }

    @Test
    public void testDodajModel() {
        int pocetniBroj = voziloManager.getVozila().size();
        Vehicle v3 = new Vehicle(3, 3, "NI-789-EF", VehicleStatus.DOSTUPNO, 5000);
        voziloManager.getVozila().add(v3);
        
        assertEquals("Broj modela treba da se poveca za 1", pocetniBroj + 1, voziloManager.getVozila().size());
        assertNotNull(voziloManager.findById(3));
    }
}

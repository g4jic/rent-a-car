package test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import manager.PricelistManager;
import models.PricelistItem;

public class PricelistManagerTest {

    private PricelistManager cenovnikManager;

    @Before
    public void setUp() {
        cenovnikManager = new PricelistManager();	
        cenovnikManager.getStavke().add(new PricelistItem(1, "NAJAM_MINI", 25.0, java.time.LocalDate.now(), java.time.LocalDate.now().plusDays(10)));
        cenovnikManager.getStavke().add(new PricelistItem(2, "POPUST_STUDENT", 10.0, java.time.LocalDate.now(), java.time.LocalDate.now().plusDays(10)));
        cenovnikManager.getStavke().add(new PricelistItem(3, "GPS", 5.0, java.time.LocalDate.now(), java.time.LocalDate.now().plusDays(10)));
    }

    @Test
    public void testGetVazecaCenaPostojeca() {
        double cena = cenovnikManager.getVazecaCena("NAJAM_MINI");
        assertEquals("Cena za MINI treba da bude 25.0", 25.0, cena, 0.01);
    }

    @Test
    public void testGetVazecaCenaNepostojeca() {
        double cena = cenovnikManager.getVazecaCena("NEPOSTOJECI_PAKET");
        assertEquals("Cena za nepostojecu stavku treba da bude 0.0", 0.0, cena, 0.01);
    }

    @Test
    public void testDodajNovuStavku() {
        int pocetniBroj = cenovnikManager.getStavke().size();
        cenovnikManager.getStavke().add(new PricelistItem(4, "CHILD_SEAT", 10.0, java.time.LocalDate.now(), java.time.LocalDate.now().plusDays(10)));
        
        assertEquals("Broj stavki treba da se poveca za 1", pocetniBroj + 1, cenovnikManager.getStavke().size());
        assertEquals("Cena za novo sediste treba da bude 10.0", 10.0, cenovnikManager.getVazecaCena("CHILD_SEAT"), 0.01);
    }
}

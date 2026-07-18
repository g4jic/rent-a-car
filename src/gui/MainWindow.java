package gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import enums.Role;
import gui.panels.CenovnikPanel;
import gui.panels.RentalsPanel;
import gui.panels.ReportPanel;
import gui.panels.ClientsPanel;
import gui.panels.VehicleModelsPanel;
import gui.panels.SettingsPanel;
import gui.panels.VehicleSearchPanel;
import gui.panels.SubscriptionsPanel;
import gui.panels.ReservationsPanel;
import gui.panels.VehiclesPanel;
import gui.panels.EmployeesPanel;
import models.User;

public class MainWindow extends JFrame {

	private User ulogovanKorisnik;
	private JPanel pnlSadrzaj;
	private CardLayout cardLayout;

	public MainWindow(User k) {
		this.ulogovanKorisnik = k;
		
		setTitle("RentACar - " + k.getFirstName() + " " + k.getLastName() + " (" + k.getUloga() + ")");
		setSize(1000, 700);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		
		cardLayout = new CardLayout();
		pnlSadrzaj = new JPanel(cardLayout);
		add(pnlSadrzaj, BorderLayout.CENTER);
		JPanel pnlPocetni = new JPanel(new BorderLayout());
		JLabel lblDobrodosli = new JLabel("Dobrodosli, " + k.getFirstName() + "!", SwingConstants.CENTER);
		pnlPocetni.add(lblDobrodosli, BorderLayout.CENTER);
		pnlSadrzaj.add(pnlPocetni, "Pocetni");
		
		kreirajMeni();
		
		cardLayout.show(pnlSadrzaj, "Pocetni");
	}
	
	private void kreirajMeni() {
		JMenuBar menuBar = new JMenuBar();
		
		if (ulogovanKorisnik.getUloga() == Role.ADMINISTRATOR) {
			JMenu mnuKorisnici = new JMenu("Korisnici");
			JMenuItem miZaposleni = new JMenuItem("Employee");
			JMenuItem miKlijenti = new JMenuItem("Klijenti");
			mnuKorisnici.add(miZaposleni);
			mnuKorisnici.add(miKlijenti);
			
			EmployeesPanel pnlZaposleni = new EmployeesPanel();
			ClientsPanel pnlKlijenti = new ClientsPanel();
			pnlSadrzaj.add(pnlZaposleni, "Employee");
			pnlSadrzaj.add(pnlKlijenti, "Klijenti");
			miZaposleni.addActionListener(e -> { pnlZaposleni.osveziPrikaz(); cardLayout.show(pnlSadrzaj, "Employee"); });
			miKlijenti.addActionListener(e -> { pnlKlijenti.osveziPrikaz(); cardLayout.show(pnlSadrzaj, "Klijenti"); });
			
			JMenu mnuVozila = new JMenu("Vozila");
			JMenuItem miModeli = new JMenuItem("Modeli vozila");
			JMenuItem miPrimerci = new JMenuItem("Vozila (primerci)");
			mnuVozila.add(miModeli);
			mnuVozila.add(miPrimerci);
			
			VehicleModelsPanel pnlModeli = new VehicleModelsPanel(ulogovanKorisnik);
			VehiclesPanel pnlVozila = new VehiclesPanel(ulogovanKorisnik);
			pnlSadrzaj.add(pnlModeli, "Modeli");
			pnlSadrzaj.add(pnlVozila, "Vozila");
			miModeli.addActionListener(e -> { pnlModeli.osveziPrikaz(); cardLayout.show(pnlSadrzaj, "Modeli"); });
			miPrimerci.addActionListener(e -> { pnlVozila.osveziPrikaz(); cardLayout.show(pnlSadrzaj, "Vozila"); });
			
			JMenu mnuOstalo = new JMenu("Ostalo");
			JMenuItem miCenovnik = new JMenuItem("Cenovnik");
			JMenuItem miPodesavanja = new JMenuItem("Podesavanja");
			mnuOstalo.add(miCenovnik);
			mnuOstalo.add(miPodesavanja);
			
			CenovnikPanel pnlCenovnik = new CenovnikPanel();
			SettingsPanel pnlPodesavanja = new SettingsPanel();
			pnlSadrzaj.add(pnlCenovnik, "Cenovnik");
			pnlSadrzaj.add(pnlPodesavanja, "Podesavanja");
			miCenovnik.addActionListener(e -> { pnlCenovnik.osveziPrikaz(); cardLayout.show(pnlSadrzaj, "Cenovnik"); });
			miPodesavanja.addActionListener(e -> cardLayout.show(pnlSadrzaj, "Podesavanja"));
			
			JMenu mnuIzvestaji = new JMenu("Izvestaji");
			JMenuItem miPregledIzvestaja = new JMenuItem("Pregled izvestaja");
			mnuIzvestaji.add(miPregledIzvestaja);
			
			ReportPanel pnlIzvestaj = new ReportPanel();
			pnlSadrzaj.add(pnlIzvestaj, "Izvestaj");
			miPregledIzvestaja.addActionListener(e -> cardLayout.show(pnlSadrzaj, "Izvestaj"));
			
			JMenu mnuPretplate = new JMenu("Pretplate");
			JMenuItem miPregledPretplata = new JMenuItem("Pregled pretplata");
			mnuPretplate.add(miPregledPretplata);
			
			SubscriptionsPanel pnlPretplate = new SubscriptionsPanel(ulogovanKorisnik);
			pnlSadrzaj.add(pnlPretplate, "Pretplate");
			miPregledPretplata.addActionListener(e -> { pnlPretplate.osveziPrikaz(); cardLayout.show(pnlSadrzaj, "Pretplate"); });
			
			JMenu mnuRezervacije = new JMenu("Rezervacije");
			JMenuItem miPregledRezervacija = new JMenuItem("Pregled rezervacija");
			mnuRezervacije.add(miPregledRezervacija);
			
			ReservationsPanel pnlRezervacije = new ReservationsPanel(ulogovanKorisnik);
			pnlSadrzaj.add(pnlRezervacije, "Rezervacije");
			miPregledRezervacija.addActionListener(e -> { pnlRezervacije.osveziPrikaz(); cardLayout.show(pnlSadrzaj, "Rezervacije"); });
			
			JMenu mnuIzdavanja = new JMenu("Izdavanja");
			JMenuItem miPregledIzdavanja = new JMenuItem("Pregled izdavanja");
			mnuIzdavanja.add(miPregledIzdavanja);
			
			RentalsPanel pnlIzdavanja = new RentalsPanel(ulogovanKorisnik);
			pnlSadrzaj.add(pnlIzdavanja, "Izdavanja");
			miPregledIzdavanja.addActionListener(e -> { pnlIzdavanja.osveziPrikaz(); cardLayout.show(pnlSadrzaj, "Izdavanja"); });
			
			menuBar.add(mnuKorisnici);
			menuBar.add(mnuVozila);
			menuBar.add(mnuPretplate);
			menuBar.add(mnuRezervacije);
			menuBar.add(mnuIzdavanja);
			menuBar.add(mnuOstalo);
			menuBar.add(mnuIzvestaji);
			
		} 
		else if (ulogovanKorisnik.getUloga() == Role.AGENT) {
			JMenu mnuKlijenti = new JMenu("Klijenti");
			JMenuItem miPregledKlijenata = new JMenuItem("Pregled klijenata");
			mnuKlijenti.add(miPregledKlijenata);
			
			ClientsPanel pnlKlijenti = new ClientsPanel();
			pnlSadrzaj.add(pnlKlijenti, "Klijenti");
			miPregledKlijenata.addActionListener(e -> { pnlKlijenti.osveziPrikaz(); cardLayout.show(pnlSadrzaj, "Klijenti"); });
			
			JMenu mnuPretplate = new JMenu("Pretplate");
			JMenuItem miPregledPretplata = new JMenuItem("Pregled pretplata");
			mnuPretplate.add(miPregledPretplata);
			
			SubscriptionsPanel pnlPretplate = new SubscriptionsPanel(ulogovanKorisnik);
			pnlSadrzaj.add(pnlPretplate, "Pretplate");
			miPregledPretplata.addActionListener(e -> { pnlPretplate.osveziPrikaz(); cardLayout.show(pnlSadrzaj, "Pretplate"); });
			
			JMenu mnuRezervacije = new JMenu("Rezervacije");
			JMenuItem miPregledRezervacija = new JMenuItem("Pregled rezervacija");
			mnuRezervacije.add(miPregledRezervacija);
			
			ReservationsPanel pnlRezervacije = new ReservationsPanel(ulogovanKorisnik);
			pnlSadrzaj.add(pnlRezervacije, "Rezervacije");
			miPregledRezervacija.addActionListener(e -> { pnlRezervacije.osveziPrikaz(); cardLayout.show(pnlSadrzaj, "Rezervacije"); });
			
			JMenu mnuIzdavanja = new JMenu("Izdavanja");
			JMenuItem miPregledIzdavanja = new JMenuItem("Pregled izdavanja");
			mnuIzdavanja.add(miPregledIzdavanja);
			
			RentalsPanel pnlIzdavanja = new RentalsPanel(ulogovanKorisnik);
			pnlSadrzaj.add(pnlIzdavanja, "Izdavanja");
			miPregledIzdavanja.addActionListener(e -> { pnlIzdavanja.osveziPrikaz(); cardLayout.show(pnlSadrzaj, "Izdavanja"); });
			
			JMenu mnuVozila = new JMenu("Vozila");
			JMenuItem miModeli = new JMenuItem("Modeli vozila");
			JMenuItem miPregledVozila = new JMenuItem("Pregled vozila");
			mnuVozila.add(miModeli);
			mnuVozila.add(miPregledVozila);
			
			VehicleModelsPanel pnlModeli = new VehicleModelsPanel(ulogovanKorisnik);
			VehiclesPanel pnlVozila = new VehiclesPanel(ulogovanKorisnik);
			pnlSadrzaj.add(pnlModeli, "Modeli");
			pnlSadrzaj.add(pnlVozila, "Vozila");
			miModeli.addActionListener(e -> { pnlModeli.osveziPrikaz(); cardLayout.show(pnlSadrzaj, "Modeli"); });
			miPregledVozila.addActionListener(e -> { pnlVozila.osveziPrikaz(); cardLayout.show(pnlSadrzaj, "Vozila"); });
			
			menuBar.add(mnuKlijenti);
			menuBar.add(mnuPretplate);
			menuBar.add(mnuRezervacije);
			menuBar.add(mnuIzdavanja);
			menuBar.add(mnuVozila);
			
		} 
		else if (ulogovanKorisnik.getUloga() == Role.CLIENT) {
			JMenu mnuVozila = new JMenu("Vozila");
			JMenuItem miPretraga = new JMenuItem("Pretraga vozila");
			mnuVozila.add(miPretraga);
			
			VehicleSearchPanel pnlPretraga = new VehicleSearchPanel(ulogovanKorisnik);
			pnlSadrzaj.add(pnlPretraga, "Pretraga");
			miPretraga.addActionListener(e -> cardLayout.show(pnlSadrzaj, "Pretraga"));
			
			JMenu mnuRezervacije = new JMenu("Rezervacije");
			JMenuItem miMojeRezervacije = new JMenuItem("Moje rezervacije");
			mnuRezervacije.add(miMojeRezervacije);
			
			ReservationsPanel pnlRezervacije = new ReservationsPanel(ulogovanKorisnik);
			pnlSadrzaj.add(pnlRezervacije, "MojeRezervacije");
			miMojeRezervacije.addActionListener(e -> { pnlRezervacije.osveziPrikaz(); cardLayout.show(pnlSadrzaj, "MojeRezervacije"); });
			
			JMenu mnuPretplata = new JMenu("Subscription");
			JMenuItem miMojaPretplata = new JMenuItem("Moja pretplata");
			mnuPretplata.add(miMojaPretplata);
			
			SubscriptionsPanel pnlPretplate = new SubscriptionsPanel(ulogovanKorisnik);
			pnlSadrzaj.add(pnlPretplate, "MojaPretplata");
			miMojaPretplata.addActionListener(e -> { pnlPretplate.osveziPrikaz(); cardLayout.show(pnlSadrzaj, "MojaPretplata"); });
			
			menuBar.add(mnuVozila);
			menuBar.add(mnuRezervacije);
			menuBar.add(mnuPretplata);
		}
		
		JMenu mnuNalog = new JMenu("Nalog");
		JMenuItem miOdjava = new JMenuItem("Odjavi se");
		miOdjava.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				LoginWindow lp = new LoginWindow();
				lp.setVisible(true);
				MainWindow.this.dispose();
			}
		});

		
		mnuNalog.add(miOdjava);
		menuBar.add(mnuNalog);
		
		setJMenuBar(menuBar);
	}
}

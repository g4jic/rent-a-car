package gui.panels;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;

import enums.ReservationStatus;
import enums.Role;
import gui.tableModels.ReservationTableModel;
import manager.ManagerFactory;
import models.User;
import models.Reservation;

public class ReservationsPanel extends JPanel {

	private JTable tabela;
	private ReservationTableModel model;
	private User ulogovanKorisnik;

	public ReservationsPanel(User ulogovanKorisnik) {
		this.ulogovanKorisnik = ulogovanKorisnik;
		setLayout(new BorderLayout());

		ArrayList<Reservation> rezervacije;
		if (ulogovanKorisnik.getUloga() == Role.CLIENT) {
			rezervacije = ManagerFactory.getInstance().getRezervacijaManager().getRezervacijeKlijenta(ulogovanKorisnik.getId());
		} else {
			rezervacije = ManagerFactory.getInstance().getRezervacijaManager().getRezervacije();
		}
		
		model = new ReservationTableModel(rezervacije);
		tabela = new JTable(model);
		tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tabela.getTableHeader().setReorderingAllowed(false);
		
		JScrollPane scrollPane = new JScrollPane(tabela);
		add(scrollPane, BorderLayout.CENTER);

		JPanel pnlDugmici = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		
		if (ulogovanKorisnik.getUloga() == Role.CLIENT) {
			JButton btnOtkazi = new JButton("Otkazi");
			pnlDugmici.add(btnOtkazi);
			
			btnOtkazi.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					int row = tabela.getSelectedRow();
					if (row == -1) return;
					Reservation r = model.getRezervacijaAt(row);
					if (r.getStatus() == ReservationStatus.PENDING) {
						ManagerFactory.getInstance().getRezervacijaManager().otkazi(r.getId());
						osveziPrikaz();
					} else {
						JOptionPane.showMessageDialog(ReservationsPanel.this, "Mozete otkazati samo rezervacije na cekanju.", "Greska", JOptionPane.WARNING_MESSAGE);
					}
				}
			});
		} else if (ulogovanKorisnik.getUloga() == Role.AGENT) {
			JButton btnPotvrdi = new JButton("Potvrdi");
			JButton btnOdbij = new JButton("Odbij");
			JButton btnIzdaj = new JButton("Izdaj vozilo");
			JButton btnNijeSePojavio = new JButton("Nije se pojavio (Otkazi)");
			pnlDugmici.add(btnPotvrdi);
			pnlDugmici.add(btnOdbij);
			pnlDugmici.add(btnIzdaj);
			pnlDugmici.add(btnNijeSePojavio);
			
			btnPotvrdi.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					int row = tabela.getSelectedRow();
					if (row == -1) return;
					Reservation r = model.getRezervacijaAt(row);
					if (r.getStatus() == enums.ReservationStatus.PENDING) {
						java.util.ArrayList<models.Vehicle> svaVozila = ManagerFactory.getInstance().getVoziloManager().getVozila();
						java.util.ArrayList<models.Rental> svaIzdavanja = ManagerFactory.getInstance().getIzdavanjeManager().getIzdavanja();
						boolean dostupno = ManagerFactory.getInstance().getRezervacijaManager().jeDostupanModel(r.getModelId(), r.getDatumPreuzimanja(), r.getDatumVracanja(), svaVozila, svaIzdavanja);
						
						if (!dostupno) {
							JOptionPane.showMessageDialog(ReservationsPanel.this, "Nema slobodnih primeraka ovog vozila u datom periodu. Ne mozete potvrditi rezervaciju.", "Greska", JOptionPane.ERROR_MESSAGE);
							return;
						}
						
						ManagerFactory.getInstance().getRezervacijaManager().potvrdi(r.getId());
						osveziPrikaz();
					} else {
						JOptionPane.showMessageDialog(ReservationsPanel.this, "Mozete potvrditi samo rezervacije na cekanju.", "Greska", JOptionPane.WARNING_MESSAGE);
					}
				}
			});
			
			btnOdbij.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					int row = tabela.getSelectedRow();
					if (row == -1) return;
					Reservation r = model.getRezervacijaAt(row);
					if (r.getStatus() == enums.ReservationStatus.PENDING) {
						ManagerFactory.getInstance().getRezervacijaManager().odbij(r.getId());
						osveziPrikaz();
					} else {
						JOptionPane.showMessageDialog(ReservationsPanel.this, "Mozete odbiti samo rezervacije na cekanju.", "Greska", JOptionPane.WARNING_MESSAGE);
					}
				}
			});
			
			btnIzdaj.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					int row = tabela.getSelectedRow();
					if (row == -1) {
						JOptionPane.showMessageDialog(ReservationsPanel.this, "Izaberite rezervaciju.", "Greska", JOptionPane.WARNING_MESSAGE);
						return;
					}
					Reservation r = model.getRezervacijaAt(row);
					if (r.getStatus() != enums.ReservationStatus.CONFIRMED) {
						JOptionPane.showMessageDialog(ReservationsPanel.this, "Mozete izdati vozilo samo za POTVRDJENE rezervacije.", "Greska", JOptionPane.WARNING_MESSAGE);
						return;
					}
					
					if (java.time.LocalDate.now().isBefore(r.getDatumPreuzimanja())) {
						JOptionPane.showMessageDialog(ReservationsPanel.this, "Ne mozete izdati vozilo pre datuma preuzimanja rezervacije (" + r.getDatumPreuzimanja().format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy.")) + ").", "Greska", JOptionPane.ERROR_MESSAGE);
						return;
					}

					models.Rental postojece = ManagerFactory.getInstance().getIzdavanjeManager().pronadjiPoRezervaciji(r.getId());
					if (postojece != null) {
						JOptionPane.showMessageDialog(ReservationsPanel.this, "Vehicle za ovu rezervaciju je vec izdato!", "Greska", JOptionPane.ERROR_MESSAGE);
						return;
					}
					
					gui.dialogs.RentalDialog dialog = new gui.dialogs.RentalDialog(null, r, ulogovanKorisnik);
					dialog.setVisible(true);
					osveziPrikaz();
				}
			});
			
			btnNijeSePojavio.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					int row = tabela.getSelectedRow();
					if (row == -1) return;
					Reservation r = model.getRezervacijaAt(row);
					if (r.getStatus() == enums.ReservationStatus.CONFIRMED) {
						models.Rental postojece = ManagerFactory.getInstance().getIzdavanjeManager().pronadjiPoRezervaciji(r.getId());
						if (postojece != null) {
							JOptionPane.showMessageDialog(ReservationsPanel.this, "Ne mozete otkazati jer je vozilo za ovu rezervaciju vec izdato (klijent se pojavio).", "Greska", JOptionPane.ERROR_MESSAGE);
							return;
						}
						
						ManagerFactory.getInstance().getRezervacijaManager().otkazi(r.getId());
						osveziPrikaz();
					} else {
						JOptionPane.showMessageDialog(ReservationsPanel.this, "Ova opcija se koristi za otkazivanje POTVRDJENIH rezervacija kada se klijent ne pojavi.", "Greska", JOptionPane.WARNING_MESSAGE);
					}
				}
			});
		} else if (ulogovanKorisnik.getUloga() == Role.ADMINISTRATOR) {
			JButton btnDodaj = new JButton("Dodaj");
			JButton btnIzmeni = new JButton("Izmeni");
			JButton btnObrisi = new JButton("Obrisi");
			pnlDugmici.add(btnDodaj);
			pnlDugmici.add(btnIzmeni);
			pnlDugmici.add(btnObrisi);
			
			btnDodaj.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					gui.dialogs.AdminRezervacijaDijalog dialog = new gui.dialogs.AdminRezervacijaDijalog(null, null);
					dialog.setVisible(true);
					osveziPrikaz();
				}
			});

			btnIzmeni.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					int row = tabela.getSelectedRow();
					if (row == -1) {
						JOptionPane.showMessageDialog(ReservationsPanel.this, "Izaberite rezervaciju za izmenu.", "Greska", JOptionPane.WARNING_MESSAGE);
						return;
					}
					Reservation r = model.getRezervacijaAt(row);
					gui.dialogs.AdminRezervacijaDijalog dialog = new gui.dialogs.AdminRezervacijaDijalog(null, r);
					dialog.setVisible(true);
					osveziPrikaz();
				}
			});

			btnObrisi.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					int row = tabela.getSelectedRow();
					if (row == -1) {
						JOptionPane.showMessageDialog(ReservationsPanel.this, "Izaberite rezervaciju za brisanje.", "Greska", JOptionPane.WARNING_MESSAGE);
						return;
					}
					Reservation r = model.getRezervacijaAt(row);
					int izbor = JOptionPane.showConfirmDialog(ReservationsPanel.this, "Da li ste sigurni da zelite da obrisete rezervaciju ID: " + r.getId() + "?", "Potvrda", JOptionPane.YES_NO_OPTION);
					if (izbor == JOptionPane.YES_OPTION) {
						ManagerFactory.getInstance().getRezervacijaManager().delete(r.getId());
						osveziPrikaz();
					}
				}
			});
		}

		add(pnlDugmici, BorderLayout.SOUTH);
	}

	public void osveziPrikaz() {
		ArrayList<Reservation> rezervacije;
		if (ulogovanKorisnik.getUloga() == Role.CLIENT) {
			rezervacije = ManagerFactory.getInstance().getRezervacijaManager().getRezervacijeKlijenta(ulogovanKorisnik.getId());
		} else {
			rezervacije = ManagerFactory.getInstance().getRezervacijaManager().getRezervacije();
		}
		model.setRezervacije(rezervacije);
	}
}

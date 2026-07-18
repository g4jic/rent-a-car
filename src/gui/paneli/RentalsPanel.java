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

import enums.Role;
import gui.tableModels.RentalTableModel;
import manager.ManagerFactory;
import models.Rental;
import models.User;

public class RentalsPanel extends JPanel {

	private JTable tabela;
	private RentalTableModel model;
	private User ulogovanKorisnik;

	public RentalsPanel(User ulogovanKorisnik) {
		this.ulogovanKorisnik = ulogovanKorisnik;
		setLayout(new BorderLayout());

		ArrayList<Rental> izdavanja = ManagerFactory.getInstance().getIzdavanjeManager().getIzdavanja();
		
		model = new RentalTableModel(izdavanja);
		tabela = new JTable(model);
		tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tabela.getTableHeader().setReorderingAllowed(false);
		
		JScrollPane scrollPane = new JScrollPane(tabela);
		add(scrollPane, BorderLayout.CENTER);

		if (ulogovanKorisnik.getUloga() == Role.AGENT) {
			JPanel pnlDugmici = new JPanel(new FlowLayout(FlowLayout.RIGHT));
			JButton btnVrati = new JButton("Vrati vozilo");
			pnlDugmici.add(btnVrati);
			add(pnlDugmici, BorderLayout.SOUTH);

			btnVrati.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					int row = tabela.getSelectedRow();
					if (row == -1) {
						JOptionPane.showMessageDialog(RentalsPanel.this, "Izaberite izdavanje.", "Greska", JOptionPane.WARNING_MESSAGE);
						return;
					}
					Rental i = model.getIzdavanjeAt(row);
					if (i.getDatumVracanja() != null) {
						JOptionPane.showMessageDialog(RentalsPanel.this, "Ovo vozilo je vec vraceno.", "Greska", JOptionPane.WARNING_MESSAGE);
						return;
					}
					gui.dialogs.ReturnVehicleDialog dialog = new gui.dialogs.ReturnVehicleDialog(null, i);
					dialog.setVisible(true);
					osveziPrikaz();
				}
			});
		} else if (ulogovanKorisnik.getUloga() == Role.ADMINISTRATOR) {
			JPanel pnlDugmici = new JPanel(new FlowLayout(FlowLayout.RIGHT));
			JButton btnDodaj = new JButton("Dodaj");
			JButton btnIzmeni = new JButton("Izmeni");
			JButton btnObrisi = new JButton("Obrisi");
			pnlDugmici.add(btnDodaj);
			pnlDugmici.add(btnIzmeni);
			pnlDugmici.add(btnObrisi);
			add(pnlDugmici, BorderLayout.SOUTH);

			btnDodaj.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					gui.dialogs.AdminRentalDialog dialog = new gui.dialogs.AdminRentalDialog(null, null);
					dialog.setVisible(true);
					osveziPrikaz();
				}
			});

			btnIzmeni.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					int row = tabela.getSelectedRow();
					if (row == -1) {
						JOptionPane.showMessageDialog(RentalsPanel.this, "Izaberite izdavanje za izmenu.", "Greska", JOptionPane.WARNING_MESSAGE);
						return;
					}
					Rental i = model.getIzdavanjeAt(row);
					gui.dialogs.AdminRentalDialog dialog = new gui.dialogs.AdminRentalDialog(null, i);
					dialog.setVisible(true);
					osveziPrikaz();
				}
			});

			btnObrisi.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					int row = tabela.getSelectedRow();
					if (row == -1) {
						JOptionPane.showMessageDialog(RentalsPanel.this, "Izaberite izdavanje za brisanje.", "Greska", JOptionPane.WARNING_MESSAGE);
						return;
					}
					Rental i = model.getIzdavanjeAt(row);
					int izbor = JOptionPane.showConfirmDialog(RentalsPanel.this, "Da li ste sigurni da zelite da obrisete izdavanje ID: " + i.getId() + "?", "Potvrda", JOptionPane.YES_NO_OPTION);
					if (izbor == JOptionPane.YES_OPTION) {
						ManagerFactory.getInstance().getIzdavanjeManager().delete(i.getId());
						
						models.Vehicle v = ManagerFactory.getInstance().getVoziloManager().findById(i.getVoziloId());
						if (v != null) {
							v.setStatus(enums.VehicleStatus.DOSTUPNO);
							ManagerFactory.getInstance().getVoziloManager().edit(v);
						}
						models.Reservation r = ManagerFactory.getInstance().getRezervacijaManager().findById(i.getRezervacijaId());
						if (r != null) {
							r.setStatus(enums.ReservationStatus.CONFIRMED);
							ManagerFactory.getInstance().getRezervacijaManager().edit(r);
						}
						
						osveziPrikaz();
					}
				}
			});
		}
	}

	public void osveziPrikaz() {
		ArrayList<Rental> izdavanja = ManagerFactory.getInstance().getIzdavanjeManager().getIzdavanja();
		model.setIzdavanja(izdavanja);
	}
}

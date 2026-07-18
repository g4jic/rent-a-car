package gui.panels;

import java.awt.BorderLayout;
import java.util.ArrayList;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;

import enums.Role;
import gui.tableModels.SubscriptionTableModel;
import manager.ManagerFactory;
import models.User;
import models.Subscription;

public class SubscriptionsPanel extends JPanel {

	private JTable tabela;
	private SubscriptionTableModel model;
	private User ulogovanKorisnik;

	public SubscriptionsPanel(User ulogovanKorisnik) {
		this.ulogovanKorisnik = ulogovanKorisnik;
		setLayout(new BorderLayout());

		ArrayList<Subscription> pretplate;
		if (ulogovanKorisnik.getUloga() == Role.CLIENT) {
			pretplate = ManagerFactory.getInstance().getPretplataManager().getPretplateKlijenta(ulogovanKorisnik.getId());
		} else {
			pretplate = ManagerFactory.getInstance().getPretplataManager().getPretplate();
		}
		
		model = new SubscriptionTableModel(pretplate);
		tabela = new JTable(model);
		tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tabela.getTableHeader().setReorderingAllowed(false);
		
		JScrollPane scrollPane = new JScrollPane(tabela);
		add(scrollPane, BorderLayout.CENTER);
		
		if (ulogovanKorisnik.getUloga() == Role.CLIENT) {
			JPanel pnlDugmici = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
			javax.swing.JButton btnKupi = new javax.swing.JButton("Podnesi zahtev za pretplatu");
			pnlDugmici.add(btnKupi);
			add(pnlDugmici, BorderLayout.SOUTH);
			
			btnKupi.addActionListener(e -> {
				models.Customer k = (models.Customer) ulogovanKorisnik;
				if (k.getKategorija() == enums.ClientCategory.NONE) {
					javax.swing.JOptionPane.showMessageDialog(this, "Nema svrhe da kupujete pretplatu jer vasa category ne nudi popust.", "Upozorenje", javax.swing.JOptionPane.WARNING_MESSAGE);
					return;
				}
				
				Subscription aktivna = ManagerFactory.getInstance().getPretplataManager().getAktivnaPretplata(ulogovanKorisnik.getId());
				if (aktivna != null) {
					javax.swing.JOptionPane.showMessageDialog(this, "Vec imate aktivnu pretplatu do: " + aktivna.getDatumKraja().format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy.")), "Greska", javax.swing.JOptionPane.WARNING_MESSAGE);
					return;
				}
				for (Subscription p : ManagerFactory.getInstance().getPretplataManager().getPretplateKlijenta(ulogovanKorisnik.getId())) {
					if (p.getStatus() == enums.RequestStatus.PENDING) {
						javax.swing.JOptionPane.showMessageDialog(this, "Vec imate zahtev na cekanju.", "Greska", javax.swing.JOptionPane.WARNING_MESSAGE);
						return;
					}
				}
				
				double cena = ManagerFactory.getInstance().getCenovnikManager().getVazecaCena("GODISNJA_PRETPLATA");
				if (cena == 0) {
					javax.swing.JOptionPane.showMessageDialog(this, "Cena godisnje pretplate nije definisana u cenovniku.", "Greska", javax.swing.JOptionPane.ERROR_MESSAGE);
					return;
				}
				
				int potvrda = javax.swing.JOptionPane.showConfirmDialog(this, "Da li zelite da podnesete zahtev za pretplatu po ceni od " + cena + " din?", "Podnosenje zahteva", javax.swing.JOptionPane.YES_NO_OPTION);
				if (potvrda == javax.swing.JOptionPane.YES_OPTION) {
					ManagerFactory.getInstance().getPretplataManager().podnesiZahtevZaPretplatu(ulogovanKorisnik.getId(), cena);
					osveziPrikaz();
					boolean odbijeno = false;
					for (Subscription p : ManagerFactory.getInstance().getPretplataManager().getPretplateKlijenta(ulogovanKorisnik.getId())) {
						if (p.getStatus() == enums.RequestStatus.REJECTED && p.getDatumPocetka().isEqual(java.time.LocalDate.now())) {
							odbijeno = true;
						}
					}
					if (k.getLateReturnsCount() > 5) {
						javax.swing.JOptionPane.showMessageDialog(this, "Vas zahtev je automatski odbijen jer imate vise od 5 kasnjenja pri vracanju vozila.", "Odbijeno", javax.swing.JOptionPane.ERROR_MESSAGE);
					} else {
						javax.swing.JOptionPane.showMessageDialog(this, "Zahtev uspesno podnet! Sacekajte odobrenje agenta.", "Uspesno", javax.swing.JOptionPane.INFORMATION_MESSAGE);
					}
				}
			});
		} else if (ulogovanKorisnik.getUloga() == Role.AGENT) {
			JPanel pnlDugmici = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
			javax.swing.JButton btnOdobri = new javax.swing.JButton("Odobri");
			javax.swing.JButton btnOdbij = new javax.swing.JButton("Odbij");
			pnlDugmici.add(btnOdobri);
			pnlDugmici.add(btnOdbij);
			add(pnlDugmici, BorderLayout.SOUTH);
			
			btnOdobri.addActionListener(e -> {
				int row = tabela.getSelectedRow();
				if (row == -1) {
					javax.swing.JOptionPane.showMessageDialog(this, "Izaberite zahtev.", "Greska", javax.swing.JOptionPane.WARNING_MESSAGE);
					return;
				}
				Subscription p = model.getPretplataAt(row);
				if (p.getStatus() == enums.RequestStatus.PENDING) {
					ManagerFactory.getInstance().getPretplataManager().promeniStatus(p.getId(), enums.RequestStatus.ODOBRENA);
					osveziPrikaz();
				} else {
					javax.swing.JOptionPane.showMessageDialog(this, "Mozete odobriti samo zahteve na cekanju.", "Greska", javax.swing.JOptionPane.WARNING_MESSAGE);
				}
			});
			
			btnOdbij.addActionListener(e -> {
				int row = tabela.getSelectedRow();
				if (row == -1) {
					javax.swing.JOptionPane.showMessageDialog(this, "Izaberite zahtev.", "Greska", javax.swing.JOptionPane.WARNING_MESSAGE);
					return;
				}
				Subscription p = model.getPretplataAt(row);
				if (p.getStatus() == enums.RequestStatus.PENDING) {
					ManagerFactory.getInstance().getPretplataManager().promeniStatus(p.getId(), enums.RequestStatus.REJECTED);
					osveziPrikaz();
				} else {
					javax.swing.JOptionPane.showMessageDialog(this, "Mozete odbiti samo zahteve na cekanju.", "Greska", javax.swing.JOptionPane.WARNING_MESSAGE);
				}
			});
		} else if (ulogovanKorisnik.getUloga() == Role.ADMINISTRATOR) {
			JPanel pnlDugmici = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
			javax.swing.JButton btnDodaj = new javax.swing.JButton("Dodaj");
			javax.swing.JButton btnIzmeni = new javax.swing.JButton("Izmeni");
			javax.swing.JButton btnObrisi = new javax.swing.JButton("Obrisi");
			pnlDugmici.add(btnDodaj);
			pnlDugmici.add(btnIzmeni);
			pnlDugmici.add(btnObrisi);
			add(pnlDugmici, BorderLayout.SOUTH);

			btnDodaj.addActionListener(e -> {
				gui.dialogs.AdminSubscriptionDialog dialog = new gui.dialogs.AdminSubscriptionDialog(null, null);
				dialog.setVisible(true);
				osveziPrikaz();
			});

			btnIzmeni.addActionListener(e -> {
				int row = tabela.getSelectedRow();
				if (row == -1) {
					javax.swing.JOptionPane.showMessageDialog(this, "Izaberite pretplatu za izmenu.", "Greska", javax.swing.JOptionPane.WARNING_MESSAGE);
					return;
				}
				Subscription p = model.getPretplataAt(row);
				gui.dialogs.AdminSubscriptionDialog dialog = new gui.dialogs.AdminSubscriptionDialog(null, p);
				dialog.setVisible(true);
				osveziPrikaz();
			});

			btnObrisi.addActionListener(e -> {
				int row = tabela.getSelectedRow();
				if (row == -1) {
					javax.swing.JOptionPane.showMessageDialog(this, "Izaberite pretplatu za brisanje.", "Greska", javax.swing.JOptionPane.WARNING_MESSAGE);
					return;
				}
				Subscription p = model.getPretplataAt(row);
				int izbor = javax.swing.JOptionPane.showConfirmDialog(this, "Da li ste sigurni da zelite da obrisete pretplatu ID: " + p.getId() + "?", "Potvrda", javax.swing.JOptionPane.YES_NO_OPTION);
				if (izbor == javax.swing.JOptionPane.YES_OPTION) {
					ManagerFactory.getInstance().getPretplataManager().delete(p.getId());
					osveziPrikaz();
				}
			});
		}
	}

	public void osveziPrikaz() {
		ArrayList<Subscription> pretplate;
		if (ulogovanKorisnik.getUloga() == Role.CLIENT) {
			pretplate = ManagerFactory.getInstance().getPretplataManager().getPretplateKlijenta(ulogovanKorisnik.getId());
		} else {
			pretplate = ManagerFactory.getInstance().getPretplataManager().getPretplate();
		}
		model.setPretplate(pretplate);
	}
}

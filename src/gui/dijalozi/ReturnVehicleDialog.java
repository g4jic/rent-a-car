package gui.dialogs;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import enums.VehicleStatus;
import manager.ManagerFactory;
import models.Rental;
import models.Reservation;
import models.Vehicle;

public class ReturnVehicleDialog extends JDialog {

	private JTextField txtKmVracanje;
	private Rental izdavanje;

	public ReturnVehicleDialog(JFrame owner, Rental izdavanje) {
		super(owner, "Vracanje vozila", true);
		this.izdavanje = izdavanje;
		
		setSize(300, 150);
		setLocationRelativeTo(owner);
		
		JPanel pnlForma = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.anchor = GridBagConstraints.WEST;
		
		pnlForma.add(new JLabel("Kilometraza pri vracanju:"), gbc(gbc, 0, 0));
		txtKmVracanje = new JTextField(10); pnlForma.add(txtKmVracanje, gbc(gbc, 1, 0));
		
		add(pnlForma, BorderLayout.CENTER);
		
		JPanel pnlDugmici = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		JButton btnVrati = new JButton("Potvrdi vracanje");
		JButton btnOdustani = new JButton("Odustani");
		pnlDugmici.add(btnVrati);
		pnlDugmici.add(btnOdustani);
		add(pnlDugmici, BorderLayout.SOUTH);
		
		btnOdustani.addActionListener(e -> dispose());
		
		btnVrati.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				save();
			}
		});
	}
	
	private GridBagConstraints gbc(GridBagConstraints c, int x, int y) {
		c.gridx = x;
		c.gridy = y;
		return c;
	}
	
	private void save() {
		try {
			double kmVracanje = Double.parseDouble(txtKmVracanje.getText().trim());
			if (kmVracanje < izdavanje.getKmPreuzimanje()) {
				JOptionPane.showMessageDialog(this, "Kilometraza ne moze biti manja od preuzete.", "Greska", JOptionPane.ERROR_MESSAGE);
				return;
			}
			
			LocalDate danas = LocalDate.now();
			ManagerFactory.getInstance().getIzdavanjeManager().vratiVozilo(izdavanje.getId(), kmVracanje, danas);
			
			Vehicle v = ManagerFactory.getInstance().getVoziloManager().findById(izdavanje.getVoziloId());
			if (v != null) {
				v.setStatus(VehicleStatus.DOSTUPNO);
				v.setKilometraza(kmVracanje);
				ManagerFactory.getInstance().getVoziloManager().edit(v);
			}
			Reservation r = ManagerFactory.getInstance().getRezervacijaManager().findById(izdavanje.getRezervacijaId());
			if (r != null && danas.isAfter(r.getDatumVracanja())) {
				long zakasnjenjeDani = java.time.temporal.ChronoUnit.DAYS.between(r.getDatumVracanja(), danas);
				double kaznaPoDanu = ManagerFactory.getInstance().getCenovnikManager().getVazecaCena("KAZNA_PO_DANU");
				double ukupnaKazna = zakasnjenjeDani * kaznaPoDanu;
				r.setKazna(ukupnaKazna);
				ManagerFactory.getInstance().getRezervacijaManager().edit(r);
				
				models.User k = ManagerFactory.getInstance().getKorisnikManager().findById(r.getKlijentId());
				if (k instanceof models.Customer) {
					models.Customer kl = (models.Customer) k;
					kl.setLateReturnsCount(kl.getLateReturnsCount() + 1);
					ManagerFactory.getInstance().getKorisnikManager().save();
				}
				
				JOptionPane.showMessageDialog(this, "Vehicle je uspesno vraceno. Customer je zakasnio " + zakasnjenjeDani + " dana. Dodata je kazna u iznosu od " + ukupnaKazna + " RSD.", "Informacija", JOptionPane.INFORMATION_MESSAGE);
			} else {
				JOptionPane.showMessageDialog(this, "Vehicle je uspesno vraceno.", "Informacija", JOptionPane.INFORMATION_MESSAGE);
			}
			
			dispose();
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "Kilometraza mora biti broj.", "Greska", JOptionPane.ERROR_MESSAGE);
		}
	}
}

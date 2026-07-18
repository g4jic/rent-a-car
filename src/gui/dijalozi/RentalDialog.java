package gui.dialogs;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import enums.VehicleStatus;
import manager.ManagerFactory;
import models.User;
import models.Reservation;
import models.Vehicle;

public class RentalDialog extends JDialog {

	private JComboBox<VoziloWrapper> cbVozila;
	private JTextField txtKmPreuzimanje;
	private JLabel lblUsluge;
	private JLabel lblCenaUsluga;
	private Reservation rezervacija;
	private User agent;
	
	private String finalUsluge;
	private double finalCenaUsluga;

	public RentalDialog(JFrame owner, Reservation rezervacija, User agent) {
		super(owner, "Rental vozila", true);
		this.rezervacija = rezervacija;
		this.agent = agent;
		
		this.finalUsluge = rezervacija.getDodatneUsluge() != null ? rezervacija.getDodatneUsluge() : "";
		this.finalCenaUsluga = rezervacija.getCenaDodatnihUsluga();
		
		setSize(400, 300);
		setLocationRelativeTo(owner);
		
		JPanel pnlForma = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.anchor = GridBagConstraints.WEST;
		
		int y = 0;
		pnlForma.add(new JLabel("Slobodna vozila:"), gbc(gbc, 0, y));
		cbVozila = new JComboBox<>();
		ArrayList<Vehicle> vozila = ManagerFactory.getInstance().getVoziloManager().getSlobodnaVozilaZaModel(rezervacija.getModelId(), ManagerFactory.getInstance().getIzdavanjeManager().getIzdavanja());
		for (Vehicle v : vozila) {
			cbVozila.addItem(new VoziloWrapper(v));
		}
		pnlForma.add(cbVozila, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Kilometraza pri preuzimanju:"), gbc(gbc, 0, y));
		txtKmPreuzimanje = new JTextField(10);
		txtKmPreuzimanje.setEditable(false);
		pnlForma.add(txtKmPreuzimanje, gbc(gbc, 1, y++));
		
		if (cbVozila.getItemCount() > 0) {
			txtKmPreuzimanje.setText(String.valueOf(((VoziloWrapper) cbVozila.getSelectedItem()).getVozilo().getKilometraza()));
		}
		
		cbVozila.addActionListener(e -> {
			VoziloWrapper vw = (VoziloWrapper) cbVozila.getSelectedItem();
			if (vw != null) {
				txtKmPreuzimanje.setText(String.valueOf(vw.getVozilo().getKilometraza()));
			}
		});
		
		pnlForma.add(new JLabel("Dodatne usluge:"), gbc(gbc, 0, y));
		JButton btnDodatneUsluge = new JButton("Izmeni usluge");
		pnlForma.add(btnDodatneUsluge, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Odabrane usluge:"), gbc(gbc, 0, y));
		lblUsluge = new JLabel(formatirajUslugeZaPrikaz(finalUsluge));
		pnlForma.add(lblUsluge, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Cena usluga:"), gbc(gbc, 0, y));
		lblCenaUsluga = new JLabel(String.valueOf(finalCenaUsluga));
		pnlForma.add(lblCenaUsluga, gbc(gbc, 1, y++));
		
		btnDodatneUsluge.addActionListener(e -> {
			AdditionalServicesDialog dud = new AdditionalServicesDialog(RentalDialog.this, finalUsluge);
			dud.setVisible(true);
			if (dud.isPotvrdjeno()) {
				double originalnaCheckboxCena = 0.0;
				String origUsluge = rezervacija.getDodatneUsluge() != null ? rezervacija.getDodatneUsluge() : "";
				if (origUsluge.contains("GPS")) originalnaCheckboxCena += ManagerFactory.getInstance().getCenovnikManager().getVazecaCena("GPS");
				if (origUsluge.contains("CHILD_SEAT")) originalnaCheckboxCena += ManagerFactory.getInstance().getCenovnikManager().getVazecaCena("CHILD_SEAT");
				if (origUsluge.contains("EXTRA_INSURANCE")) originalnaCheckboxCena += ManagerFactory.getInstance().getCenovnikManager().getVazecaCena("EXTRA_INSURANCE");
				
				double cenaProduzenog = rezervacija.getCenaDodatnihUsluga() - originalnaCheckboxCena;
				if (cenaProduzenog < 0) cenaProduzenog = 0.0;
				
				finalCenaUsluga = cenaProduzenog + dud.getUkupnaCena();
				String usrUsluge = dud.getOdabraneUsluge();
				if (cenaProduzenog > 0) {
					if (usrUsluge.isEmpty()) {
						finalUsluge = "PRODUZENO_KORISCENJE";
					} else {
						finalUsluge = "PRODUZENO_KORISCENJE," + usrUsluge;
					}
				} else {
					finalUsluge = usrUsluge;
				}
				lblCenaUsluga.setText(String.valueOf(finalCenaUsluga));
				lblUsluge.setText(formatirajUslugeZaPrikaz(finalUsluge));
			}
		});
		
		add(pnlForma, BorderLayout.CENTER);
		
		JPanel pnlDugmici = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		JButton btnIzdaj = new JButton("Izdaj vozilo");
		JButton btnOdustani = new JButton("Odustani");
		pnlDugmici.add(btnIzdaj);
		pnlDugmici.add(btnOdustani);
		add(pnlDugmici, BorderLayout.SOUTH);
		
		btnOdustani.addActionListener(e -> dispose());
		
		btnIzdaj.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				save();
			}
		});
	}
	
	private String formatirajUslugeZaPrikaz(String usluge) {
		if (usluge == null || usluge.isEmpty()) return "Nema";
		return usluge.replace(",", ", ");
	}
	
	private GridBagConstraints gbc(GridBagConstraints c, int x, int y) {
		c.gridx = x;
		c.gridy = y;
		return c;
	}
	
	private void save() {
		try {
			VoziloWrapper vw = (VoziloWrapper) cbVozila.getSelectedItem();
			if (vw == null) {
				JOptionPane.showMessageDialog(this, "Nema slobodnih vozila za ovaj model.", "Greska", JOptionPane.ERROR_MESSAGE);
				return;
			}
			
			double km = Double.parseDouble(txtKmPreuzimanje.getText().trim());
			ManagerFactory.getInstance().getIzdavanjeManager().izdajVozilo(
				rezervacija.getId(), vw.getVozilo().getId(), agent.getId(), km, finalUsluge, finalCenaUsluga
			);
			vw.getVozilo().setStatus(VehicleStatus.RENTED);
			ManagerFactory.getInstance().getVoziloManager().edit(vw.getVozilo());
			
			JOptionPane.showMessageDialog(this, "Vehicle uspesno izdato.", "Uspesno", JOptionPane.INFORMATION_MESSAGE);
			dispose();
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "Kilometraza mora biti broj.", "Greska", JOptionPane.ERROR_MESSAGE);

		}
	}
	
	private class VoziloWrapper {
		private Vehicle v;
		public VoziloWrapper(Vehicle v) { this.v = v; }
		public Vehicle getVozilo() { return v; }
		@Override public String toString() { return v.getRegistarskaOznaka(); }
	}
}

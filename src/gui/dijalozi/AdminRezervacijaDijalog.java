package gui.dialogs;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import enums.ReservationStatus;
import manager.ManagerFactory;
import models.Reservation;

public class AdminRezervacijaDijalog extends JDialog {

	private JTextField txtKlijentId;
	private JTextField txtModelId;
	private JTextField txtDatumKreiranja;
	private JTextField txtDatumPreuzimanja;
	private JTextField txtDatumVracanja;
	private JComboBox<ReservationStatus> cbStatus;
	private JTextField txtCenaNajma;
	private JTextField txtDodatneUsluge;
	private JTextField txtCenaDodatnih;
	private JTextField txtKazna;

	private Reservation rezervacija;
	private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy.");

	public AdminRezervacijaDijalog(JFrame parent, Reservation rezervacija) {
		super(parent, rezervacija == null ? "Dodavanje rezervacije (Admin)" : "Izmena rezervacije (Admin)", true);
		this.rezervacija = rezervacija;
		
		setSize(400, 500);
		setLocationRelativeTo(parent);
		setLayout(new BorderLayout());

		JPanel pnlUnos = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.anchor = GridBagConstraints.WEST;

		txtKlijentId = new JTextField(15);
		txtModelId = new JTextField(15);
		txtDatumKreiranja = new JTextField(15);
		txtDatumPreuzimanja = new JTextField(15);
		txtDatumVracanja = new JTextField(15);
		cbStatus = new JComboBox<>(ReservationStatus.values());
		txtCenaNajma = new JTextField(15);
		txtDodatneUsluge = new JTextField(15);
		txtCenaDodatnih = new JTextField(15);
		txtKazna = new JTextField(15);

		gbc.gridx = 0; gbc.gridy = 0; pnlUnos.add(new JLabel("Customer ID:"), gbc);
		gbc.gridx = 1; pnlUnos.add(txtKlijentId, gbc);
		gbc.gridx = 0; gbc.gridy = 1; pnlUnos.add(new JLabel("Model ID:"), gbc);
		gbc.gridx = 1; pnlUnos.add(txtModelId, gbc);
		gbc.gridx = 0; gbc.gridy = 2; pnlUnos.add(new JLabel("Datum kreiranja:"), gbc);
		gbc.gridx = 1; pnlUnos.add(txtDatumKreiranja, gbc);
		gbc.gridx = 0; gbc.gridy = 3; pnlUnos.add(new JLabel("Datum preuzimanja:"), gbc);
		gbc.gridx = 1; pnlUnos.add(txtDatumPreuzimanja, gbc);
		gbc.gridx = 0; gbc.gridy = 4; pnlUnos.add(new JLabel("Datum vracanja:"), gbc);
		gbc.gridx = 1; pnlUnos.add(txtDatumVracanja, gbc);
		gbc.gridx = 0; gbc.gridy = 5; pnlUnos.add(new JLabel("Status:"), gbc);
		gbc.gridx = 1; pnlUnos.add(cbStatus, gbc);
		gbc.gridx = 0; gbc.gridy = 6; pnlUnos.add(new JLabel("Cena najma:"), gbc);
		gbc.gridx = 1; pnlUnos.add(txtCenaNajma, gbc);
		gbc.gridx = 0; gbc.gridy = 7; pnlUnos.add(new JLabel("Dodatne usluge:"), gbc);
		gbc.gridx = 1; pnlUnos.add(txtDodatneUsluge, gbc);
		gbc.gridx = 0; gbc.gridy = 8; pnlUnos.add(new JLabel("Cena dodatnih usluga:"), gbc);
		gbc.gridx = 1; pnlUnos.add(txtCenaDodatnih, gbc);
		gbc.gridx = 0; gbc.gridy = 9; pnlUnos.add(new JLabel("Kazna:"), gbc);
		gbc.gridx = 1; pnlUnos.add(txtKazna, gbc);

		if (rezervacija != null) {
			txtKlijentId.setText(String.valueOf(rezervacija.getKlijentId()));
			txtModelId.setText(String.valueOf(rezervacija.getModelId()));
			txtDatumKreiranja.setText(rezervacija.getDatumKreiranja() != null ? rezervacija.getDatumKreiranja().format(formatter) : "");
			txtDatumPreuzimanja.setText(rezervacija.getDatumPreuzimanja() != null ? rezervacija.getDatumPreuzimanja().format(formatter) : "");
			txtDatumVracanja.setText(rezervacija.getDatumVracanja() != null ? rezervacija.getDatumVracanja().format(formatter) : "");
			cbStatus.setSelectedItem(rezervacija.getStatus());
			txtCenaNajma.setText(String.valueOf(rezervacija.getCenaNajma()));
			txtDodatneUsluge.setText(rezervacija.getDodatneUsluge());
			txtCenaDodatnih.setText(String.valueOf(rezervacija.getCenaDodatnihUsluga()));
			txtKazna.setText(String.valueOf(rezervacija.getKazna()));
		}

		add(pnlUnos, BorderLayout.CENTER);

		JPanel pnlDugmici = new JPanel();
		JButton btnSacuvaj = new JButton("Sacuvaj");
		JButton btnOdustani = new JButton("Odustani");

		pnlDugmici.add(btnSacuvaj);
		pnlDugmici.add(btnOdustani);
		add(pnlDugmici, BorderLayout.SOUTH);

		btnSacuvaj.addActionListener(e -> save());
		btnOdustani.addActionListener(e -> dispose());
	}

	private void save() {
		try {
			int klijentId = Integer.parseInt(txtKlijentId.getText().trim());
			int modelId = Integer.parseInt(txtModelId.getText().trim());
			LocalDate dKre = LocalDate.parse(txtDatumKreiranja.getText().trim(), formatter);
			LocalDate dPreuz = LocalDate.parse(txtDatumPreuzimanja.getText().trim(), formatter);
			LocalDate dVrac = LocalDate.parse(txtDatumVracanja.getText().trim(), formatter);
			ReservationStatus status = (ReservationStatus) cbStatus.getSelectedItem();
			double cenaNajma = Double.parseDouble(txtCenaNajma.getText().trim());
			String dodatne = txtDodatneUsluge.getText().trim();
			double cenaDod = txtCenaDodatnih.getText().trim().isEmpty() ? 0.0 : Double.parseDouble(txtCenaDodatnih.getText().trim());
			double kazna = txtKazna.getText().trim().isEmpty() ? 0.0 : Double.parseDouble(txtKazna.getText().trim());

			if (rezervacija == null) {
				Reservation nova = new Reservation(ManagerFactory.getInstance().getRezervacijaManager().generisiId(), klijentId, modelId, dKre, dPreuz, dVrac, status, cenaNajma, dodatne, cenaDod, kazna);
				ManagerFactory.getInstance().getRezervacijaManager().add(nova);
			} else {
				rezervacija.setKlijentId(klijentId);
				rezervacija.setModelId(modelId);
				rezervacija.setDatumKreiranja(dKre);
				rezervacija.setDatumPreuzimanja(dPreuz);
				rezervacija.setDatumVracanja(dVrac);
				rezervacija.setStatus(status);
				rezervacija.setCenaNajma(cenaNajma);
				rezervacija.setDodatneUsluge(dodatne);
				rezervacija.setCenaDodatnihUsluga(cenaDod);
				rezervacija.setKazna(kazna);
				ManagerFactory.getInstance().getRezervacijaManager().edit(rezervacija);
			}
			dispose();
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Neispravan format podataka. Proverite datume (dd.MM.yyyy.) i brojeve.", "Greska", JOptionPane.ERROR_MESSAGE);
		}
	}
}

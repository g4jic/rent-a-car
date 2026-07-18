package gui.dialogs;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import manager.ManagerFactory;
import models.Rental;

public class AdminRentalDialog extends JDialog {

	private JTextField txtRezervacijaId;
	private JTextField txtVoziloId;
	private JTextField txtAgentId;
	private JTextField txtDatumIzdavanja;
	private JTextField txtKmPreuzimanje;
	private JTextField txtDatumVracanja;
	private JTextField txtKmVracanje;
	private JTextField txtDodatneUsluge;
	private JTextField txtCenaDodatnih;

	private Rental izdavanje;
	private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy.");

	public AdminRentalDialog(JFrame parent, Rental izdavanje) {
		super(parent, izdavanje == null ? "Dodavanje izdavanja (Admin)" : "Izmena izdavanja (Admin)", true);
		this.izdavanje = izdavanje;
		
		setSize(400, 450);
		setLocationRelativeTo(parent);
		setLayout(new BorderLayout());

		JPanel pnlUnos = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.anchor = GridBagConstraints.WEST;

		txtRezervacijaId = new JTextField(15);
		txtVoziloId = new JTextField(15);
		txtAgentId = new JTextField(15);
		txtDatumIzdavanja = new JTextField(15);
		txtKmPreuzimanje = new JTextField(15);
		txtDatumVracanja = new JTextField(15);
		txtKmVracanje = new JTextField(15);
		txtDodatneUsluge = new JTextField(15);
		txtCenaDodatnih = new JTextField(15);

		gbc.gridx = 0; gbc.gridy = 0; pnlUnos.add(new JLabel("Reservation ID:"), gbc);
		gbc.gridx = 1; pnlUnos.add(txtRezervacijaId, gbc);
		gbc.gridx = 0; gbc.gridy = 1; pnlUnos.add(new JLabel("Vehicle ID:"), gbc);
		gbc.gridx = 1; pnlUnos.add(txtVoziloId, gbc);
		gbc.gridx = 0; gbc.gridy = 2; pnlUnos.add(new JLabel("Agent ID:"), gbc);
		gbc.gridx = 1; pnlUnos.add(txtAgentId, gbc);
		gbc.gridx = 0; gbc.gridy = 3; pnlUnos.add(new JLabel("Datum izdavanja (dd.MM.yyyy.):"), gbc);
		gbc.gridx = 1; pnlUnos.add(txtDatumIzdavanja, gbc);
		gbc.gridx = 0; gbc.gridy = 4; pnlUnos.add(new JLabel("Km pri preuzimanju:"), gbc);
		gbc.gridx = 1; pnlUnos.add(txtKmPreuzimanje, gbc);
		gbc.gridx = 0; gbc.gridy = 5; pnlUnos.add(new JLabel("Datum vracanja:"), gbc);
		gbc.gridx = 1; pnlUnos.add(txtDatumVracanja, gbc);
		gbc.gridx = 0; gbc.gridy = 6; pnlUnos.add(new JLabel("Km pri vracanju:"), gbc);
		gbc.gridx = 1; pnlUnos.add(txtKmVracanje, gbc);
		gbc.gridx = 0; gbc.gridy = 7; pnlUnos.add(new JLabel("Dodatne usluge (tekst):"), gbc);
		gbc.gridx = 1; pnlUnos.add(txtDodatneUsluge, gbc);
		gbc.gridx = 0; gbc.gridy = 8; pnlUnos.add(new JLabel("Cena dodatnih usluga:"), gbc);
		gbc.gridx = 1; pnlUnos.add(txtCenaDodatnih, gbc);

		if (izdavanje != null) {
			txtRezervacijaId.setText(String.valueOf(izdavanje.getRezervacijaId()));
			txtVoziloId.setText(String.valueOf(izdavanje.getVoziloId()));
			txtAgentId.setText(String.valueOf(izdavanje.getAgentId()));
			txtDatumIzdavanja.setText(izdavanje.getDatumIzdavanja() != null ? izdavanje.getDatumIzdavanja().format(formatter) : "");
			txtKmPreuzimanje.setText(String.valueOf(izdavanje.getKmPreuzimanje()));
			txtDatumVracanja.setText(izdavanje.getDatumVracanja() != null ? izdavanje.getDatumVracanja().format(formatter) : "");
			txtKmVracanje.setText(String.valueOf(izdavanje.getKmVracanje()));
			txtDodatneUsluge.setText(izdavanje.getDodatneUslugeIzdavanje());
			txtCenaDodatnih.setText(String.valueOf(izdavanje.getCenaDodatnihUslugaIzdavanje()));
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
			int rezId = Integer.parseInt(txtRezervacijaId.getText().trim());
			int vozId = Integer.parseInt(txtVoziloId.getText().trim());
			int agId = Integer.parseInt(txtAgentId.getText().trim());
			LocalDate dIzd = LocalDate.parse(txtDatumIzdavanja.getText().trim(), formatter);
			double kmPreuz = Double.parseDouble(txtKmPreuzimanje.getText().trim());
			LocalDate dVrac = txtDatumVracanja.getText().trim().isEmpty() ? null : LocalDate.parse(txtDatumVracanja.getText().trim(), formatter);
			double kmVrac = txtKmVracanje.getText().trim().isEmpty() ? 0.0 : Double.parseDouble(txtKmVracanje.getText().trim());
			String dodatne = txtDodatneUsluge.getText().trim();
			double cenaDod = txtCenaDodatnih.getText().trim().isEmpty() ? 0.0 : Double.parseDouble(txtCenaDodatnih.getText().trim());

			if (izdavanje == null) {
				Rental novo = new Rental(ManagerFactory.getInstance().getIzdavanjeManager().generisiId(), rezId, vozId, agId, dIzd, kmPreuz, dVrac, kmVrac, dodatne, cenaDod);
				ManagerFactory.getInstance().getIzdavanjeManager().add(novo);
			} else {
				izdavanje.setRezervacijaId(rezId);
				izdavanje.setVoziloId(vozId);
				izdavanje.setAgentId(agId);
				izdavanje.setDatumIzdavanja(dIzd);
				izdavanje.setKmPreuzimanje(kmPreuz);
				izdavanje.setDatumVracanja(dVrac);
				izdavanje.setKmVracanje(kmVrac);
				izdavanje.setDodatneUslugeIzdavanje(dodatne);
				izdavanje.setCenaDodatnihUslugaIzdavanje(cenaDod);
				ManagerFactory.getInstance().getIzdavanjeManager().edit(izdavanje);
			}
			dispose();
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Neispravan format podataka. Proverite datume i brojeve.", "Greska", JOptionPane.ERROR_MESSAGE);
		}
	}
}

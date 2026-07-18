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

import enums.RequestStatus;
import manager.ManagerFactory;
import models.Subscription;

public class AdminSubscriptionDialog extends JDialog {

	private JTextField txtKlijentId;
	private JTextField txtDatumPocetka;
	private JTextField txtDatumKraja;
	private JTextField txtCena;
	private JComboBox<RequestStatus> cbStatus;

	private Subscription pretplata;
	private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy.");

	public AdminSubscriptionDialog(JFrame parent, Subscription pretplata) {
		super(parent, pretplata == null ? "Dodavanje pretplate (Admin)" : "Izmena pretplate (Admin)", true);
		this.pretplata = pretplata;
		
		setSize(400, 300);
		setLocationRelativeTo(parent);
		setLayout(new BorderLayout());

		JPanel pnlUnos = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.anchor = GridBagConstraints.WEST;

		txtKlijentId = new JTextField(15);
		txtDatumPocetka = new JTextField(15);
		txtDatumKraja = new JTextField(15);
		txtCena = new JTextField(15);
		cbStatus = new JComboBox<>(RequestStatus.values());

		gbc.gridx = 0; gbc.gridy = 0; pnlUnos.add(new JLabel("Customer ID:"), gbc);
		gbc.gridx = 1; pnlUnos.add(txtKlijentId, gbc);
		gbc.gridx = 0; gbc.gridy = 1; pnlUnos.add(new JLabel("Datum pocetka:"), gbc);
		gbc.gridx = 1; pnlUnos.add(txtDatumPocetka, gbc);
		gbc.gridx = 0; gbc.gridy = 2; pnlUnos.add(new JLabel("Datum kraja:"), gbc);
		gbc.gridx = 1; pnlUnos.add(txtDatumKraja, gbc);
		gbc.gridx = 0; gbc.gridy = 3; pnlUnos.add(new JLabel("Cena:"), gbc);
		gbc.gridx = 1; pnlUnos.add(txtCena, gbc);
		gbc.gridx = 0; gbc.gridy = 4; pnlUnos.add(new JLabel("Status:"), gbc);
		gbc.gridx = 1; pnlUnos.add(cbStatus, gbc);

		if (pretplata != null) {
			txtKlijentId.setText(String.valueOf(pretplata.getKlijentId()));
			txtDatumPocetka.setText(pretplata.getDatumPocetka() != null ? pretplata.getDatumPocetka().format(formatter) : "");
			txtDatumKraja.setText(pretplata.getDatumKraja() != null ? pretplata.getDatumKraja().format(formatter) : "");
			txtCena.setText(String.valueOf(pretplata.getCena()));
			cbStatus.setSelectedItem(pretplata.getStatus());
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
			LocalDate dPoc = txtDatumPocetka.getText().trim().isEmpty() ? null : LocalDate.parse(txtDatumPocetka.getText().trim(), formatter);
			LocalDate dKraj = txtDatumKraja.getText().trim().isEmpty() ? null : LocalDate.parse(txtDatumKraja.getText().trim(), formatter);
			double cena = Double.parseDouble(txtCena.getText().trim());
			RequestStatus status = (RequestStatus) cbStatus.getSelectedItem();

			if (pretplata == null) {
				Subscription nova = new Subscription(ManagerFactory.getInstance().getPretplataManager().generisiId(), klijentId, dPoc, dKraj, cena, status);
				ManagerFactory.getInstance().getPretplataManager().add(nova);
			} else {
				pretplata.setKlijentId(klijentId);
				pretplata.setDatumPocetka(dPoc);
				pretplata.setDatumKraja(dKraj);
				pretplata.setCena(cena);
				pretplata.setStatus(status);
				ManagerFactory.getInstance().getPretplataManager().edit(pretplata);
			}
			dispose();
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Neispravan format podataka. Proverite datume (dd.MM.yyyy.) i brojeve.", "Greska", JOptionPane.ERROR_MESSAGE);
		}
	}
}

package gui.dialogs;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import enums.ClientCategory;
import enums.Gender;
import manager.ManagerFactory;
import models.Customer;
import models.User;

public class ClientDialog extends JDialog {

	private JTextField txtIme, txtPrezime, txtDatumRodjenja, txtTelefon, txtAdresa, txtEmail, txtLozinka, txtDatumVozacke;
	private JComboBox<Gender> cbPol;
	private JComboBox<ClientCategory> cbKategorija;
	private User zaIzmenu;
	private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy.");

	public ClientDialog(JFrame owner, User zaIzmenu) {
		super(owner, zaIzmenu == null ? "Dodavanje klijenta" : "Izmena klijenta", true);
		this.zaIzmenu = zaIzmenu;
		
		setSize(400, 450);
		setLocationRelativeTo(owner);
		
		JPanel pnlForma = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.anchor = GridBagConstraints.WEST;
		
		int y = 0;
		pnlForma.add(new JLabel("Ime:"), gbc(gbc, 0, y));
		txtIme = new JTextField(20); pnlForma.add(txtIme, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Prezime:"), gbc(gbc, 0, y));
		txtPrezime = new JTextField(20); pnlForma.add(txtPrezime, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Gender:"), gbc(gbc, 0, y));
		cbPol = new JComboBox<>(Gender.values()); pnlForma.add(cbPol, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Datum rodjenja:"), gbc(gbc, 0, y));
		txtDatumRodjenja = new JTextField(20); pnlForma.add(txtDatumRodjenja, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Telefon:"), gbc(gbc, 0, y));
		txtTelefon = new JTextField(20); pnlForma.add(txtTelefon, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Adresa:"), gbc(gbc, 0, y));
		txtAdresa = new JTextField(20); pnlForma.add(txtAdresa, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Email (Korisnicko firstName):"), gbc(gbc, 0, y));
		txtEmail = new JTextField(20); pnlForma.add(txtEmail, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Lozinka:"), gbc(gbc, 0, y));
		txtLozinka = new JTextField(20); pnlForma.add(txtLozinka, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Datum vozacke:"), gbc(gbc, 0, y));
		txtDatumVozacke = new JTextField(20); pnlForma.add(txtDatumVozacke, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Kategorija:"), gbc(gbc, 0, y));
		cbKategorija = new JComboBox<>(ClientCategory.values()); pnlForma.add(cbKategorija, gbc(gbc, 1, y++));
		
		if (zaIzmenu != null && zaIzmenu instanceof Customer) {
			Customer k = (Customer) zaIzmenu;
			txtIme.setText(k.getFirstName());
			txtPrezime.setText(k.getLastName());
			cbPol.setSelectedItem(k.getPol());
			txtDatumRodjenja.setText(k.getBirthDate().format(formatter));
			txtTelefon.setText(k.getPhone());
			txtAdresa.setText(k.getAddress());
			txtEmail.setText(k.getUsername());
			txtLozinka.setText(k.getPassword());
			txtDatumVozacke.setText(k.getDatumVozacke().format(formatter));
			cbKategorija.setSelectedItem(k.getKategorija());
			txtEmail.setEnabled(false);
		}
		
		add(pnlForma, BorderLayout.CENTER);
		
		JPanel pnlDugmici = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		JButton btnSacuvaj = new JButton("Sacuvaj");
		JButton btnOdustani = new JButton("Odustani");
		pnlDugmici.add(btnSacuvaj);
		pnlDugmici.add(btnOdustani);
		add(pnlDugmici, BorderLayout.SOUTH);
		
		btnOdustani.addActionListener(e -> dispose());
		
		btnSacuvaj.addActionListener(new ActionListener() {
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
			String firstName = txtIme.getText().trim();
			String lastName = txtPrezime.getText().trim();
			Gender pol = (Gender) cbPol.getSelectedItem();
			LocalDate birthDate = LocalDate.parse(txtDatumRodjenja.getText().trim(), formatter);
			String phone = txtTelefon.getText().trim();
			String address = txtAdresa.getText().trim();
			String korIme = txtEmail.getText().trim();
			String password = txtLozinka.getText().trim();
			LocalDate datumVozacke = LocalDate.parse(txtDatumVozacke.getText().trim(), formatter);
			ClientCategory kat = (ClientCategory) cbKategorija.getSelectedItem();
			
			if (firstName.isEmpty() || lastName.isEmpty() || phone.isEmpty() || address.isEmpty() || korIme.isEmpty() || password.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Sva polja moraju biti popunjena.", "Greska", JOptionPane.ERROR_MESSAGE);
				return;
			}
			
			if (zaIzmenu == null && ManagerFactory.getInstance().getKorisnikManager().findByUsername(korIme) != null) {
				JOptionPane.showMessageDialog(this, "Email vec postoji.", "Greska", JOptionPane.ERROR_MESSAGE);
				return;
			}
			
			int id = zaIzmenu == null ? 0 : zaIzmenu.getId();
			boolean aktivan = zaIzmenu == null ? true : zaIzmenu.isAktivan();
			int lateReturnsCount = zaIzmenu == null ? 0 : ((Customer)zaIzmenu).getLateReturnsCount();
			
			Customer k = new Customer(id, firstName, lastName, pol, birthDate, phone, address, korIme, password, aktivan, datumVozacke, kat, null, lateReturnsCount);
			
			if (zaIzmenu == null) {
				ManagerFactory.getInstance().getKorisnikManager().add(k);
			} else {
				ManagerFactory.getInstance().getKorisnikManager().edit(k);
			}
			
			dispose();
		} catch (DateTimeParseException ex) {
			JOptionPane.showMessageDialog(this, "Datumi moraju biti u formatu dd.MM.yyyy.", "Greska", JOptionPane.ERROR_MESSAGE);
		}
	}
}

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

import enums.Gender;
import enums.EducationLevel;
import enums.Role;
import manager.ManagerFactory;
import models.Administrator;
import models.Agent;
import models.User;
import models.Employee;

public class EmployeeDialog extends JDialog {

	private JTextField txtIme, txtPrezime, txtDatumRodjenja, txtTelefon, txtAdresa, txtKorisnickoIme, txtLozinka, txtGodineStaza;
	private JComboBox<Gender> cbPol;
	private JComboBox<EducationLevel> cbStrucnaSprema;
	private JComboBox<Role> cbUloga;
	private User zaIzmenu;
	private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy.");

	public EmployeeDialog(JFrame owner, User zaIzmenu) {
		super(owner, zaIzmenu == null ? "Dodavanje zaposlenog" : "Izmena zaposlenog", true);
		this.zaIzmenu = zaIzmenu;
		
		setSize(400, 500);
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
		
		pnlForma.add(new JLabel("Korisnicko firstName:"), gbc(gbc, 0, y));
		txtKorisnickoIme = new JTextField(20); pnlForma.add(txtKorisnickoIme, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Lozinka:"), gbc(gbc, 0, y));
		txtLozinka = new JTextField(20); pnlForma.add(txtLozinka, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Strucna sprema:"), gbc(gbc, 0, y));
		cbStrucnaSprema = new JComboBox<>(EducationLevel.values()); pnlForma.add(cbStrucnaSprema, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Godine staza:"), gbc(gbc, 0, y));
		txtGodineStaza = new JTextField(20); pnlForma.add(txtGodineStaza, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Role:"), gbc(gbc, 0, y));
		cbUloga = new JComboBox<>(new Role[]{Role.ADMINISTRATOR, Role.AGENT}); pnlForma.add(cbUloga, gbc(gbc, 1, y++));
		
		if (zaIzmenu != null && zaIzmenu instanceof Employee) {
			Employee z = (Employee) zaIzmenu;
			txtIme.setText(z.getFirstName());
			txtPrezime.setText(z.getLastName());
			cbPol.setSelectedItem(z.getPol());
			txtDatumRodjenja.setText(z.getBirthDate().format(formatter));
			txtTelefon.setText(z.getPhone());
			txtAdresa.setText(z.getAddress());
			txtKorisnickoIme.setText(z.getUsername());
			txtLozinka.setText(z.getPassword());
			cbStrucnaSprema.setSelectedItem(z.getStrucnaSprema());
			txtGodineStaza.setText(String.valueOf(z.getYearsOfExperience()));
			cbUloga.setSelectedItem(z.getUloga());
			txtKorisnickoIme.setEnabled(false);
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
			String korIme = txtKorisnickoIme.getText().trim();
			String password = txtLozinka.getText().trim();
			EducationLevel sprema = (EducationLevel) cbStrucnaSprema.getSelectedItem();
			int staz = Integer.parseInt(txtGodineStaza.getText().trim());
			Role uloga = (Role) cbUloga.getSelectedItem();
			
			if (firstName.isEmpty() || lastName.isEmpty() || phone.isEmpty() || address.isEmpty() || korIme.isEmpty() || password.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Sva polja moraju biti popunjena.", "Greska", JOptionPane.ERROR_MESSAGE);
				return;
			}
			
			if (zaIzmenu == null && ManagerFactory.getInstance().getKorisnikManager().findByUsername(korIme) != null) {
				JOptionPane.showMessageDialog(this, "Korisnicko firstName vec postoji.", "Greska", JOptionPane.ERROR_MESSAGE);
				return;
			}
			
			int id = zaIzmenu == null ? 0 : zaIzmenu.getId();
			boolean aktivan = zaIzmenu == null ? true : zaIzmenu.isAktivan();
			
			Employee z;
			if (uloga == Role.ADMINISTRATOR) {
				z = new Administrator(id, firstName, lastName, pol, birthDate, phone, address, korIme, password, aktivan, sprema, staz);
			} else {
				z = new Agent(id, firstName, lastName, pol, birthDate, phone, address, korIme, password, aktivan, sprema, staz);
			}
			
			if (zaIzmenu == null) {
				ManagerFactory.getInstance().getKorisnikManager().add(z);
			} else {
				ManagerFactory.getInstance().getKorisnikManager().edit(z);
			}
			
			dispose();
		} catch (DateTimeParseException ex) {
			JOptionPane.showMessageDialog(this, "Datum rodjenja mora biti u formatu dd.MM.yyyy.", "Greska", JOptionPane.ERROR_MESSAGE);
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "Godine staza moraju biti broj.", "Greska", JOptionPane.ERROR_MESSAGE);
		}
	}
}

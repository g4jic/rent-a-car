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

import manager.ManagerFactory;
import models.PricelistItem;

public class CenovnikDijalog extends JDialog {

	private JComboBox<String> cbTip;
	private JTextField txtCena, txtDatumPocetka, txtDatumKraja;
	private PricelistItem zaIzmenu;
	private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy.");

	public CenovnikDijalog(JFrame owner, PricelistItem zaIzmenu) {
		super(owner, zaIzmenu == null ? "Dodavanje stavke" : "Izmena stavke", true);
		this.zaIzmenu = zaIzmenu;
		
		setSize(350, 300);
		setLocationRelativeTo(owner);
		
		JPanel pnlForma = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.anchor = GridBagConstraints.WEST;
		
		int y = 0;
		pnlForma.add(new JLabel("Tip:"), gbc(gbc, 0, y));
		String[] tipovi = {
			"GODISNJA_PRETPLATA", "NAJAM_ECONOMY", "NAJAM_STANDARD", "NAJAM_FAMILY", "NAJAM_LUXURY",
			"GPS", "CHILD_SEAT", "EXTRA_INSURANCE", "PRODUZENO_KORISCENJE",
			"KAZNA_PO_DANU", "POPUST_STUDENT", "POPUST_PENZIONER", "POPUST_FIRMA"
		};
		cbTip = new JComboBox<>(tipovi); 
		cbTip.setEditable(true);
		pnlForma.add(cbTip, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Cena/Popust:"), gbc(gbc, 0, y));
		txtCena = new JTextField(15); pnlForma.add(txtCena, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Datum pocetka:"), gbc(gbc, 0, y));
		txtDatumPocetka = new JTextField(15); pnlForma.add(txtDatumPocetka, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Datum kraja:"), gbc(gbc, 0, y));
		txtDatumKraja = new JTextField(15); pnlForma.add(txtDatumKraja, gbc(gbc, 1, y++));
		
		if (zaIzmenu != null) {
			cbTip.setSelectedItem(zaIzmenu.getTip());
			txtCena.setText(String.valueOf(zaIzmenu.getCena()));
			txtDatumPocetka.setText(zaIzmenu.getDatumPocetka().format(formatter));
			txtDatumKraja.setText(zaIzmenu.getDatumKraja().format(formatter));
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
			String tip = (String) cbTip.getSelectedItem();
			double cena = Double.parseDouble(txtCena.getText().trim());
			LocalDate datumOd = LocalDate.parse(txtDatumPocetka.getText().trim(), formatter);
			LocalDate datumDo = LocalDate.parse(txtDatumKraja.getText().trim(), formatter);
			
			if (datumOd.isAfter(datumDo)) {
				JOptionPane.showMessageDialog(this, "Datum pocetka mora biti pre datuma kraja.", "Greska", JOptionPane.ERROR_MESSAGE);
				return;
			}
			
			int id = zaIzmenu == null ? 0 : zaIzmenu.getId();
			PricelistItem s = new PricelistItem(id, tip, cena, datumOd, datumDo);
			
			if (zaIzmenu == null) {
				ManagerFactory.getInstance().getCenovnikManager().add(s);
			} else {
				ManagerFactory.getInstance().getCenovnikManager().edit(s);
			}
			
			dispose();
		} catch (DateTimeParseException ex) {
			JOptionPane.showMessageDialog(this, "Datumi moraju biti u formatu dd.MM.yyyy.", "Greska", JOptionPane.ERROR_MESSAGE);
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "Cena mora biti broj.", "Greska", JOptionPane.ERROR_MESSAGE);
		}
	}
}

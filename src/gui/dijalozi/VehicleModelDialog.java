package gui.dialogs;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import enums.VehicleCategory;
import manager.ManagerFactory;
import models.VehicleModel;

public class VehicleModelDialog extends JDialog {

	private JTextField txtNaziv, txtProizvodjac;
	private JComboBox<VehicleCategory> cbKategorija;
	private VehicleModel zaIzmenu;

	public VehicleModelDialog(JFrame owner, VehicleModel zaIzmenu) {
		super(owner, zaIzmenu == null ? "Dodavanje modela vozila" : "Izmena modela vozila", true);
		this.zaIzmenu = zaIzmenu;
		
		setSize(350, 250);
		setLocationRelativeTo(owner);
		
		JPanel pnlForma = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.anchor = GridBagConstraints.WEST;
		
		int y = 0;
		pnlForma.add(new JLabel("Naziv:"), gbc(gbc, 0, y));
		txtNaziv = new JTextField(15); pnlForma.add(txtNaziv, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Proizvodjac:"), gbc(gbc, 0, y));
		txtProizvodjac = new JTextField(15); pnlForma.add(txtProizvodjac, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Kategorija:"), gbc(gbc, 0, y));
		cbKategorija = new JComboBox<>(VehicleCategory.values()); pnlForma.add(cbKategorija, gbc(gbc, 1, y++));
		
		if (zaIzmenu != null) {
			txtNaziv.setText(zaIzmenu.getNaziv());
			txtProizvodjac.setText(zaIzmenu.getProizvodjac());
			cbKategorija.setSelectedItem(zaIzmenu.getKategorija());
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
		String naziv = txtNaziv.getText().trim();
		String proizvodjac = txtProizvodjac.getText().trim();
		VehicleCategory kat = (VehicleCategory) cbKategorija.getSelectedItem();
		
		if (naziv.isEmpty() || proizvodjac.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Sva polja moraju biti popunjena.", "Greska", JOptionPane.ERROR_MESSAGE);
			return;
		}
		
		int id = zaIzmenu == null ? 0 : zaIzmenu.getId();
		VehicleModel m = new VehicleModel(id, naziv, proizvodjac, kat);
		
		if (zaIzmenu == null) {
			ManagerFactory.getInstance().getModelVozilaManager().add(m);
		} else {
			ManagerFactory.getInstance().getModelVozilaManager().edit(m);
		}
		
		dispose();
	}
}

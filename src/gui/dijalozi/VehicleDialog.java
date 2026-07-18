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
import models.VehicleModel;
import models.Vehicle;

public class VehicleDialog extends JDialog {

	private JComboBox<ModelVozilaWrapper> cbModeli;
	private JTextField txtRegistarskaOznaka, txtKilometraza;
	private Vehicle zaIzmenu;

	public VehicleDialog(JFrame owner, Vehicle zaIzmenu) {
		super(owner, zaIzmenu == null ? "Dodavanje vozila" : "Izmena vozila", true);
		this.zaIzmenu = zaIzmenu;
		
		setSize(350, 250);
		setLocationRelativeTo(owner);
		
		JPanel pnlForma = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.anchor = GridBagConstraints.WEST;
		
		int y = 0;
		pnlForma.add(new JLabel("Model:"), gbc(gbc, 0, y));
		cbModeli = new JComboBox<>();
		ArrayList<VehicleModel> models = ManagerFactory.getInstance().getModelVozilaManager().getModeli();
		for (VehicleModel m : models) {
			cbModeli.addItem(new ModelVozilaWrapper(m));
		}
		pnlForma.add(cbModeli, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Registarska oznaka:"), gbc(gbc, 0, y));
		txtRegistarskaOznaka = new JTextField(15); pnlForma.add(txtRegistarskaOznaka, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Kilometraza:"), gbc(gbc, 0, y));
		txtKilometraza = new JTextField(15); pnlForma.add(txtKilometraza, gbc(gbc, 1, y++));
		
		if (zaIzmenu != null) {
			for (int i = 0; i < cbModeli.getItemCount(); i++) {
				if (cbModeli.getItemAt(i).getModel().getId() == zaIzmenu.getModelId()) {
					cbModeli.setSelectedIndex(i);
					break;
				}
			}
			txtRegistarskaOznaka.setText(zaIzmenu.getRegistarskaOznaka());
			txtKilometraza.setText(String.valueOf(zaIzmenu.getKilometraza()));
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
			ModelVozilaWrapper mw = (ModelVozilaWrapper) cbModeli.getSelectedItem();
			if (mw == null) {
				JOptionPane.showMessageDialog(this, "Morate izabrati model.", "Greska", JOptionPane.ERROR_MESSAGE);
				return;
			}
			int modelId = mw.getModel().getId();
			String reg = txtRegistarskaOznaka.getText().trim();
			double km = Double.parseDouble(txtKilometraza.getText().trim());
			
			if (reg.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Sva polja moraju biti popunjena.", "Greska", JOptionPane.ERROR_MESSAGE);
				return;
			}
			
			int id = zaIzmenu == null ? 0 : zaIzmenu.getId();
			VehicleStatus status = zaIzmenu == null ? VehicleStatus.DOSTUPNO : zaIzmenu.getStatus();
			
			Vehicle v = new Vehicle(id, modelId, reg, status, km);
			
			if (zaIzmenu == null) {
				ManagerFactory.getInstance().getVoziloManager().add(v);
			} else {
				ManagerFactory.getInstance().getVoziloManager().edit(v);
			}
			
			dispose();
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "Kilometraza mora biti broj.", "Greska", JOptionPane.ERROR_MESSAGE);
		}
	}
	private class ModelVozilaWrapper {
		private VehicleModel model;
		public ModelVozilaWrapper(VehicleModel m) { this.model = m; }
		public VehicleModel getModel() { return model; }
		@Override public String toString() { return model.getProizvodjac() + " " + model.getNaziv(); }
	}
}

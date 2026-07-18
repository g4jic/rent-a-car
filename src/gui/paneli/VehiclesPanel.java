package gui.panels;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;

import gui.tableModels.VehicleTableModel;
import manager.ManagerFactory;
import models.Vehicle;

public class VehiclesPanel extends JPanel {

	private JTable tabela;
	private VehicleTableModel model;

	public VehiclesPanel(models.User ulogovanKorisnik) {
		setLayout(new BorderLayout());

		ArrayList<Vehicle> vozila = ManagerFactory.getInstance().getVoziloManager().getVozila();
		
		model = new VehicleTableModel(vozila);
		tabela = new JTable(model);
		tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tabela.getTableHeader().setReorderingAllowed(false);
		
		JScrollPane scrollPane = new JScrollPane(tabela);
		add(scrollPane, BorderLayout.CENTER);

		if (ulogovanKorisnik != null && ulogovanKorisnik.getUloga() == enums.Role.ADMINISTRATOR) {
			JPanel pnlDugmici = new JPanel(new FlowLayout(FlowLayout.RIGHT));
			JButton btnDodaj = new JButton("Dodaj");
			JButton btnIzmeni = new JButton("Izmeni");
			JButton btnObrisi = new JButton("Obrisi");

			pnlDugmici.add(btnDodaj);
			pnlDugmici.add(btnIzmeni);
			pnlDugmici.add(btnObrisi);
			add(pnlDugmici, BorderLayout.SOUTH);

			btnDodaj.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				gui.dialogs.VehicleDialog dialog = new gui.dialogs.VehicleDialog(null, null);
				dialog.setVisible(true);
				osveziPrikaz();
			}
		});

		btnIzmeni.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int row = tabela.getSelectedRow();
				if (row == -1) {
					JOptionPane.showMessageDialog(VehiclesPanel.this, "Izaberite vozilo za izmenu.", "Greska", JOptionPane.WARNING_MESSAGE);
					return;
				}
				Vehicle v = model.getVoziloAt(row);
				gui.dialogs.VehicleDialog dialog = new gui.dialogs.VehicleDialog(null, v);
				dialog.setVisible(true);
				osveziPrikaz();
			}
		});

		btnObrisi.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int row = tabela.getSelectedRow();
				if (row == -1) {
					JOptionPane.showMessageDialog(VehiclesPanel.this, "Izaberite vozilo za brisanje.", "Greska", JOptionPane.WARNING_MESSAGE);
					return;
				}
				Vehicle v = model.getVoziloAt(row);
				int izbor = JOptionPane.showConfirmDialog(VehiclesPanel.this, "Da li ste sigurni da zelite da obrisete vozilo " + v.getRegistarskaOznaka() + "?", "Potvrda", JOptionPane.YES_NO_OPTION);
				if (izbor == JOptionPane.YES_OPTION) {
					ManagerFactory.getInstance().getVoziloManager().delete(v.getId());
					osveziPrikaz();
				}
			}
		});
		}
	}

	public void osveziPrikaz() {
		ArrayList<Vehicle> vozila = ManagerFactory.getInstance().getVoziloManager().getVozila();
		model.setVozila(vozila);
	}
}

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

import gui.tableModels.VehicleModelTableModel;
import manager.ManagerFactory;
import models.VehicleModel;

public class VehicleModelsPanel extends JPanel {

	private JTable tabela;
	private VehicleModelTableModel model;

	public VehicleModelsPanel(models.User ulogovanKorisnik) {
		setLayout(new BorderLayout());

		ArrayList<VehicleModel> models = ManagerFactory.getInstance().getModelVozilaManager().getModeli();
		
		model = new VehicleModelTableModel(models);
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
					gui.dialogs.VehicleModelDialog dialog = new gui.dialogs.VehicleModelDialog(null, null);
					dialog.setVisible(true);
					osveziPrikaz();
				}
			});

			btnIzmeni.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					int row = tabela.getSelectedRow();
					if (row == -1) {
						JOptionPane.showMessageDialog(VehicleModelsPanel.this, "Izaberite model za izmenu.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
						return;
					}
					VehicleModel mv = model.getModelVozilaAt(row);
					gui.dialogs.VehicleModelDialog dialog = new gui.dialogs.VehicleModelDialog(null, mv);
					dialog.setVisible(true);
					osveziPrikaz();
				}
			});

			btnObrisi.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					int row = tabela.getSelectedRow();
					if (row == -1) {
						JOptionPane.showMessageDialog(VehicleModelsPanel.this, "Izaberite model za brisanje.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
						return;
					}
					int pot = JOptionPane.showConfirmDialog(VehicleModelsPanel.this, "Da li ste sigurni?", "Potvrda", JOptionPane.YES_NO_OPTION);
					if (pot == JOptionPane.YES_OPTION) {
						VehicleModel mv = model.getModelVozilaAt(row);
						ManagerFactory.getInstance().getModelVozilaManager().delete(mv.getId());
						osveziPrikaz();
					}
				}
			});
		}


	}

	public void osveziPrikaz() {
		ArrayList<VehicleModel> models = ManagerFactory.getInstance().getModelVozilaManager().getModeli();
		model.setModeli(models);
	}
}

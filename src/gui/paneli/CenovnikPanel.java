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

import gui.tableModels.CenovnikTableModel;
import manager.ManagerFactory;
import models.PricelistItem;

public class CenovnikPanel extends JPanel {

	private JTable tabela;
	private CenovnikTableModel model;

	public CenovnikPanel() {
		setLayout(new BorderLayout());

		ArrayList<PricelistItem> stavke = ManagerFactory.getInstance().getCenovnikManager().getStavke();
		
		model = new CenovnikTableModel(stavke);
		tabela = new JTable(model);
		tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tabela.getTableHeader().setReorderingAllowed(false);
		
		JScrollPane scrollPane = new JScrollPane(tabela);
		add(scrollPane, BorderLayout.CENTER);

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
				gui.dialogs.CenovnikDijalog dialog = new gui.dialogs.CenovnikDijalog(null, null);
				dialog.setVisible(true);
				osveziPrikaz();
			}
		});

		btnIzmeni.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int row = tabela.getSelectedRow();
				if (row == -1) {
					JOptionPane.showMessageDialog(CenovnikPanel.this, "Izaberite stavku za izmenu.", "Greska", JOptionPane.WARNING_MESSAGE);
					return;
				}
				PricelistItem s = model.getCenovnikStavkaAt(row);
				gui.dialogs.CenovnikDijalog dialog = new gui.dialogs.CenovnikDijalog(null, s);
				dialog.setVisible(true);
				osveziPrikaz();
			}
		});

		btnObrisi.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int row = tabela.getSelectedRow();
				if (row == -1) {
					JOptionPane.showMessageDialog(CenovnikPanel.this, "Izaberite stavku za brisanje.", "Greska", JOptionPane.WARNING_MESSAGE);
					return;
				}
				PricelistItem s = model.getCenovnikStavkaAt(row);
				int izbor = JOptionPane.showConfirmDialog(CenovnikPanel.this, "Da li ste sigurni da zelite da obrisete stavku " + s.getTip() + "?", "Potvrda", JOptionPane.YES_NO_OPTION);
				if (izbor == JOptionPane.YES_OPTION) {
					ManagerFactory.getInstance().getCenovnikManager().delete(s.getId());
					osveziPrikaz();
				}
			}
		});
	}

	public void osveziPrikaz() {
		ArrayList<PricelistItem> stavke = ManagerFactory.getInstance().getCenovnikManager().getStavke();
		model.setStavke(stavke);
	}
}

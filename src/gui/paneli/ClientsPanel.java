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

import gui.tableModels.UserTableModel;
import manager.ManagerFactory;
import models.User;

public class ClientsPanel extends JPanel {

	private JTable tabela;
	private UserTableModel model;

	public ClientsPanel() {
		setLayout(new BorderLayout());

		ArrayList<User> klijenti = new ArrayList<>(ManagerFactory.getInstance().getKorisnikManager().getKlijenti());
		
		model = new UserTableModel(klijenti);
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
				gui.dialogs.ClientDialog dialog = new gui.dialogs.ClientDialog(null, null);
				dialog.setVisible(true);
				osveziPrikaz();
			}
		});

		btnIzmeni.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int row = tabela.getSelectedRow();
				if (row == -1) {
					JOptionPane.showMessageDialog(ClientsPanel.this, "Izaberite klijenta za izmenu.", "Greska", JOptionPane.WARNING_MESSAGE);
					return;
				}
				User k = model.getKorisnikAt(row);
				gui.dialogs.ClientDialog dialog = new gui.dialogs.ClientDialog(null, k);
				dialog.setVisible(true);
				osveziPrikaz();
			}
		});

		btnObrisi.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int row = tabela.getSelectedRow();
				if (row == -1) {
					JOptionPane.showMessageDialog(ClientsPanel.this, "Izaberite klijenta za brisanje.", "Greska", JOptionPane.WARNING_MESSAGE);
					return;
				}
				User k = model.getKorisnikAt(row);
				int izbor = JOptionPane.showConfirmDialog(ClientsPanel.this, "Da li ste sigurni da zelite da obrisete klijenta " + k.getFirstName() + " " + k.getLastName() + "?", "Potvrda", JOptionPane.YES_NO_OPTION);
				if (izbor == JOptionPane.YES_OPTION) {
					ManagerFactory.getInstance().getKorisnikManager().delete(k.getId());
					osveziPrikaz();
				}
			}
		});
	}

	public void osveziPrikaz() {
		ArrayList<User> klijenti = new ArrayList<>(ManagerFactory.getInstance().getKorisnikManager().getKlijenti());
		model.setKorisnici(klijenti);
	}
}

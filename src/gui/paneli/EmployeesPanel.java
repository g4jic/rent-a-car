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

public class EmployeesPanel extends JPanel {

	private JTable tabela;
	private UserTableModel model;

	public EmployeesPanel() {
		setLayout(new BorderLayout());

		ArrayList<User> zaposleni = new ArrayList<>();
		zaposleni.addAll(ManagerFactory.getInstance().getKorisnikManager().getAdministratori());
		zaposleni.addAll(ManagerFactory.getInstance().getKorisnikManager().getAgenti());
		
		model = new UserTableModel(zaposleni);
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
				gui.dialogs.EmployeeDialog dialog = new gui.dialogs.EmployeeDialog(null, null);
				dialog.setVisible(true);
				osveziPrikaz();
			}
		});

		btnIzmeni.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int row = tabela.getSelectedRow();
				if (row == -1) {
					JOptionPane.showMessageDialog(EmployeesPanel.this, "Izaberite zaposlenog za izmenu.", "Greska", JOptionPane.WARNING_MESSAGE);
					return;
				}
				User k = model.getKorisnikAt(row);
				gui.dialogs.EmployeeDialog dialog = new gui.dialogs.EmployeeDialog(null, k);
				dialog.setVisible(true);
				osveziPrikaz();
			}
		});

		btnObrisi.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int row = tabela.getSelectedRow();
				if (row == -1) {
					JOptionPane.showMessageDialog(EmployeesPanel.this, "Izaberite zaposlenog za brisanje.", "Greska", JOptionPane.WARNING_MESSAGE);
					return;
				}
				User k = model.getKorisnikAt(row);
				int izbor = JOptionPane.showConfirmDialog(EmployeesPanel.this, "Da li ste sigurni da zelite da obrisete zaposlenog " + k.getFirstName() + " " + k.getLastName() + "?", "Potvrda", JOptionPane.YES_NO_OPTION);
				if (izbor == JOptionPane.YES_OPTION) {
					ManagerFactory.getInstance().getKorisnikManager().delete(k.getId());
					osveziPrikaz();
				}
			}
		});
	}

	public void osveziPrikaz() {
		ArrayList<User> zaposleni = new ArrayList<>();
		zaposleni.addAll(ManagerFactory.getInstance().getKorisnikManager().getAdministratori());
		zaposleni.addAll(ManagerFactory.getInstance().getKorisnikManager().getAgenti());
		model.setKorisnici(zaposleni);
	}
}

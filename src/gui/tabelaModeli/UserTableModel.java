package gui.tableModels;

import java.util.ArrayList;

import javax.swing.table.AbstractTableModel;

import models.User;

public class UserTableModel extends AbstractTableModel {

	private ArrayList<User> korisnici;
	private String[] kolone = {"ID", "Ime", "Prezime", "Role", "Korisnicko firstName", "Aktivan"};

	public UserTableModel(ArrayList<User> korisnici) {
		this.korisnici = korisnici;
	}

	@Override
	public int getRowCount() {
		return korisnici.size();
	}

	@Override
	public int getColumnCount() {
		return kolone.length;
	}
	
	@Override
	public String getColumnName(int column) {
		return kolone[column];
	}
	
	@Override
	public Class<?> getColumnClass(int columnIndex) {
		if (columnIndex == 5) return Boolean.class;
		return String.class;
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
		User k = korisnici.get(rowIndex);
		switch (columnIndex) {
			case 0: return k.getId();
			case 1: return k.getFirstName();
			case 2: return k.getLastName();
			case 3: return k.getUloga().toString();
			case 4: return k.getUsername();
			case 5: return k.isAktivan();
			default: return null;
		}
	}
	
	public void setKorisnici(ArrayList<User> korisnici) {
		this.korisnici = korisnici;
		fireTableDataChanged();
	}
	
	public User getKorisnikAt(int row) {
		return korisnici.get(row);
	}
}

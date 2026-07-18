package gui.tableModels;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import javax.swing.table.AbstractTableModel;

import manager.ManagerFactory;
import models.User;
import models.Subscription;

public class SubscriptionTableModel extends AbstractTableModel {

	private ArrayList<Subscription> pretplate;
	private String[] kolone = {"ID", "Customer", "Datum pocetka", "Datum kraja", "Cena", "Status"};
	private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy.");

	public SubscriptionTableModel(ArrayList<Subscription> pretplate) {
		this.pretplate = pretplate;
	}

	@Override
	public int getRowCount() {
		return pretplate.size();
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
		return String.class;
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
		Subscription p = pretplate.get(rowIndex);
		switch (columnIndex) {
			case 0: return p.getId();
			case 1: 
				User k = ManagerFactory.getInstance().getKorisnikManager().findById(p.getKlijentId());
				return k != null ? k.getFirstName() + " " + k.getLastName() : "Nepoznato";
			case 2: return p.getDatumPocetka().format(formatter);
			case 3: return p.getDatumKraja().format(formatter);
			case 4: return p.getCena();
			case 5: return p.getStatus().toString();
			default: return null;
		}
	}
	
	public void setPretplate(ArrayList<Subscription> pretplate) {
		this.pretplate = pretplate;
		fireTableDataChanged();
	}
	
	public Subscription getPretplataAt(int row) {
		return pretplate.get(row);
	}
}

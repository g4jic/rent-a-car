package gui.tableModels;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import javax.swing.table.AbstractTableModel;

import models.PricelistItem;

public class CenovnikTableModel extends AbstractTableModel {

	private ArrayList<PricelistItem> stavke;
	private String[] kolone = {"ID", "Tip", "Cena", "Datum pocetka", "Datum kraja"};
	private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy.");

	public CenovnikTableModel(ArrayList<PricelistItem> stavke) {
		this.stavke = stavke;
	}

	@Override
	public int getRowCount() {
		return stavke.size();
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
	public Object getValueAt(int rowIndex, int columnIndex) {
		PricelistItem c = stavke.get(rowIndex);
		switch (columnIndex) {
			case 0: return c.getId();
			case 1: return c.getTip();
			case 2: return c.getCena();
			case 3: return c.getDatumPocetka().format(formatter);
			case 4: return c.getDatumKraja().format(formatter);
			default: return null;
		}
	}
	
	public void setStavke(ArrayList<PricelistItem> stavke) {
		this.stavke = stavke;
		fireTableDataChanged();
	}
	
	public PricelistItem getCenovnikStavkaAt(int row) {
		return stavke.get(row);
	}
}

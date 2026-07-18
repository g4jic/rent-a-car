package gui.tableModels;

import java.util.ArrayList;

import javax.swing.table.AbstractTableModel;

import models.VehicleModel;

public class VehicleModelTableModel extends AbstractTableModel {

	private ArrayList<VehicleModel> models;
	private String[] kolone = {"ID", "Naziv", "Proizvodjac", "Kategorija"};

	public VehicleModelTableModel(ArrayList<VehicleModel> models) {
		this.models = models;
	}

	@Override
	public int getRowCount() {
		return models.size();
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
		VehicleModel m = models.get(rowIndex);
		switch (columnIndex) {
			case 0: return m.getId();
			case 1: return m.getNaziv();
			case 2: return m.getProizvodjac();
			case 3: return m.getKategorija().toString();
			default: return null;
		}
	}
	
	public void setModeli(ArrayList<VehicleModel> models) {
		this.models = models;
		fireTableDataChanged();
	}
	
	public VehicleModel getModelVozilaAt(int row) {
		return models.get(row);
	}
}

package gui.tableModels;

import java.util.ArrayList;

import javax.swing.table.AbstractTableModel;

import manager.ManagerFactory;
import models.VehicleModel;
import models.Vehicle;

public class VehicleTableModel extends AbstractTableModel {

	private ArrayList<Vehicle> vozila;
	private String[] kolone = {"ID", "Model", "Registarska oznaka", "Status", "Kilometraza"};

	public VehicleTableModel(ArrayList<Vehicle> vozila) {
		this.vozila = vozila;
	}

	@Override
	public int getRowCount() {
		return vozila.size();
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
		Vehicle v = vozila.get(rowIndex);
		switch (columnIndex) {
			case 0: return v.getId();
			case 1: 
				VehicleModel m = ManagerFactory.getInstance().getModelVozilaManager().findById(v.getModelId());
				return m != null ? m.getProizvodjac() + " " + m.getNaziv() : "Nepoznato";
			case 2: return v.getRegistarskaOznaka();
			case 3: return v.getStatus().toString();
			case 4: return v.getKilometraza();
			default: return null;
		}
	}
	
	public void setVozila(ArrayList<Vehicle> vozila) {
		this.vozila = vozila;
		fireTableDataChanged();
	}
	
	public Vehicle getVoziloAt(int row) {
		return vozila.get(row);
	}
}

package gui.tableModels;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import javax.swing.table.AbstractTableModel;

import manager.ManagerFactory;
import models.Rental;
import models.User;
import models.Vehicle;

public class RentalTableModel extends AbstractTableModel {

	private ArrayList<Rental> izdavanja;
	private String[] kolone = {"ID", "Reservation ID", "Vehicle", "Agent", "Datum izdavanja", "Datum vracanja"};
	private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy.");

	public RentalTableModel(ArrayList<Rental> izdavanja) {
		this.izdavanja = izdavanja;
	}

	@Override
	public int getRowCount() {
		return izdavanja.size();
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
		Rental i = izdavanja.get(rowIndex);
		switch (columnIndex) {
			case 0: return i.getId();
			case 1: return i.getRezervacijaId();
			case 2: 
				Vehicle v = ManagerFactory.getInstance().getVoziloManager().findById(i.getVoziloId());
				return v != null ? v.getRegistarskaOznaka() : "Nepoznato";
			case 3: 
				User a = ManagerFactory.getInstance().getKorisnikManager().findById(i.getAgentId());
				return a != null ? a.getFirstName() + " " + a.getLastName() : "Nepoznato";
			case 4: return i.getDatumIzdavanja().format(formatter);
			case 5: return i.getDatumVracanja() != null ? i.getDatumVracanja().format(formatter) : "Nije vraceno";
			default: return null;
		}
	}
	
	public void setIzdavanja(ArrayList<Rental> izdavanja) {
		this.izdavanja = izdavanja;
		fireTableDataChanged();
	}
	
	public Rental getIzdavanjeAt(int row) {
		return izdavanja.get(row);
	}
}

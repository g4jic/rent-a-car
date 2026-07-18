package gui.tableModels;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import javax.swing.table.AbstractTableModel;

import manager.ManagerFactory;
import models.User;
import models.VehicleModel;
import models.Reservation;

public class ReservationTableModel extends AbstractTableModel {

	private ArrayList<Reservation> rezervacije;
	private String[] kolone = {"ID", "Customer", "Model", "Datum preuzimanja", "Datum vracanja", "Status", "Cena najma"};
	private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy.");

	public ReservationTableModel(ArrayList<Reservation> rezervacije) {
		this.rezervacije = rezervacije;
	}

	@Override
	public int getRowCount() {
		return rezervacije.size();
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
		Reservation r = rezervacije.get(rowIndex);
		switch (columnIndex) {
			case 0: return r.getId();
			case 1: 
				User k = ManagerFactory.getInstance().getKorisnikManager().findById(r.getKlijentId());
				return k != null ? k.getFirstName() + " " + k.getLastName() : "Nepoznato";
			case 2: 
				VehicleModel m = ManagerFactory.getInstance().getModelVozilaManager().findById(r.getModelId());
				return m != null ? m.getProizvodjac() + " " + m.getNaziv() : "Nepoznato";
			case 3: return r.getDatumPreuzimanja().format(formatter);
			case 4: return r.getDatumVracanja().format(formatter);
			case 5: return r.getStatus().toString();
			case 6: return r.getCenaNajma();
			default: return null;
		}
	}
	
	public void setRezervacije(ArrayList<Reservation> rezervacije) {
		this.rezervacije = rezervacije;
		fireTableDataChanged();
	}
	
	public Reservation getRezervacijaAt(int row) {
		return rezervacije.get(row);
	}
}

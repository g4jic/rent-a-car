package gui.panels;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import enums.VehicleCategory;
import gui.tableModels.VehicleModelTableModel;
import manager.ManagerFactory;
import models.User;
import models.VehicleModel;
import models.Vehicle;

public class VehicleSearchPanel extends JPanel {

	private JTextField txtNazivProizvodjac;
	private JComboBox<String> cbKategorija;
	private JTextField txtDatumOd;
	private JTextField txtDatumDo;
	private JButton btnPretrazi;
	private JButton btnRezervisi;
	private JTable tabela;
	private VehicleModelTableModel model;
	private User klijent;
	private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy.");

	public VehicleSearchPanel(User klijent) {
		this.klijent = klijent;
		setLayout(new BorderLayout());

		JPanel pnlTop = new JPanel(new FlowLayout(FlowLayout.LEFT));
		pnlTop.add(new JLabel("Naziv/Proizvodjac:"));
		txtNazivProizvodjac = new JTextField(15);
		pnlTop.add(txtNazivProizvodjac);
		
		pnlTop.add(new JLabel("Kategorija:"));
		cbKategorija = new JComboBox<>();
		cbKategorija.addItem("Sve");
		for (VehicleCategory kv : VehicleCategory.values()) {
			cbKategorija.addItem(kv.toString());
		}
		pnlTop.add(cbKategorija);
		
		pnlTop.add(new JLabel("Od (dd.MM.yyyy.):"));
		txtDatumOd = new JTextField(8);
		pnlTop.add(txtDatumOd);
		
		pnlTop.add(new JLabel("Do:"));
		txtDatumDo = new JTextField(8);
		pnlTop.add(txtDatumDo);
		
		btnPretrazi = new JButton("Pretrazi");
		pnlTop.add(btnPretrazi);
		
		add(pnlTop, BorderLayout.NORTH);

		model = new VehicleModelTableModel(new ArrayList<>());
		tabela = new JTable(model);
		tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		add(new JScrollPane(tabela), BorderLayout.CENTER);

		JPanel pnlJug = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		btnRezervisi = new JButton("Rezervisi");
		pnlJug.add(btnRezervisi);
		add(pnlJug, BorderLayout.SOUTH);

		btnPretrazi.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				pretrazi();
			}
		});

		btnRezervisi.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				rezervisi();
			}
		});
	}

	private void pretrazi() {
		String naziv = txtNazivProizvodjac.getText().trim().toLowerCase();
		String kat = (String) cbKategorija.getSelectedItem();
		LocalDate datumOd = null;
		LocalDate datumDo = null;
		
		try {
			if (!txtDatumOd.getText().trim().isEmpty()) {
				datumOd = LocalDate.parse(txtDatumOd.getText().trim(), formatter);
			}
			if (!txtDatumDo.getText().trim().isEmpty()) {
				datumDo = LocalDate.parse(txtDatumDo.getText().trim(), formatter);
			}
		} catch (DateTimeParseException ex) {
			JOptionPane.showMessageDialog(this, "Neispravan format datuma. Koristite dd.MM.yyyy.", "Greska", JOptionPane.ERROR_MESSAGE);
			return;
		}
		
		if (datumOd != null && datumDo != null && datumOd.isAfter(datumDo)) {
			JOptionPane.showMessageDialog(this, "Datum 'Od' mora biti pre datuma 'Do'.", "Greska", JOptionPane.ERROR_MESSAGE);
			return;
		}

		ArrayList<VehicleModel> sviModeli = ManagerFactory.getInstance().getModelVozilaManager().getModeli();
		ArrayList<Vehicle> svaVozila = ManagerFactory.getInstance().getVoziloManager().getVozila();
		ArrayList<VehicleModel> rezultat = new ArrayList<>();

		for (VehicleModel m : sviModeli) {
			if (!naziv.isEmpty() && !m.getNaziv().toLowerCase().contains(naziv) && !m.getProizvodjac().toLowerCase().contains(naziv)) {
				continue;
			}
			if (!kat.equals("Sve") && !m.getKategorija().toString().equals(kat)) {
				continue;
			}
			if (datumOd != null && datumDo != null) {
				if (!ManagerFactory.getInstance().getRezervacijaManager().jeDostupanModel(m.getId(), datumOd, datumDo, svaVozila, null)) {
					continue;
				}
			}
			rezultat.add(m);
		}
		model.setModeli(rezultat);
	}
	
	private void rezervisi() {
		int row = tabela.getSelectedRow();
		if (row == -1) {
			JOptionPane.showMessageDialog(this, "Izaberite model za rezervaciju.", "Greska", JOptionPane.WARNING_MESSAGE);
			return;
		}
		LocalDate datumOd = null;
		LocalDate datumDo = null;
		try {
			datumOd = LocalDate.parse(txtDatumOd.getText().trim(), formatter);
			datumDo = LocalDate.parse(txtDatumDo.getText().trim(), formatter);
		} catch (DateTimeParseException ex) {
			JOptionPane.showMessageDialog(this, "Morate uneti validne datume za rezervaciju.", "Greska", JOptionPane.ERROR_MESSAGE);
			return;
		}
		
		VehicleModel m = model.getModelVozilaAt(row);
		
		if (klijent instanceof models.Customer) {
			models.Customer kl = (models.Customer) klijent;
			if (kl.getDatumVozacke() == null || kl.getDatumVozacke().plusYears(2).isAfter(LocalDate.now())) {
				JOptionPane.showMessageDialog(this, "Ne mozete rezervisati vozilo jer posedujete vozacku dozvolu krace od 2 godine.", "Zabrana rezervacije", JOptionPane.ERROR_MESSAGE);
				return;
			}
			models.Subscription aktivnaPretplata = ManagerFactory.getInstance().getPretplataManager().getAktivnaPretplata(kl.getId());
			if (aktivnaPretplata == null) {
				JOptionPane.showMessageDialog(this, "Morate imati aktivnu pretplatu da biste rezervisali vozilo.", "Zabrana rezervacije", JOptionPane.ERROR_MESSAGE);
				return;
			}
			ArrayList<models.Reservation> rez = ManagerFactory.getInstance().getRezervacijaManager().getRezervacijeKlijenta(kl.getId());
			for (models.Reservation r : rez) {
				if (r.getStatus() == enums.ReservationStatus.CANCELLED) {
					if (r.getDatumPreuzimanja().isEqual(LocalDate.now()) || r.getDatumPreuzimanja().isEqual(LocalDate.now().minusDays(1))) {
						JOptionPane.showMessageDialog(this, "Imate otkazanu rezervaciju u poslednja 24 sata. Nemate pravo na novu rezervaciju.", "Zabrana rezervacije", JOptionPane.ERROR_MESSAGE);
						return;
					}
				}
			}
		}
		
		gui.dialogs.ReservationDialog dialog = new gui.dialogs.ReservationDialog(null, klijent, m, datumOd, datumDo);
		dialog.setVisible(true);
	}
}

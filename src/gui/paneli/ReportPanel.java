package gui.panels;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import org.knowm.xchart.CategoryChart;
import org.knowm.xchart.CategoryChartBuilder;
import org.knowm.xchart.PieChart;
import org.knowm.xchart.PieChartBuilder;
import org.knowm.xchart.XChartPanel;
import org.knowm.xchart.style.Styler.LegendPosition;

import manager.ManagerFactory;
import models.Rental;
import models.User;
import models.VehicleModel;
import models.Reservation;

public class ReportPanel extends JPanel {

	private JComboBox<String> cbTipIzvestaja;
	private JTextField txtDatumOd;
	private JTextField txtDatumDo;
	private JButton btnPrikazi;
	private JPanel chartContainer;
	private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy.");

	public ReportPanel() {
		setLayout(new BorderLayout());

		JPanel pnlTop = new JPanel(new FlowLayout(FlowLayout.LEFT));
		cbTipIzvestaja = new JComboBox<>(new String[]{"Izdavanja po agentima (Bar Chart)", "Rezervacije po statusu (Pie Chart)", "Zarada po modelu (Bar Chart)"});
		pnlTop.add(new JLabel("Tip:"));
		pnlTop.add(cbTipIzvestaja);
		
		pnlTop.add(new JLabel("Od (dd.MM.yyyy.):"));
		txtDatumOd = new JTextField(10);
		pnlTop.add(txtDatumOd);
		
		pnlTop.add(new JLabel("Do:"));
		txtDatumDo = new JTextField(10);
		pnlTop.add(txtDatumDo);
		
		btnPrikazi = new JButton("Prikazi");
		pnlTop.add(btnPrikazi);

		add(pnlTop, BorderLayout.NORTH);

		chartContainer = new JPanel(new BorderLayout());
		add(chartContainer, BorderLayout.CENTER);

		btnPrikazi.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				generisiIzvestaj();
			}
		});
	}

	private void generisiIzvestaj() {
		chartContainer.removeAll();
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
		
		String tip = (String) cbTipIzvestaja.getSelectedItem();
		
		if (tip.equals("Izdavanja po agentima (Bar Chart)")) {
			ArrayList<Rental> svaIzdavanja = ManagerFactory.getInstance().getIzdavanjeManager().getIzdavanja();
			Map<String, Integer> izdavanjePoAgentu = new HashMap<>();
			
			for (Rental i : svaIzdavanja) {
				if (daLiJeUOpsegu(i.getDatumIzdavanja(), datumOd, datumDo)) {
					User agent = ManagerFactory.getInstance().getKorisnikManager().findById(i.getAgentId());
					String imeAgenta = agent != null ? agent.getFirstName() + " " + agent.getLastName() : "Nepoznat (" + i.getAgentId() + ")";
					izdavanjePoAgentu.put(imeAgenta, izdavanjePoAgentu.getOrDefault(imeAgenta, 0) + 1);
				}
			}
			
			if (izdavanjePoAgentu.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Nema podataka za trazeni period.", "Informacija", JOptionPane.INFORMATION_MESSAGE);
				chartContainer.revalidate();
				chartContainer.repaint();
				return;
			}

			CategoryChart chart = new CategoryChartBuilder().width(800).height(600).title("Broj izdavanja po agentu").xAxisTitle("Agent").yAxisTitle("Broj izdavanja").build();
			chart.getStyler().setLegendPosition(LegendPosition.InsideNW);
			
			ArrayList<String> xData = new ArrayList<>(izdavanjePoAgentu.keySet());
			ArrayList<Integer> yData = new ArrayList<>(izdavanjePoAgentu.values());
			chart.addSeries("Izdavanja", xData, yData);
			
			chartContainer.add(new XChartPanel<>(chart), BorderLayout.CENTER);
			
		} else if (tip.equals("Rezervacije po statusu (Pie Chart)")) {
			ArrayList<Reservation> sveRezervacije = ManagerFactory.getInstance().getRezervacijaManager().getRezervacije();
			Map<String, Integer> brojPoStatusu = new HashMap<>();
			
			for (Reservation r : sveRezervacije) {
				if (daLiJeUOpsegu(r.getDatumKreiranja(), datumOd, datumDo)) {
					String status = r.getStatus().toString();
					brojPoStatusu.put(status, brojPoStatusu.getOrDefault(status, 0) + 1);
				}
			}
			
			if (brojPoStatusu.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Nema podataka za trazeni period.", "Informacija", JOptionPane.INFORMATION_MESSAGE);
				chartContainer.revalidate();
				chartContainer.repaint();
				return;
			}
			
			PieChart chart = new PieChartBuilder().width(800).height(600).title("Statusi rezervacija").build();
			for (Map.Entry<String, Integer> entry : brojPoStatusu.entrySet()) {
				chart.addSeries(entry.getKey(), entry.getValue());
			}
			
			chartContainer.add(new XChartPanel<>(chart), BorderLayout.CENTER);
			
		} else if (tip.equals("Zarada po modelu (Bar Chart)")) {
			ArrayList<Reservation> sveRezervacije = ManagerFactory.getInstance().getRezervacijaManager().getRezervacije();
			Map<String, Double> zaradaPoModelu = new HashMap<>();
			
			for (Reservation r : sveRezervacije) {
				if (r.getStatus() == enums.ReservationStatus.CONFIRMED) {
					if (daLiJeUOpsegu(r.getDatumPreuzimanja(), datumOd, datumDo)) {
						VehicleModel model = ManagerFactory.getInstance().getModelVozilaManager().findById(r.getModelId());
						String nazivModela = model != null ? model.getNaziv() : "Nepoznat (" + r.getModelId() + ")";
						zaradaPoModelu.put(nazivModela, zaradaPoModelu.getOrDefault(nazivModela, 0.0) + r.getCenaNajma() + r.getCenaDodatnihUsluga());
					}
				}
			}
			
			if (zaradaPoModelu.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Nema podataka za trazeni period.", "Informacija", JOptionPane.INFORMATION_MESSAGE);
				chartContainer.revalidate();
				chartContainer.repaint();
				return;
			}

			CategoryChart chart = new CategoryChartBuilder().width(800).height(600).title("Zarada po modelu vozila").xAxisTitle("Model").yAxisTitle("Zarada (RSD)").build();
			chart.getStyler().setLegendPosition(LegendPosition.InsideNW);
			
			ArrayList<String> xData = new ArrayList<>(zaradaPoModelu.keySet());
			ArrayList<Double> yData = new ArrayList<>(zaradaPoModelu.values());
			chart.addSeries("Zarada", xData, yData);
			
			chartContainer.add(new XChartPanel<>(chart), BorderLayout.CENTER);
		}
		
		chartContainer.revalidate();
		chartContainer.repaint();
	}
	
	private boolean daLiJeUOpsegu(LocalDate datum, LocalDate od_datum, LocalDate do_datum) {
		if (datum == null) return false;
		if (od_datum != null && datum.isBefore(od_datum)) return false;
		if (do_datum != null && datum.isAfter(do_datum)) return false;
		return true;
	}
}

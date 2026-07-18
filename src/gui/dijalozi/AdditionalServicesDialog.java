package gui.dialogs;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import enums.AdditionalServiceType;
import manager.ManagerFactory;

public class AdditionalServicesDialog extends JDialog {

	private JCheckBox chkGPS, chkSediste, chkOsiguranje;
	private double ukupnaCena = 0.0;
	private String odabraneUsluge = "";
	private boolean potvrdjeno = false;

	public AdditionalServicesDialog(JDialog owner, String prethodnoOdabrane) {
		super(owner, "Odabir dodatnih usluga", true);
		setSize(300, 200);
		setLocationRelativeTo(owner);
		
		JPanel pnlCentar = new JPanel(new GridLayout(3, 1));
		
		chkGPS = new JCheckBox("GPS navigacija");
		chkSediste = new JCheckBox("Decije sediste");
		chkOsiguranje = new JCheckBox("Dodatno osiguranje");
		
		pnlCentar.add(chkGPS);
		pnlCentar.add(chkSediste);
		pnlCentar.add(chkOsiguranje);
		
		if (prethodnoOdabrane != null && !prethodnoOdabrane.isEmpty()) {
			if (prethodnoOdabrane.contains("GPS")) chkGPS.setSelected(true);
			if (prethodnoOdabrane.contains("CHILD_SEAT")) chkSediste.setSelected(true);
			if (prethodnoOdabrane.contains("EXTRA_INSURANCE")) chkOsiguranje.setSelected(true);
		}
		
		add(pnlCentar, BorderLayout.CENTER);
		
		JPanel pnlDugmici = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		JButton btnPotvrdi = new JButton("Potvrdi");
		JButton btnOdustani = new JButton("Odustani");
		pnlDugmici.add(btnPotvrdi);
		pnlDugmici.add(btnOdustani);
		add(pnlDugmici, BorderLayout.SOUTH);
		
		btnOdustani.addActionListener(e -> dispose());
		
		btnPotvrdi.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				ArrayList<String> listaUsluga = new ArrayList<>();
				if (chkGPS.isSelected()) {
					listaUsluga.add(AdditionalServiceType.GPS.name());
					ukupnaCena += ManagerFactory.getInstance().getCenovnikManager().getVazecaCena("GPS");
				}
				if (chkSediste.isSelected()) {
					listaUsluga.add(AdditionalServiceType.CHILD_SEAT.name());
					ukupnaCena += ManagerFactory.getInstance().getCenovnikManager().getVazecaCena("CHILD_SEAT");
				}
				if (chkOsiguranje.isSelected()) {
					listaUsluga.add(AdditionalServiceType.EXTRA_INSURANCE.name());
					ukupnaCena += ManagerFactory.getInstance().getCenovnikManager().getVazecaCena("EXTRA_INSURANCE");
				}
				
				odabraneUsluge = String.join(",", listaUsluga);
				potvrdjeno = true;
				dispose();
			}
		});
	}

	public double getUkupnaCena() {
		return ukupnaCena;
	}

	public String getOdabraneUsluge() {
		return odabraneUsluge;
	}

	public boolean isPotvrdjeno() {
		return potvrdjeno;
	}
}

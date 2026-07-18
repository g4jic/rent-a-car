package gui.dialogs;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import manager.ManagerFactory;
import models.Customer;
import models.User;
import models.VehicleModel;

public class ReservationDialog extends JDialog {

	private JLabel lblKlijent, lblModel, lblCenaNajma, lblUkljuceneUsluge, lblCenaDodatnih, lblUkupno;
	private JButton btnDodatneUsluge, btnPotvrdi;
	private User klijent;
	private VehicleModel modelVozila;
	private LocalDate datumOd, datumDo;
	private double cenaNajma = 0.0;
	private double cenaDodatnih = 0.0;
	private double automatskaCenaProduzenog = 0.0;
	private String odabraneUsluge = "";
	private boolean popustObracunat = false;

	public ReservationDialog(JFrame owner, User klijent, VehicleModel modelVozila, LocalDate datumOd, LocalDate datumDo) {
		super(owner, "Kreiranje rezervacije", true);
		this.klijent = klijent;
		this.modelVozila = modelVozila;
		this.datumOd = datumOd;
		this.datumDo = datumDo;
		
		setSize(400, 300);
		setLocationRelativeTo(owner);
		
		izracunajCenuNajma();
		
		JPanel pnlForma = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.anchor = GridBagConstraints.WEST;
		
		int y = 0;
		pnlForma.add(new JLabel("Customer:"), gbc(gbc, 0, y));
		lblKlijent = new JLabel(klijent.getFirstName() + " " + klijent.getLastName()); pnlForma.add(lblKlijent, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Model vozila:"), gbc(gbc, 0, y));
		lblModel = new JLabel(modelVozila.getProizvodjac() + " " + modelVozila.getNaziv()); pnlForma.add(lblModel, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Cena najma:"), gbc(gbc, 0, y));
		String textCenaNajma = String.valueOf(cenaNajma);
		if (popustObracunat) textCenaNajma += " (Popust uracunat)";
		lblCenaNajma = new JLabel(textCenaNajma); pnlForma.add(lblCenaNajma, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Dodatne usluge:"), gbc(gbc, 0, y));
		btnDodatneUsluge = new JButton("Odaberi"); pnlForma.add(btnDodatneUsluge, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Ukljucene dodatne usluge:"), gbc(gbc, 0, y));
		lblUkljuceneUsluge = new JLabel(formatirajUslugeZaPrikaz(odabraneUsluge)); 
		pnlForma.add(lblUkljuceneUsluge, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("Cena dodatnih usluga:"), gbc(gbc, 0, y));
		lblCenaDodatnih = new JLabel(String.valueOf(cenaDodatnih)); pnlForma.add(lblCenaDodatnih, gbc(gbc, 1, y++));
		
		pnlForma.add(new JLabel("UKUPNO ZA PLACANJE:"), gbc(gbc, 0, y));
		lblUkupno = new JLabel(String.valueOf(cenaNajma + cenaDodatnih)); pnlForma.add(lblUkupno, gbc(gbc, 1, y++));
		
		add(pnlForma, BorderLayout.CENTER);
		
		JPanel pnlDugmici = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		btnPotvrdi = new JButton("Potvrdi rezervaciju");
		JButton btnOdustani = new JButton("Odustani");
		pnlDugmici.add(btnPotvrdi);
		pnlDugmici.add(btnOdustani);
		add(pnlDugmici, BorderLayout.SOUTH);
		
		btnOdustani.addActionListener(e -> dispose());
		
		btnDodatneUsluge.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				AdditionalServicesDialog dud = new AdditionalServicesDialog(ReservationDialog.this, odabraneUsluge);
				dud.setVisible(true);
				if (dud.isPotvrdjeno()) {
					cenaDodatnih = automatskaCenaProduzenog + dud.getUkupnaCena();
					String usrUsluge = dud.getOdabraneUsluge();
					if (automatskaCenaProduzenog > 0) {
						if (usrUsluge.isEmpty()) {
							odabraneUsluge = "PRODUZENO_KORISCENJE";
						} else {
							odabraneUsluge = "PRODUZENO_KORISCENJE," + usrUsluge;
						}
					} else {
						odabraneUsluge = usrUsluge;
					}
					lblCenaDodatnih.setText(String.valueOf(cenaDodatnih));
					lblUkljuceneUsluge.setText(formatirajUslugeZaPrikaz(odabraneUsluge));
					osveziUkupno();
				}
			}
		});
		
		btnPotvrdi.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				ManagerFactory.getInstance().getRezervacijaManager().kreirajRezervaciju(
					klijent.getId(), modelVozila.getId(), datumOd, datumDo, odabraneUsluge, cenaNajma, cenaDodatnih
				);
				JOptionPane.showMessageDialog(ReservationDialog.this, "Reservation je uspesno kreirana i ceka potvrdu.", "Uspesno", JOptionPane.INFORMATION_MESSAGE);
				dispose();
			}
		});
	}
	
	private GridBagConstraints gbc(GridBagConstraints c, int x, int y) {
		c.gridx = x;
		c.gridy = y;
		return c;
	}
	
	private void izracunajCenuNajma() {
		String tipKategorije = "NAJAM_" + modelVozila.getKategorija().name();
		double cenaPoDanu = ManagerFactory.getInstance().getCenovnikManager().getVazecaCena(tipKategorije);
		
		long dani = java.time.temporal.ChronoUnit.DAYS.between(datumOd, datumDo);
		if (dani == 0) dani = 1;
		
		double osnovnaCena = cenaPoDanu * dani;
		if (klijent instanceof Customer) {
			Customer kl = (Customer) klijent;
			models.Subscription aktivnaPretplata = ManagerFactory.getInstance().getPretplataManager().getAktivnaPretplata(kl.getId());
			if (aktivnaPretplata != null) {
				String tipPopusta = "POPUST_" + kl.getKategorija().name();
				double popustProcenat = ManagerFactory.getInstance().getCenovnikManager().getVazecaCena(tipPopusta);
				if (popustProcenat > 0) {
					osnovnaCena = osnovnaCena - (osnovnaCena * popustProcenat / 100);
					popustObracunat = true;
				}
			}
		}
		
		cenaNajma = osnovnaCena;
		
		int defaultDani = utils.AppSettings.getInstance().getTrajanjeNajma();
		if (dani > defaultDani) {
			long extraDani = dani - defaultDani;
			double cenaProd = ManagerFactory.getInstance().getCenovnikManager().getVazecaCena("PRODUZENO_KORISCENJE");
			automatskaCenaProduzenog = extraDani * cenaProd;
			cenaDodatnih = automatskaCenaProduzenog;
			odabraneUsluge = "PRODUZENO_KORISCENJE";
		}
	}
	
	private void osveziUkupno() {
		lblUkupno.setText(String.valueOf(cenaNajma + cenaDodatnih));
	}
	
	private String formatirajUslugeZaPrikaz(String usluge) {
		if (usluge == null || usluge.isEmpty()) return "Nema";
		String res = usluge.replace("PRODUZENO_KORISCENJE", "Produzeno koriscenje");
		res = res.replace("GPS", "GPS navigacija");
		res = res.replace("CHILD_SEAT", "Decije sediste");
		res = res.replace("EXTRA_INSURANCE", "Dodatno osiguranje");
		return res;
	}
}

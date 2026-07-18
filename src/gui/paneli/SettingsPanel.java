package gui.panels;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import manager.ManagerFactory;
import utils.AppSettings;

public class SettingsPanel extends JPanel {

	private JTextField txtTrajanjeNajma;
	private JTextField txtOsnovaPlate;
	private JButton btnSacuvaj;

	public SettingsPanel() {
		setLayout(new BorderLayout());
		
		JPanel pnlForma = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(10, 10, 10, 10);
		gbc.anchor = GridBagConstraints.WEST;

		gbc.gridx = 0; gbc.gridy = 0;
		pnlForma.add(new JLabel("Podrazumevano trajanje najma (dani):"), gbc);
		
		gbc.gridx = 1; gbc.gridy = 0;
		txtTrajanjeNajma = new JTextField(10);
		txtTrajanjeNajma.setText(String.valueOf(AppSettings.getInstance().getTrajanjeNajma()));
		pnlForma.add(txtTrajanjeNajma, gbc);

		gbc.gridx = 0; gbc.gridy = 1;
		pnlForma.add(new JLabel("Osnova plate (RSD):"), gbc);
		
		gbc.gridx = 1; gbc.gridy = 1;
		txtOsnovaPlate = new JTextField(10);
		txtOsnovaPlate.setText(String.valueOf(AppSettings.getInstance().getOsnovaPlate()));
		pnlForma.add(txtOsnovaPlate, gbc);
		
		gbc.gridx = 1; gbc.gridy = 2;
		btnSacuvaj = new JButton("Sacuvaj");
		pnlForma.add(btnSacuvaj, gbc);

		add(pnlForma, BorderLayout.NORTH);

		btnSacuvaj.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				try {
					int trajanje = Integer.parseInt(txtTrajanjeNajma.getText().trim());
					double osnova = Double.parseDouble(txtOsnovaPlate.getText().trim());
					
					AppSettings.getInstance().setTrajanjeNajma(trajanje);
					AppSettings.getInstance().setOsnovaPlate(osnova);
					AppSettings.getInstance().save();
					
					JOptionPane.showMessageDialog(SettingsPanel.this, "Podesavanja uspesno sacuvana.", "Informacija", JOptionPane.INFORMATION_MESSAGE);
				} catch (NumberFormatException ex) {
					JOptionPane.showMessageDialog(SettingsPanel.this, "Unesite validne brojeve.", "Greska", JOptionPane.ERROR_MESSAGE);
				}
			}
		});
	}
}

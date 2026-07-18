package gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import manager.ManagerFactory;
import models.User;

public class LoginWindow extends JFrame {

	private JTextField txtKorisnickoIme;
	private JPasswordField txtLozinka;
	private JButton btnPrijava;

	public LoginWindow() {
		setTitle("RentACar - Prijava");
		setSize(400, 200);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		setResizable(false);
		
		JPanel pnlCentar = new JPanel(new GridLayout(2, 2, 10, 10));
		pnlCentar.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
		
		pnlCentar.add(new JLabel("Korisnicko firstName:"));
		txtKorisnickoIme = new JTextField();
		pnlCentar.add(txtKorisnickoIme);
		
		pnlCentar.add(new JLabel("Lozinka:"));
		txtLozinka = new JPasswordField();
		pnlCentar.add(txtLozinka);
		
		JPanel pnlJug = new JPanel();
		btnPrijava = new JButton("Prijava");
		pnlJug.add(btnPrijava);
		
		add(pnlCentar, BorderLayout.CENTER);
		add(pnlJug, BorderLayout.SOUTH);
		
		btnPrijava.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String korIme = txtKorisnickoIme.getText().trim();
				String password = new String(txtLozinka.getPassword()).trim();
				
				if (korIme.isEmpty() || password.isEmpty()) {
					JOptionPane.showMessageDialog(LoginWindow.this, "Molimo unesite sve podatke.", "Greska", JOptionPane.WARNING_MESSAGE);
					return;
				}
				
				User k = ManagerFactory.getInstance().getKorisnikManager().login(korIme, password);
				if (k != null) {
					MainWindow gp = new MainWindow(k);
					gp.setVisible(true);
					LoginWindow.this.dispose();
				} else {
					JOptionPane.showMessageDialog(LoginWindow.this, "Pogresno korisnicko firstName ili password.", "Greska", JOptionPane.ERROR_MESSAGE);
				}
			}
		});
	}
}

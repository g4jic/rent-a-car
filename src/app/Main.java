package app;

import javax.swing.SwingUtilities;

import manager.ManagerFactory;
import gui.LoginWindow;

public class Main {

	public static void main(String[] args) {
		ManagerFactory.getInstance().loadAll();
		
		SwingUtilities.invokeLater(new Runnable() {
			@Override
			public void run() {
				LoginWindow lp = new LoginWindow();
				lp.setVisible(true);
			}
		});
	}

}

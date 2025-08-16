package main;

import gui.LoginFrame;
import database.DatabaseConnection;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.JOptionPane;

public class KTUApplication {

    public static void main(String[] args) {
        // Set Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeel());
        } catch (ClassNotFoundException | InstantiationException | 
                 IllegalAccessException | UnsupportedLookAndFeelException e) {
            e.printStackTrace();
        }

        // Test database connection
        SwingUtilities.invokeLater(() -> {
            if (DatabaseConnection.testConnection()) {
                System.out.println("KTU Activity Point & Certificate Manager started successfully!");
                new LoginFrame().setVisible(true);
            } else {
                JOptionPane.showMessageDialog(null, 
                    "Failed to connect to database. Please check your database configuration.",
                    "Database Connection Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
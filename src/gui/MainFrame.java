package gui;

import models.User;
import config.DatabaseConfig;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainFrame extends JFrame {
    private User currentUser;
    private JTabbedPane tabbedPane;
    private StudentManagementPanel studentPanel;
    private ActivityPointsPanel activityPanel;
    private CertificatePanel certificatePanel;
    private AdminPanel adminPanel;

    public MainFrame(User user) {
        this.currentUser = user;
        initializeComponents();
        setupLayout();
        setupMenuBar();
    }

    private void initializeComponents() {
        setTitle(DatabaseConfig.APP_TITLE + " - " + currentUser.getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        // Create tabbed pane
        tabbedPane = new JTabbedPane();

        // Create panels based on user role
        if (currentUser.isStudent()) {
            activityPanel = new ActivityPointsPanel(currentUser);
            certificatePanel = new CertificatePanel(currentUser);

            tabbedPane.addTab("My Activity Points", activityPanel);
            tabbedPane.addTab("My Certificates", certificatePanel);
        } else if (currentUser.isFaculty() || currentUser.isAdmin()) {
            studentPanel = new StudentManagementPanel(currentUser);
            activityPanel = new ActivityPointsPanel(currentUser);
            certificatePanel = new CertificatePanel(currentUser);

            tabbedPane.addTab("Student Management", studentPanel);
            tabbedPane.addTab("Activity Points", activityPanel);
            tabbedPane.addTab("Certificates", certificatePanel);

            if (currentUser.isAdmin()) {
                adminPanel = new AdminPanel(currentUser);
                tabbedPane.addTab("Administration", adminPanel);
            }
        }
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(0, 123, 255));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel titleLabel = new JLabel("KTU Activity Point & Certificate Manager");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);

        JLabel userLabel = new JLabel("Welcome, " + currentUser.getFullName() + 
                                      " (" + currentUser.getUserType().toUpperCase() + ")");
        userLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        userLabel.setForeground(Color.WHITE);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(userLabel, BorderLayout.EAST);

        // Status bar
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBackground(new Color(248, 249, 250));
        statusPanel.setBorder(BorderFactory.createEmptyBorder(5, 20, 5, 20));

        JLabel statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        statusLabel.setForeground(new Color(108, 117, 125));

        JLabel versionLabel = new JLabel("Version " + DatabaseConfig.APP_VERSION);
        versionLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        versionLabel.setForeground(new Color(108, 117, 125));

        statusPanel.add(statusLabel, BorderLayout.WEST);
        statusPanel.add(versionLabel, BorderLayout.EAST);

        // Add components to frame
        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        add(statusPanel, BorderLayout.SOUTH);
    }

    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // File menu
        JMenu fileMenu = new JMenu("File");

        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.addActionListener(e -> logout());

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));

        fileMenu.add(logoutItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        // Help menu
        JMenu helpMenu = new JMenu("Help");

        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> showAbout());

        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(Box.createHorizontalGlue());
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    private void logout() {
        int option = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION);

        if (option == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }

    private void showAbout() {
        JOptionPane.showMessageDialog(this,
                DatabaseConfig.APP_TITLE + "\n" +
                "Version " + DatabaseConfig.APP_VERSION + "\n\n" +
                "A comprehensive system for managing student activity points\n" +
                "and certificates as per KTU requirements.\n\n" +
                "Developed for Kerala Technological University",
                "About",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
package gui;

import dao.UserDAO;
import models.User;
import utils.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class AdminPanel extends JPanel {
    private User currentUser;
    private UserDAO userDAO;
    private JTable userTable;
    private DefaultTableModel tableModel;
    private JTextField usernameField, fullNameField, emailField, studentIdField;
    private JComboBox<String> userTypeComboBox;
    private JPasswordField passwordField;
    private JCheckBox activeCheckBox;
    private JButton addButton, updateButton, deleteButton, clearButton, refreshButton;

    public AdminPanel(User user) {
        this.currentUser = user;
        this.userDAO = new UserDAO();
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadUsers();
    }

    private void initializeComponents() {
        // Input fields
        usernameField = new JTextField(20);
        fullNameField = new JTextField(20);
        emailField = new JTextField(20);
        studentIdField = new JTextField(20);
        passwordField = new JPasswordField(20);
        activeCheckBox = new JCheckBox("Active", true);

        // Combo box
        userTypeComboBox = new JComboBox<>(new String[]{"student", "faculty", "admin"});

        // Buttons
        addButton = new JButton("Add User");
        updateButton = new JButton("Update User");
        deleteButton = new JButton("Delete User");
        clearButton = new JButton("Clear Fields");
        refreshButton = new JButton("Refresh");

        // Table
        String[] columnNames = {"User ID", "Username", "Full Name", "Email", 
                                "User Type", "Active", "Student ID"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        userTable = new JTable(tableModel);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Button colors
        addButton.setBackground(new Color(40, 167, 69));
        addButton.setForeground(Color.WHITE);
        updateButton.setBackground(new Color(0, 123, 255));
        updateButton.setForeground(Color.WHITE);
        deleteButton.setBackground(new Color(220, 53, 69));
        deleteButton.setForeground(Color.WHITE);
        clearButton.setBackground(new Color(108, 117, 125));
        clearButton.setForeground(Color.WHITE);
        refreshButton.setBackground(new Color(108, 117, 125));
        refreshButton.setForeground(Color.WHITE);
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // Input panel
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("User Management"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // First row
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(usernameField, gbc);

        gbc.gridx = 2; gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 3; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(passwordField, gbc);

        // Second row
        gbc.gridx = 0; gbc.gridy = 1; gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(fullNameField, gbc);

        gbc.gridx = 2; gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 3; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(emailField, gbc);

        // Third row
        gbc.gridx = 0; gbc.gridy = 2; gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("User Type:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(userTypeComboBox, gbc);

        gbc.gridx = 2; gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Student ID:"), gbc);
        gbc.gridx = 3; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(studentIdField, gbc);

        // Fourth row
        gbc.gridx = 1; gbc.gridy = 3; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(activeCheckBox, gbc);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(refreshButton);

        // Top panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(inputPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Table panel
        JScrollPane scrollPane = new JScrollPane(userTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("System Users"));

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void setupEventHandlers() {
        addButton.addActionListener(e -> addUser());
        updateButton.addActionListener(e -> updateUser());
        deleteButton.addActionListener(e -> deleteUser());
        clearButton.addActionListener(e -> clearFields());
        refreshButton.addActionListener(e -> loadUsers());

        // Table selection listener
        userTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedUser();
            }
        });

        // User type change listener
        userTypeComboBox.addActionListener(e -> {
            String userType = (String) userTypeComboBox.getSelectedItem();
            studentIdField.setEnabled("student".equals(userType));
        });
    }

    private void addUser() {
        if (!validateInput()) return;

        User user = createUserFromInput();

        if (userDAO.addUser(user)) {
            JOptionPane.showMessageDialog(this, "User added successfully!", 
                                          "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadUsers();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add user.", 
                                          "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateUser() {
        if (!validateInput()) return;

        int selectedRow = userTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a user to update.", 
                                          "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int userId = (Integer) tableModel.getValueAt(selectedRow, 0);
        User user = createUserFromInput();
        user.setUserId(userId);

        if (userDAO.updateUser(user)) {
            JOptionPane.showMessageDialog(this, "User updated successfully!", 
                                          "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadUsers();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update user.", 
                                          "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a user to delete.", 
                                          "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int userId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String username = (String) tableModel.getValueAt(selectedRow, 1);

        int option = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete user " + username + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (option == JOptionPane.YES_OPTION) {
            if (userDAO.deleteUser(userId)) {
                JOptionPane.showMessageDialog(this, "User deleted successfully!", 
                                              "Success", JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                loadUsers();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete user.", 
                                              "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        fullNameField.setText("");
        emailField.setText("");
        studentIdField.setText("");
        userTypeComboBox.setSelectedIndex(0);
        activeCheckBox.setSelected(true);
    }

    private void loadUsers() {
        List<User> users = userDAO.getAllUsers();
        updateTable(users);
    }

    private void loadSelectedUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow >= 0) {
            usernameField.setText((String) tableModel.getValueAt(selectedRow, 1));
            fullNameField.setText((String) tableModel.getValueAt(selectedRow, 2));
            emailField.setText((String) tableModel.getValueAt(selectedRow, 3));
            userTypeComboBox.setSelectedItem(tableModel.getValueAt(selectedRow, 4));
            activeCheckBox.setSelected("Yes".equals(tableModel.getValueAt(selectedRow, 5)));
            Object studentId = tableModel.getValueAt(selectedRow, 6);
            studentIdField.setText(studentId != null ? studentId.toString() : "");
            passwordField.setText(""); // Don't show password
        }
    }

    private void updateTable(List<User> users) {
        tableModel.setRowCount(0);

        for (User user : users) {
            Object[] row = {
                user.getUserId(),
                user.getUsername(),
                user.getFullName(),
                user.getEmail(),
                user.getUserType(),
                user.isActive() ? "Yes" : "No",
                user.getStudentId()
            };
            tableModel.addRow(row);
        }
    }

    private boolean validateInput() {
        if (!ValidationUtil.isNotEmpty(usernameField.getText())) {
            showValidationError("Username is required.");
            return false;
        }

        if (!ValidationUtil.isNotEmpty(new String(passwordField.getPassword()))) {
            showValidationError("Password is required.");
            return false;
        }

        if (!ValidationUtil.isNotEmpty(fullNameField.getText())) {
            showValidationError("Full name is required.");
            return false;
        }

        if (!ValidationUtil.isValidEmail(emailField.getText())) {
            showValidationError("Valid email is required.");
            return false;
        }

        String userType = (String) userTypeComboBox.getSelectedItem();
        if ("student".equals(userType) && !ValidationUtil.isNotEmpty(studentIdField.getText())) {
            showValidationError("Student ID is required for student users.");
            return false;
        }

        return true;
    }

    private void showValidationError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }

    private User createUserFromInput() {
        User user = new User();
        user.setUsername(ValidationUtil.sanitizeString(usernameField.getText()));
        user.setPasswordHash(new String(passwordField.getPassword())); // Should be hashed
        user.setUserType((String) userTypeComboBox.getSelectedItem());
        user.setFullName(ValidationUtil.sanitizeString(fullNameField.getText()));
        user.setEmail(ValidationUtil.sanitizeString(emailField.getText()));
        user.setActive(activeCheckBox.isSelected());

        String studentId = ValidationUtil.sanitizeString(studentIdField.getText());
        if (!studentId.isEmpty()) {
            user.setStudentId(studentId);
        }

        return user;
    }
}
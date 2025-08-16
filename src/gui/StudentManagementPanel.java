package gui;

import dao.StudentDAO;
import models.Student;
import models.User;
import utils.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class StudentManagementPanel extends JPanel {
    private User currentUser;
    private StudentDAO studentDAO;
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JTextField studentIdField, firstNameField, lastNameField, emailField, phoneField;
    private JTextField semesterField, branchField, admissionYearField;
    private JCheckBox lateralEntryBox;
    private JTextField searchField;
    private JButton addButton, updateButton, deleteButton, clearButton, searchButton;

    public StudentManagementPanel(User user) {
        this.currentUser = user;
        this.studentDAO = new StudentDAO();
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadStudents();
    }

    private void initializeComponents() {
        // Input fields
        studentIdField = new JTextField(15);
        firstNameField = new JTextField(15);
        lastNameField = new JTextField(15);
        emailField = new JTextField(15);
        phoneField = new JTextField(15);
        semesterField = new JTextField(15);
        branchField = new JTextField(15);
        admissionYearField = new JTextField(15);
        lateralEntryBox = new JCheckBox("Lateral Entry");
        searchField = new JTextField(20);

        // Buttons
        addButton = new JButton("Add Student");
        updateButton = new JButton("Update Student");
        deleteButton = new JButton("Delete Student");
        clearButton = new JButton("Clear Fields");
        searchButton = new JButton("Search");

        // Table
        String[] columnNames = {"Student ID", "Name", "Email", "Semester", "Branch", 
                                "Admission Year", "Lateral Entry", "Activity Points"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable = new JTable(tableModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Button colors
        addButton.setBackground(new Color(40, 167, 69));
        addButton.setForeground(Color.WHITE);
        updateButton.setBackground(new Color(0, 123, 255));
        updateButton.setForeground(Color.WHITE);
        deleteButton.setBackground(new Color(220, 53, 69));
        deleteButton.setForeground(Color.WHITE);
        clearButton.setBackground(new Color(108, 117, 125));
        clearButton.setForeground(Color.WHITE);
        searchButton.setBackground(new Color(23, 162, 184));
        searchButton.setForeground(Color.WHITE);
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // Input panel
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Student Information"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // First row
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Student ID:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(studentIdField, gbc);

        gbc.gridx = 2; gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("First Name:"), gbc);
        gbc.gridx = 3; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(firstNameField, gbc);

        // Second row
        gbc.gridx = 0; gbc.gridy = 1; gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Last Name:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(lastNameField, gbc);

        gbc.gridx = 2; gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 3; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(emailField, gbc);

        // Third row
        gbc.gridx = 0; gbc.gridy = 2; gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(phoneField, gbc);

        gbc.gridx = 2; gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Semester:"), gbc);
        gbc.gridx = 3; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(semesterField, gbc);

        // Fourth row
        gbc.gridx = 0; gbc.gridy = 3; gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Branch:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(branchField, gbc);

        gbc.gridx = 2; gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Admission Year:"), gbc);
        gbc.gridx = 3; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(admissionYearField, gbc);

        // Fifth row
        gbc.gridx = 1; gbc.gridy = 4; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(lateralEntryBox, gbc);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search Students"));
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        // Top panel combining input and buttons
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(inputPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Table panel
        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Students List"));

        // Main layout
        add(topPanel, BorderLayout.NORTH);
        add(searchPanel, BorderLayout.CENTER);
        add(scrollPane, BorderLayout.SOUTH);
    }

    private void setupEventHandlers() {
        addButton.addActionListener(e -> addStudent());
        updateButton.addActionListener(e -> updateStudent());
        deleteButton.addActionListener(e -> deleteStudent());
        clearButton.addActionListener(e -> clearFields());
        searchButton.addActionListener(e -> searchStudents());

        // Table selection listener
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedStudent();
            }
        });
    }

    private void addStudent() {
        if (!validateInput()) return;

        Student student = createStudentFromInput();

        if (studentDAO.addStudent(student)) {
            JOptionPane.showMessageDialog(this, "Student added successfully!", 
                                          "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadStudents();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add student.", 
                                          "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStudent() {
        if (!validateInput()) return;

        Student student = createStudentFromInput();

        if (studentDAO.updateStudent(student)) {
            JOptionPane.showMessageDialog(this, "Student updated successfully!", 
                                          "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadStudents();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update student.", 
                                          "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a student to delete.", 
                                          "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String studentId = (String) tableModel.getValueAt(selectedRow, 0);

        int option = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete student " + studentId + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (option == JOptionPane.YES_OPTION) {
            if (studentDAO.deleteStudent(studentId)) {
                JOptionPane.showMessageDialog(this, "Student deleted successfully!", 
                                              "Success", JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                loadStudents();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete student.", 
                                              "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearFields() {
        studentIdField.setText("");
        firstNameField.setText("");
        lastNameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        semesterField.setText("");
        branchField.setText("");
        admissionYearField.setText("");
        lateralEntryBox.setSelected(false);
    }

    private void searchStudents() {
        String searchTerm = searchField.getText().trim();

        if (searchTerm.isEmpty()) {
            loadStudents();
        } else {
            List<Student> students = studentDAO.searchStudents(searchTerm);
            updateTable(students);
        }
    }

    private void loadStudents() {
        List<Student> students = studentDAO.getAllStudents();
        updateTable(students);
    }

    private void loadSelectedStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow >= 0) {
            studentIdField.setText((String) tableModel.getValueAt(selectedRow, 0));
            String fullName = (String) tableModel.getValueAt(selectedRow, 1);
            String[] names = fullName.split(" ", 2);
            firstNameField.setText(names[0]);
            lastNameField.setText(names.length > 1 ? names[1] : "");
            emailField.setText((String) tableModel.getValueAt(selectedRow, 2));
            semesterField.setText(tableModel.getValueAt(selectedRow, 3).toString());
            branchField.setText((String) tableModel.getValueAt(selectedRow, 4));
            admissionYearField.setText(tableModel.getValueAt(selectedRow, 5).toString());
            lateralEntryBox.setSelected("Yes".equals(tableModel.getValueAt(selectedRow, 6)));
        }
    }

    private void updateTable(List<Student> students) {
        tableModel.setRowCount(0);

        for (Student student : students) {
            Object[] row = {
                student.getStudentId(),
                student.getFullName(),
                student.getEmail(),
                student.getSemester(),
                student.getBranch(),
                student.getAdmissionYear(),
                student.isLateralEntry() ? "Yes" : "No",
                student.getTotalActivityPoints()
            };
            tableModel.addRow(row);
        }
    }

    private boolean validateInput() {
        if (!ValidationUtil.isNotEmpty(studentIdField.getText())) {
            showValidationError("Student ID is required.");
            return false;
        }

        if (!ValidationUtil.isNotEmpty(firstNameField.getText())) {
            showValidationError("First name is required.");
            return false;
        }

        if (!ValidationUtil.isNotEmpty(lastNameField.getText())) {
            showValidationError("Last name is required.");
            return false;
        }

        if (!ValidationUtil.isValidEmail(emailField.getText())) {
            showValidationError("Valid email is required.");
            return false;
        }

        if (!ValidationUtil.isValidInteger(semesterField.getText()) ||
            !ValidationUtil.isValidSemester(Integer.parseInt(semesterField.getText()))) {
            showValidationError("Valid semester (1-8) is required.");
            return false;
        }

        if (!ValidationUtil.isNotEmpty(branchField.getText())) {
            showValidationError("Branch is required.");
            return false;
        }

        if (!ValidationUtil.isValidInteger(admissionYearField.getText())) {
            showValidationError("Valid admission year is required.");
            return false;
        }

        return true;
    }

    private void showValidationError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }

    private Student createStudentFromInput() {
        Student student = new Student();
        student.setStudentId(ValidationUtil.sanitizeString(studentIdField.getText()));
        student.setFirstName(ValidationUtil.sanitizeString(firstNameField.getText()));
        student.setLastName(ValidationUtil.sanitizeString(lastNameField.getText()));
        student.setEmail(ValidationUtil.sanitizeString(emailField.getText()));
        student.setPhone(ValidationUtil.sanitizeString(phoneField.getText()));
        student.setSemester(Integer.parseInt(semesterField.getText()));
        student.setBranch(ValidationUtil.sanitizeString(branchField.getText()));
        student.setAdmissionYear(Integer.parseInt(admissionYearField.getText()));
        student.setLateralEntry(lateralEntryBox.isSelected());
        return student;
    }
}
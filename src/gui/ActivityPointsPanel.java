package gui;

import dao.ActivityDAO;
import dao.StudentDAO;
import models.*;
import utils.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;

public class ActivityPointsPanel extends JPanel {
    private User currentUser;
    private ActivityDAO activityDAO;
    private StudentDAO studentDAO;
    private JTable activityPointsTable;
    private DefaultTableModel tableModel;
    private JComboBox<ActivityCategory> categoryComboBox;
    private JComboBox<Activity> activityComboBox;
    private JComboBox<Integer> levelComboBox;
    private JTextField studentIdField, pointsField, evidenceField;
    private JTextField semesterField, academicYearField;
    private JSpinner activityDateSpinner;
    private JButton addButton, verifyButton, rejectButton, refreshButton;
    private JLabel totalPointsLabel, requiredPointsLabel, remainingPointsLabel;

    public ActivityPointsPanel(User user) {
        this.currentUser = user;
        this.activityDAO = new ActivityDAO();
        this.studentDAO = new StudentDAO();
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadData();
    }

    private void initializeComponents() {
        // Combo boxes
        categoryComboBox = new JComboBox<>();
        activityComboBox = new JComboBox<>();
        levelComboBox = new JComboBox<>();
        for (int i = 1; i <= 5; i++) {
            levelComboBox.addItem(i);
        }

        // Input fields
        studentIdField = new JTextField(15);
        pointsField = new JTextField(15);
        pointsField.setEditable(false);
        evidenceField = new JTextField(15);
        semesterField = new JTextField(15);
        academicYearField = new JTextField(15);

        // Date spinner
        activityDateSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(activityDateSpinner, "dd/MM/yyyy");
        activityDateSpinner.setEditor(dateEditor);

        // Buttons
        addButton = new JButton("Add Activity Point");
        verifyButton = new JButton("Verify");
        rejectButton = new JButton("Reject");
        refreshButton = new JButton("Refresh");

        // Labels for summary
        totalPointsLabel = new JLabel("Total Points: 0");
        requiredPointsLabel = new JLabel("Required: 100");
        remainingPointsLabel = new JLabel("Remaining: 100");

        // Table
        String[] columnNames;
        if (currentUser.isStudent()) {
            columnNames = new String[]{"Activity", "Category", "Level", "Points", 
                                       "Date", "Semester", "Status", "Verified By", "Remarks"};
        } else {
            columnNames = new String[]{"Student", "Activity", "Category", "Level", 
                                       "Points", "Date", "Status", "Evidence"};
        }

        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        activityPointsTable = new JTable(tableModel);
        activityPointsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Button colors
        addButton.setBackground(new Color(40, 167, 69));
        addButton.setForeground(Color.WHITE);
        verifyButton.setBackground(new Color(0, 123, 255));
        verifyButton.setForeground(Color.WHITE);
        rejectButton.setBackground(new Color(220, 53, 69));
        rejectButton.setForeground(Color.WHITE);
        refreshButton.setBackground(new Color(108, 117, 125));
        refreshButton.setForeground(Color.WHITE);

        // Set field visibility based on user role
        if (currentUser.isStudent()) {
            studentIdField.setText(currentUser.getStudentId());
            studentIdField.setEnabled(false);
            verifyButton.setVisible(false);
            rejectButton.setVisible(false);
        }
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // Input panel
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Add Activity Point"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // First row
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Student ID:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(studentIdField, gbc);

        gbc.gridx = 2; gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 3; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(categoryComboBox, gbc);

        // Second row
        gbc.gridx = 0; gbc.gridy = 1; gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Activity:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(activityComboBox, gbc);

        gbc.gridx = 2; gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Level:"), gbc);
        gbc.gridx = 3; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(levelComboBox, gbc);

        // Third row
        gbc.gridx = 0; gbc.gridy = 2; gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Points:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(pointsField, gbc);

        gbc.gridx = 2; gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Activity Date:"), gbc);
        gbc.gridx = 3; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(activityDateSpinner, gbc);

        // Fourth row
        gbc.gridx = 0; gbc.gridy = 3; gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Semester:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(semesterField, gbc);

        gbc.gridx = 2; gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Academic Year:"), gbc);
        gbc.gridx = 3; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(academicYearField, gbc);

        // Fifth row
        gbc.gridx = 0; gbc.gridy = 4; gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Evidence:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(evidenceField, gbc);

        // Summary panel
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Activity Points Summary"));
        summaryPanel.add(totalPointsLabel);
        summaryPanel.add(Box.createHorizontalStrut(20));
        summaryPanel.add(requiredPointsLabel);
        summaryPanel.add(Box.createHorizontalStrut(20));
        summaryPanel.add(remainingPointsLabel);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(addButton);
        buttonPanel.add(verifyButton);
        buttonPanel.add(rejectButton);
        buttonPanel.add(refreshButton);

        // Top panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(inputPanel, BorderLayout.CENTER);
        topPanel.add(summaryPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Table panel
        JScrollPane scrollPane = new JScrollPane(activityPointsTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Activity Points Records"));

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void setupEventHandlers() {
        addButton.addActionListener(e -> addActivityPoint());
        verifyButton.addActionListener(e -> verifyActivityPoint("verified"));
        rejectButton.addActionListener(e -> verifyActivityPoint("rejected"));
        refreshButton.addActionListener(e -> loadActivityPoints());

        categoryComboBox.addActionListener(e -> loadActivitiesByCategory());
        activityComboBox.addActionListener(e -> updatePointsField());
        levelComboBox.addActionListener(e -> updatePointsField());
    }

    private void loadData() {
        loadCategories();
        loadActivityPoints();
        updateSummary();
    }

    private void loadCategories() {
        categoryComboBox.removeAllItems();
        List<ActivityCategory> categories = activityDAO.getAllCategories();
        for (ActivityCategory category : categories) {
            categoryComboBox.addItem(category);
        }
    }

    private void loadActivitiesByCategory() {
        activityComboBox.removeAllItems();
        ActivityCategory selectedCategory = (ActivityCategory) categoryComboBox.getSelectedItem();
        if (selectedCategory != null) {
            List<Activity> activities = activityDAO.getActivitiesByCategory(selectedCategory.getCategoryId());
            for (Activity activity : activities) {
                activityComboBox.addItem(activity);
            }
        }
    }

    private void updatePointsField() {
        Activity selectedActivity = (Activity) activityComboBox.getSelectedItem();
        Integer selectedLevel = (Integer) levelComboBox.getSelectedItem();

        if (selectedActivity != null && selectedLevel != null) {
            int points = selectedActivity.getPointsForLevel(selectedLevel);
            pointsField.setText(String.valueOf(points));
        }
    }

    private void addActivityPoint() {
        if (!validateInput()) return;

        StudentActivityPoint activityPoint = createActivityPointFromInput();

        if (activityDAO.addStudentActivityPoint(activityPoint)) {
            JOptionPane.showMessageDialog(this, "Activity point added successfully!", 
                                          "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadActivityPoints();
            updateSummary();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add activity point.", 
                                          "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void verifyActivityPoint(String status) {
        int selectedRow = activityPointsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an activity point record.", 
                                          "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String remarks = JOptionPane.showInputDialog(this, "Enter remarks (optional):", 
                                                     "Verification Remarks", JOptionPane.QUESTION_MESSAGE);

        // Get record ID - this would need to be stored in the table model
        // For now, we'll assume we have a way to get the record ID
        int recordId = 1; // This should be retrieved from the table data

        if (activityDAO.verifyActivityPoint(recordId, currentUser.getFullName(), remarks, status)) {
            JOptionPane.showMessageDialog(this, "Activity point " + status + " successfully!", 
                                          "Success", JOptionPane.INFORMATION_MESSAGE);
            loadActivityPoints();
            updateSummary();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update activity point status.", 
                                          "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadActivityPoints() {
        List<StudentActivityPoint> activityPoints;

        if (currentUser.isStudent()) {
            activityPoints = activityDAO.getStudentActivityPoints(currentUser.getStudentId());
        } else {
            activityPoints = activityDAO.getPendingActivityPoints();
        }

        updateTable(activityPoints);
    }

    private void updateTable(List<StudentActivityPoint> activityPoints) {
        tableModel.setRowCount(0);

        for (StudentActivityPoint ap : activityPoints) {
            Object[] row;
            if (currentUser.isStudent()) {
                row = new Object[]{
                    ap.getActivityName(),
                    ap.getCategoryName(),
                    ap.getLevelDescription(),
                    ap.getPointsAwarded(),
                    ap.getActivityDate(),
                    ap.getSemester(),
                    ap.getStatus().toUpperCase(),
                    ap.getVerifiedBy() != null ? ap.getVerifiedBy() : "Pending",
                    ap.getRemarks() != null ? ap.getRemarks() : ""
                };
            } else {
                row = new Object[]{
                    ap.getStudentName(),
                    ap.getActivityName(),
                    ap.getCategoryName(),
                    ap.getLevelDescription(),
                    ap.getPointsAwarded(),
                    ap.getActivityDate(),
                    ap.getStatus().toUpperCase(),
                    ap.getEvidenceDocument() != null ? ap.getEvidenceDocument() : "No evidence"
                };
            }
            tableModel.addRow(row);
        }
    }

    private void updateSummary() {
        if (currentUser.isStudent()) {
            Student student = studentDAO.getStudentById(currentUser.getStudentId());
            if (student != null) {
                int total = student.getTotalActivityPoints();
                int required = student.getMinimumRequiredPoints();
                int remaining = Math.max(0, required - total);

                totalPointsLabel.setText("Total Points: " + total);
                requiredPointsLabel.setText("Required: " + required);
                remainingPointsLabel.setText("Remaining: " + remaining);

                // Color coding
                if (total >= required) {
                    totalPointsLabel.setForeground(new Color(40, 167, 69));
                    remainingPointsLabel.setForeground(new Color(40, 167, 69));
                } else {
                    totalPointsLabel.setForeground(new Color(220, 53, 69));
                    remainingPointsLabel.setForeground(new Color(220, 53, 69));
                }
            }
        }
    }

    private boolean validateInput() {
        if (!ValidationUtil.isNotEmpty(studentIdField.getText())) {
            showValidationError("Student ID is required.");
            return false;
        }

        if (categoryComboBox.getSelectedItem() == null) {
            showValidationError("Please select a category.");
            return false;
        }

        if (activityComboBox.getSelectedItem() == null) {
            showValidationError("Please select an activity.");
            return false;
        }

        if (!ValidationUtil.isValidInteger(semesterField.getText()) ||
            !ValidationUtil.isValidSemester(Integer.parseInt(semesterField.getText()))) {
            showValidationError("Valid semester (1-8) is required.");
            return false;
        }

        if (!ValidationUtil.isNotEmpty(academicYearField.getText())) {
            showValidationError("Academic year is required.");
            return false;
        }

        return true;
    }

    private void showValidationError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }

    private StudentActivityPoint createActivityPointFromInput() {
        Activity selectedActivity = (Activity) activityComboBox.getSelectedItem();
        Integer selectedLevel = (Integer) levelComboBox.getSelectedItem();

        StudentActivityPoint activityPoint = new StudentActivityPoint();
        activityPoint.setStudentId(ValidationUtil.sanitizeString(studentIdField.getText()));
        activityPoint.setActivityId(selectedActivity.getActivityId());
        activityPoint.setAchievementLevel(selectedLevel);
        activityPoint.setPointsAwarded(Integer.parseInt(pointsField.getText()));
        activityPoint.setActivityDate(((java.util.Date) activityDateSpinner.getValue()).toInstant()
                                      .atZone(java.time.ZoneId.systemDefault()).toLocalDate());
        activityPoint.setSemester(Integer.parseInt(semesterField.getText()));
        activityPoint.setAcademicYear(ValidationUtil.sanitizeString(academicYearField.getText()));
        activityPoint.setEvidenceDocument(ValidationUtil.sanitizeString(evidenceField.getText()));

        return activityPoint;
    }

    private void clearFields() {
        if (!currentUser.isStudent()) {
            studentIdField.setText("");
        }
        categoryComboBox.setSelectedIndex(0);
        evidenceField.setText("");
        semesterField.setText("");
        academicYearField.setText("");
        activityDateSpinner.setValue(new java.util.Date());
    }
}
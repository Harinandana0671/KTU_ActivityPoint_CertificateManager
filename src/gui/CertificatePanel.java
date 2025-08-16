package gui;

import dao.CertificateDAO;
import models.*;
import utils.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;

public class CertificatePanel extends JPanel {
    private User currentUser;
    private CertificateDAO certificateDAO;
    private JTable certificateTable;
    private DefaultTableModel tableModel;
    private JComboBox<CertificateType> certificateTypeComboBox;
    private JTextField studentIdField, purposeField;
    private JButton requestButton, processButton, rejectButton, refreshButton;
    private JTextArea remarksArea;

    public CertificatePanel(User user) {
        this.currentUser = user;
        this.certificateDAO = new CertificateDAO();
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadData();
    }

    private void initializeComponents() {
        // Combo box
        certificateTypeComboBox = new JComboBox<>();

        // Input fields
        studentIdField = new JTextField(20);
        purposeField = new JTextField(20);
        remarksArea = new JTextArea(3, 20);
        remarksArea.setLineWrap(true);
        remarksArea.setWrapStyleWord(true);

        // Buttons
        requestButton = new JButton("Request Certificate");
        processButton = new JButton("Process Request");
        rejectButton = new JButton("Reject Request");
        refreshButton = new JButton("Refresh");

        // Table
        String[] columnNames;
        if (currentUser.isStudent()) {
            columnNames = new String[]{"Request ID", "Certificate Type", "Request Date", 
                                       "Purpose", "Status", "Certificate Number", "Remarks"};
        } else {
            columnNames = new String[]{"Request ID", "Student", "Certificate Type", 
                                       "Request Date", "Purpose", "Status", "Processed By"};
        }

        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        certificateTable = new JTable(tableModel);
        certificateTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Button colors
        requestButton.setBackground(new Color(40, 167, 69));
        requestButton.setForeground(Color.WHITE);
        processButton.setBackground(new Color(0, 123, 255));
        processButton.setForeground(Color.WHITE);
        rejectButton.setBackground(new Color(220, 53, 69));
        rejectButton.setForeground(Color.WHITE);
        refreshButton.setBackground(new Color(108, 117, 125));
        refreshButton.setForeground(Color.WHITE);

        // Set field visibility based on user role
        if (currentUser.isStudent()) {
            studentIdField.setText(currentUser.getStudentId());
            studentIdField.setEnabled(false);
            processButton.setVisible(false);
            rejectButton.setVisible(false);
        }
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // Input panel
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Certificate Request"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // First row
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Student ID:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(studentIdField, gbc);

        // Second row
        gbc.gridx = 0; gbc.gridy = 1; gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Certificate Type:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(certificateTypeComboBox, gbc);

        // Third row
        gbc.gridx = 0; gbc.gridy = 2; gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Purpose:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(purposeField, gbc);

        // Fourth row (for admin/faculty)
        if (!currentUser.isStudent()) {
            gbc.gridx = 0; gbc.gridy = 3; gbc.anchor = GridBagConstraints.NORTHEAST;
            inputPanel.add(new JLabel("Remarks:"), gbc);
            gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
            JScrollPane remarksScrollPane = new JScrollPane(remarksArea);
            inputPanel.add(remarksScrollPane, gbc);
        }

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(requestButton);
        buttonPanel.add(processButton);
        buttonPanel.add(rejectButton);
        buttonPanel.add(refreshButton);

        // Top panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(inputPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Table panel
        JScrollPane scrollPane = new JScrollPane(certificateTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Certificate Requests"));

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void setupEventHandlers() {
        requestButton.addActionListener(e -> requestCertificate());
        processButton.addActionListener(e -> processCertificateRequest("completed"));
        rejectButton.addActionListener(e -> processCertificateRequest("rejected"));
        refreshButton.addActionListener(e -> loadCertificateRequests());
    }

    private void loadData() {
        loadCertificateTypes();
        loadCertificateRequests();
    }

    private void loadCertificateTypes() {
        certificateTypeComboBox.removeAllItems();
        List<CertificateType> types = certificateDAO.getAllCertificateTypes();
        for (CertificateType type : types) {
            certificateTypeComboBox.addItem(type);
        }
    }

    private void requestCertificate() {
        if (!validateInput()) return;

        CertificateRequest request = createCertificateRequestFromInput();

        if (certificateDAO.addCertificateRequest(request)) {
            JOptionPane.showMessageDialog(this, "Certificate request submitted successfully!", 
                                          "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadCertificateRequests();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to submit certificate request.", 
                                          "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void processCertificateRequest(String status) {
        int selectedRow = certificateTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a certificate request.", 
                                          "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int requestId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String certificateNumber = null;
        String filePath = null;
        String remarks = remarksArea.getText().trim();

        if ("completed".equals(status)) {
            CertificateType certType = (CertificateType) certificateTypeComboBox.getSelectedItem();
            if (certType != null) {
                certificateNumber = certificateDAO.generateCertificateNumber(certType.getCertTypeName());
                filePath = "certificates/" + certificateNumber + ".pdf";
            }
        }

        if (certificateDAO.updateCertificateRequestStatus(requestId, status, 
                                                          currentUser.getFullName(),
                                                          certificateNumber, filePath, remarks)) {
            JOptionPane.showMessageDialog(this, "Certificate request " + status + " successfully!", 
                                          "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadCertificateRequests();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update certificate request.", 
                                          "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadCertificateRequests() {
        List<CertificateRequest> requests;

        if (currentUser.isStudent()) {
            requests = certificateDAO.getCertificateRequestsByStudent(currentUser.getStudentId());
        } else {
            requests = certificateDAO.getPendingCertificateRequests();
        }

        updateTable(requests);
    }

    private void updateTable(List<CertificateRequest> requests) {
        tableModel.setRowCount(0);

        for (CertificateRequest request : requests) {
            Object[] row;
            if (currentUser.isStudent()) {
                row = new Object[]{
                    request.getRequestId(),
                    request.getCertTypeName(),
                    request.getRequestDate(),
                    request.getPurpose(),
                    request.getStatus().toUpperCase(),
                    request.getCertificateNumber() != null ? request.getCertificateNumber() : "Pending",
                    request.getRemarks() != null ? request.getRemarks() : ""
                };
            } else {
                row = new Object[]{
                    request.getRequestId(),
                    request.getStudentName(),
                    request.getCertTypeName(),
                    request.getRequestDate(),
                    request.getPurpose(),
                    request.getStatus().toUpperCase(),
                    request.getProcessedBy() != null ? request.getProcessedBy() : "Pending"
                };
            }
            tableModel.addRow(row);
        }
    }

    private boolean validateInput() {
        if (!ValidationUtil.isNotEmpty(studentIdField.getText())) {
            showValidationError("Student ID is required.");
            return false;
        }

        if (certificateTypeComboBox.getSelectedItem() == null) {
            showValidationError("Please select a certificate type.");
            return false;
        }

        if (!ValidationUtil.isNotEmpty(purposeField.getText())) {
            showValidationError("Purpose is required.");
            return false;
        }

        return true;
    }

    private void showValidationError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }

    private CertificateRequest createCertificateRequestFromInput() {
        CertificateType selectedType = (CertificateType) certificateTypeComboBox.getSelectedItem();

        CertificateRequest request = new CertificateRequest();
        request.setStudentId(ValidationUtil.sanitizeString(studentIdField.getText()));
        request.setCertTypeId(selectedType.getCertTypeId());
        request.setRequestDate(LocalDate.now());
        request.setPurpose(ValidationUtil.sanitizeString(purposeField.getText()));

        return request;
    }

    private void clearFields() {
        if (!currentUser.isStudent()) {
            studentIdField.setText("");
        }
        purposeField.setText("");
        remarksArea.setText("");
        certificateTypeComboBox.setSelectedIndex(0);
    }
}
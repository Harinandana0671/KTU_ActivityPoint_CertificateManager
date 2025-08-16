package dao;

import database.DatabaseConnection;
import models.CertificateRequest;
import models.CertificateType;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class CertificateDAO {

    public List<CertificateType> getAllCertificateTypes() {
        List<CertificateType> types = new ArrayList<>();
        String sql = "SELECT * FROM certificate_types WHERE is_active = TRUE ORDER BY cert_type_name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                CertificateType type = new CertificateType();
                type.setCertTypeId(rs.getInt("cert_type_id"));
                type.setCertTypeName(rs.getString("cert_type_name"));
                type.setDescription(rs.getString("description"));
                type.setTemplatePath(rs.getString("template_path"));
                type.setActive(rs.getBoolean("is_active"));
                type.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                types.add(type);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return types;
    }

    public boolean addCertificateRequest(CertificateRequest request) {
        String sql = "INSERT INTO certificate_requests (student_id, cert_type_id, request_date, " +
                     "purpose, status) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, request.getStudentId());
            pstmt.setInt(2, request.getCertTypeId());
            pstmt.setDate(3, Date.valueOf(request.getRequestDate()));
            pstmt.setString(4, request.getPurpose());
            pstmt.setString(5, request.getStatus());

            int result = pstmt.executeUpdate();
            return result > 0;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error adding certificate request: " + e.getMessage(), 
                                          "Database Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            return false;
        }
    }

    public List<CertificateRequest> getCertificateRequestsByStudent(String studentId) {
        List<CertificateRequest> requests = new ArrayList<>();
        String sql = "SELECT cr.*, s.first_name, s.last_name, ct.cert_type_name " +
                     "FROM certificate_requests cr " +
                     "JOIN students s ON cr.student_id = s.student_id " +
                     "JOIN certificate_types ct ON cr.cert_type_id = ct.cert_type_id " +
                     "WHERE cr.student_id = ? ORDER BY cr.request_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, studentId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                requests.add(extractCertificateRequestFromResultSet(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return requests;
    }

    public List<CertificateRequest> getAllCertificateRequests() {
        List<CertificateRequest> requests = new ArrayList<>();
        String sql = "SELECT cr.*, s.first_name, s.last_name, ct.cert_type_name " +
                     "FROM certificate_requests cr " +
                     "JOIN students s ON cr.student_id = s.student_id " +
                     "JOIN certificate_types ct ON cr.cert_type_id = ct.cert_type_id " +
                     "ORDER BY cr.request_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                requests.add(extractCertificateRequestFromResultSet(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return requests;
    }

    public List<CertificateRequest> getPendingCertificateRequests() {
        List<CertificateRequest> requests = new ArrayList<>();
        String sql = "SELECT cr.*, s.first_name, s.last_name, ct.cert_type_name " +
                     "FROM certificate_requests cr " +
                     "JOIN students s ON cr.student_id = s.student_id " +
                     "JOIN certificate_types ct ON cr.cert_type_id = ct.cert_type_id " +
                     "WHERE cr.status = 'pending' ORDER BY cr.request_date ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                requests.add(extractCertificateRequestFromResultSet(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return requests;
    }

    public boolean updateCertificateRequestStatus(int requestId, String status, String processedBy, 
                                                  String certificateNumber, String filePath, String remarks) {
        String sql = "UPDATE certificate_requests SET status = ?, processed_by = ?, " +
                     "processed_date = CURRENT_TIMESTAMP, certificate_number = ?, file_path = ?, " +
                     "remarks = ?, updated_at = CURRENT_TIMESTAMP WHERE request_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            pstmt.setString(2, processedBy);
            pstmt.setString(3, certificateNumber);
            pstmt.setString(4, filePath);
            pstmt.setString(5, remarks);
            pstmt.setInt(6, requestId);

            int result = pstmt.executeUpdate();
            return result > 0;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error updating certificate request: " + e.getMessage(), 
                                          "Database Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            return false;
        }
    }

    public CertificateRequest getCertificateRequestById(int requestId) {
        String sql = "SELECT cr.*, s.first_name, s.last_name, ct.cert_type_name " +
                     "FROM certificate_requests cr " +
                     "JOIN students s ON cr.student_id = s.student_id " +
                     "JOIN certificate_types ct ON cr.cert_type_id = ct.cert_type_id " +
                     "WHERE cr.request_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, requestId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractCertificateRequestFromResultSet(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public String generateCertificateNumber(String certType) {
        // Generate a unique certificate number based on current timestamp and type
        long timestamp = System.currentTimeMillis();
        String prefix = certType.substring(0, Math.min(3, certType.length())).toUpperCase();
        return prefix + "-" + timestamp % 1000000;
    }

    private CertificateRequest extractCertificateRequestFromResultSet(ResultSet rs) throws SQLException {
        CertificateRequest request = new CertificateRequest();
        request.setRequestId(rs.getInt("request_id"));
        request.setStudentId(rs.getString("student_id"));
        request.setCertTypeId(rs.getInt("cert_type_id"));
        request.setRequestDate(rs.getDate("request_date").toLocalDate());
        request.setPurpose(rs.getString("purpose"));
        request.setStatus(rs.getString("status"));
        request.setProcessedBy(rs.getString("processed_by"));
        if (rs.getTimestamp("processed_date") != null) {
            request.setProcessedDate(rs.getTimestamp("processed_date").toLocalDateTime());
        }
        request.setCertificateNumber(rs.getString("certificate_number"));
        request.setFilePath(rs.getString("file_path"));
        request.setRemarks(rs.getString("remarks"));
        request.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        request.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());

        // Display fields
        request.setStudentName(rs.getString("first_name") + " " + rs.getString("last_name"));
        request.setCertTypeName(rs.getString("cert_type_name"));

        return request;
    }
}
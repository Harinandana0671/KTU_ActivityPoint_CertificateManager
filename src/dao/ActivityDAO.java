package dao;

import database.DatabaseConnection;
import models.Activity;
import models.ActivityCategory;
import models.StudentActivityPoint;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class ActivityDAO {

    public List<ActivityCategory> getAllCategories() {
        List<ActivityCategory> categories = new ArrayList<>();
        String sql = "SELECT * FROM activity_categories ORDER BY category_name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                ActivityCategory category = new ActivityCategory();
                category.setCategoryId(rs.getInt("category_id"));
                category.setCategoryName(rs.getString("category_name"));
                category.setDescription(rs.getString("description"));
                category.setMaxPoints(rs.getInt("max_points"));
                category.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                categories.add(category);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return categories;
    }

    public List<Activity> getActivitiesByCategory(int categoryId) {
        List<Activity> activities = new ArrayList<>();
        String sql = "SELECT a.*, c.category_name FROM activities a " +
                     "JOIN activity_categories c ON a.category_id = c.category_id " +
                     "WHERE a.category_id = ? ORDER BY a.activity_name";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, categoryId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                activities.add(extractActivityFromResultSet(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return activities;
    }

    public List<Activity> getAllActivities() {
        List<Activity> activities = new ArrayList<>();
        String sql = "SELECT a.*, c.category_name FROM activities a " +
                     "JOIN activity_categories c ON a.category_id = c.category_id " +
                     "ORDER BY c.category_name, a.activity_name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                activities.add(extractActivityFromResultSet(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return activities;
    }

    public Activity getActivityById(int activityId) {
        String sql = "SELECT a.*, c.category_name FROM activities a " +
                     "JOIN activity_categories c ON a.category_id = c.category_id " +
                     "WHERE a.activity_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, activityId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractActivityFromResultSet(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean addStudentActivityPoint(StudentActivityPoint activityPoint) {
        String sql = "INSERT INTO student_activity_points (student_id, activity_id, achievement_level, " +
                     "points_awarded, activity_date, semester, academic_year, evidence_document, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, activityPoint.getStudentId());
            pstmt.setInt(2, activityPoint.getActivityId());
            pstmt.setInt(3, activityPoint.getAchievementLevel());
            pstmt.setInt(4, activityPoint.getPointsAwarded());
            pstmt.setDate(5, Date.valueOf(activityPoint.getActivityDate()));
            pstmt.setInt(6, activityPoint.getSemester());
            pstmt.setString(7, activityPoint.getAcademicYear());
            pstmt.setString(8, activityPoint.getEvidenceDocument());
            pstmt.setString(9, activityPoint.getStatus());

            int result = pstmt.executeUpdate();
            return result > 0;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error adding activity point: " + e.getMessage(), 
                                          "Database Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            return false;
        }
    }

    public List<StudentActivityPoint> getStudentActivityPoints(String studentId) {
        List<StudentActivityPoint> activityPoints = new ArrayList<>();
        String sql = "SELECT sap.*, s.first_name, s.last_name, a.activity_name, c.category_name " +
                     "FROM student_activity_points sap " +
                     "JOIN students s ON sap.student_id = s.student_id " +
                     "JOIN activities a ON sap.activity_id = a.activity_id " +
                     "JOIN activity_categories c ON a.category_id = c.category_id " +
                     "WHERE sap.student_id = ? ORDER BY sap.activity_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, studentId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                activityPoints.add(extractStudentActivityPointFromResultSet(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return activityPoints;
    }

    public boolean verifyActivityPoint(int recordId, String verifiedBy, String remarks, String status) {
        String sql = "UPDATE student_activity_points SET status = ?, verified_by = ?, " +
                     "verified_date = CURRENT_TIMESTAMP, remarks = ?, updated_at = CURRENT_TIMESTAMP " +
                     "WHERE record_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            pstmt.setString(2, verifiedBy);
            pstmt.setString(3, remarks);
            pstmt.setInt(4, recordId);

            int result = pstmt.executeUpdate();
            return result > 0;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error updating activity point status: " + e.getMessage(), 
                                          "Database Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            return false;
        }
    }

    public List<StudentActivityPoint> getPendingActivityPoints() {
        List<StudentActivityPoint> activityPoints = new ArrayList<>();
        String sql = "SELECT sap.*, s.first_name, s.last_name, a.activity_name, c.category_name " +
                     "FROM student_activity_points sap " +
                     "JOIN students s ON sap.student_id = s.student_id " +
                     "JOIN activities a ON sap.activity_id = a.activity_id " +
                     "JOIN activity_categories c ON a.category_id = c.category_id " +
                     "WHERE sap.status = 'pending' ORDER BY sap.created_at ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                activityPoints.add(extractStudentActivityPointFromResultSet(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return activityPoints;
    }

    private Activity extractActivityFromResultSet(ResultSet rs) throws SQLException {
        Activity activity = new Activity();
        activity.setActivityId(rs.getInt("activity_id"));
        activity.setCategoryId(rs.getInt("category_id"));
        activity.setActivityName(rs.getString("activity_name"));
        activity.setLevel1Points(rs.getInt("level_1_points"));
        activity.setLevel2Points(rs.getInt("level_2_points"));
        activity.setLevel3Points(rs.getInt("level_3_points"));
        activity.setLevel4Points(rs.getInt("level_4_points"));
        activity.setLevel5Points(rs.getInt("level_5_points"));
        activity.setMinDurationDays(rs.getInt("min_duration_days"));
        activity.setEvidenceRequired(rs.getString("evidence_required"));
        activity.setCategoryName(rs.getString("category_name"));
        return activity;
    }

    private StudentActivityPoint extractStudentActivityPointFromResultSet(ResultSet rs) throws SQLException {
        StudentActivityPoint activityPoint = new StudentActivityPoint();
        activityPoint.setRecordId(rs.getInt("record_id"));
        activityPoint.setStudentId(rs.getString("student_id"));
        activityPoint.setActivityId(rs.getInt("activity_id"));
        activityPoint.setAchievementLevel(rs.getInt("achievement_level"));
        activityPoint.setPointsAwarded(rs.getInt("points_awarded"));
        activityPoint.setActivityDate(rs.getDate("activity_date").toLocalDate());
        activityPoint.setSemester(rs.getInt("semester"));
        activityPoint.setAcademicYear(rs.getString("academic_year"));
        activityPoint.setEvidenceDocument(rs.getString("evidence_document"));
        activityPoint.setStatus(rs.getString("status"));
        activityPoint.setVerifiedBy(rs.getString("verified_by"));
        if (rs.getTimestamp("verified_date") != null) {
            activityPoint.setVerifiedDate(rs.getTimestamp("verified_date").toLocalDateTime());
        }
        activityPoint.setRemarks(rs.getString("remarks"));
        activityPoint.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        activityPoint.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());

        // Display fields
        activityPoint.setStudentName(rs.getString("first_name") + " " + rs.getString("last_name"));
        activityPoint.setActivityName(rs.getString("activity_name"));
        activityPoint.setCategoryName(rs.getString("category_name"));

        return activityPoint;
    }
}
package com.jobportal.dao;

import com.jobportal.model.Application;
import com.jobportal.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ApplicationDAO {

    public boolean applyForJob(int jobId, int seekerId, String coverLetter) {
        if (hasAlreadyApplied(jobId, seekerId)) {
            return false;
        }
        String sql = "INSERT INTO applications (job_id, seeker_id, cover_letter, status) VALUES (?, ?, ?, 'APPLIED')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jobId);
            ps.setInt(2, seekerId);
            ps.setString(3, coverLetter);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean hasAlreadyApplied(int jobId, int seekerId) {
        String sql = "SELECT COUNT(*) FROM applications WHERE job_id = ? AND seeker_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jobId);
            ps.setInt(2, seekerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Application> getApplicationsBySeekerId(int seekerId) {
        List<Application> list = new ArrayList<>();
        String sql = "SELECT a.*, j.title as job_title, e.company_name " +
                     "FROM applications a " +
                     "JOIN jobs j ON a.job_id = j.id " +
                     "JOIN employers e ON j.employer_id = e.id " +
                     "WHERE a.seeker_id = ? ORDER BY a.applied_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, seekerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Application app = extractApplicationBase(rs);
                    app.setJobTitle(rs.getString("job_title"));
                    app.setCompanyName(rs.getString("company_name"));
                    list.add(app);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Application> getApplicationsByEmployerId(int employerId) {
        List<Application> list = new ArrayList<>();
        String sql = "SELECT a.*, j.title as job_title, s.full_name, s.phone, s.skills, s.resume_filename, u.email " +
                     "FROM applications a " +
                     "JOIN jobs j ON a.job_id = j.id " +
                     "JOIN job_seekers s ON a.seeker_id = s.id " +
                     "JOIN users u ON s.user_id = u.id " +
                     "WHERE j.employer_id = ? ORDER BY a.applied_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, employerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Application app = extractApplicationBase(rs);
                    app.setJobTitle(rs.getString("job_title"));
                    app.setSeekerName(rs.getString("full_name"));
                    app.setSeekerPhone(rs.getString("phone"));
                    app.setSeekerSkills(rs.getString("skills"));
                    app.setSeekerResume(rs.getString("resume_filename"));
                    app.setSeekerEmail(rs.getString("email"));
                    list.add(app);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Application> getAllApplicationsForAdmin() {
        List<Application> list = new ArrayList<>();
        String sql = "SELECT a.*, j.title as job_title, e.company_name, s.full_name, u.email " +
                     "FROM applications a " +
                     "JOIN jobs j ON a.job_id = j.id " +
                     "JOIN employers e ON j.employer_id = e.id " +
                     "JOIN job_seekers s ON a.seeker_id = s.id " +
                     "JOIN users u ON s.user_id = u.id " +
                     "ORDER BY a.applied_at DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Application app = extractApplicationBase(rs);
                app.setJobTitle(rs.getString("job_title"));
                app.setCompanyName(rs.getString("company_name"));
                app.setSeekerName(rs.getString("full_name"));
                app.setSeekerEmail(rs.getString("email"));
                list.add(app);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateApplicationStatus(int applicationId, String newStatus) {
        String sql = "UPDATE applications SET status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, applicationId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Application extractApplicationBase(ResultSet rs) throws SQLException {
        Application app = new Application();
        app.setId(rs.getInt("id"));
        app.setJobId(rs.getInt("job_id"));
        app.setSeekerId(rs.getInt("seeker_id"));
        app.setCoverLetter(rs.getString("cover_letter"));
        app.setStatus(rs.getString("status"));
        app.setAppliedAt(rs.getTimestamp("applied_at"));
        return app;
    }
}

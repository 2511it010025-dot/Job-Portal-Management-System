package com.jobportal.dao;

import com.jobportal.model.Employer;
import com.jobportal.model.JobSeeker;
import com.jobportal.model.User;
import com.jobportal.util.DBConnection;
import com.jobportal.util.PasswordUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public User authenticateUser(String email, String plainPassword) {
        String sql = "SELECT * FROM users WHERE email = ? AND status = 'ACTIVE'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password");
                    if (PasswordUtil.checkPassword(plainPassword, storedHash)) {
                        return extractUserFromResultSet(rs);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean registerJobSeeker(String email, String plainPassword, String fullName, String phone, String headline, String location) {
        String insertUserSql = "INSERT INTO users (email, password, role, status) VALUES (?, ?, 'JOB_SEEKER', 'ACTIVE')";
        String insertSeekerSql = "INSERT INTO job_seekers (user_id, full_name, phone, headline, location) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psUser = conn.prepareStatement(insertUserSql, Statement.RETURN_GENERATED_KEYS)) {
                psUser.setString(1, email);
                psUser.setString(2, PasswordUtil.hashPassword(plainPassword));
                int affected = psUser.executeUpdate();
                if (affected == 0) {
                    conn.rollback();
                    return false;
                }

                int userId = 0;
                try (ResultSet generatedKeys = psUser.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        userId = generatedKeys.getInt(1);
                    }
                }

                try (PreparedStatement psSeeker = conn.prepareStatement(insertSeekerSql)) {
                    psSeeker.setInt(1, userId);
                    psSeeker.setString(2, fullName);
                    psSeeker.setString(3, phone);
                    psSeeker.setString(4, headline);
                    psSeeker.setString(5, location);
                    psSeeker.executeUpdate();
                }

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                ex.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean registerEmployer(String email, String plainPassword, String companyName, String industry, String location, String website, String description) {
        String insertUserSql = "INSERT INTO users (email, password, role, status) VALUES (?, ?, 'EMPLOYER', 'ACTIVE')";
        String insertEmpSql = "INSERT INTO employers (user_id, company_name, industry, location, website, company_description) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psUser = conn.prepareStatement(insertUserSql, Statement.RETURN_GENERATED_KEYS)) {
                psUser.setString(1, email);
                psUser.setString(2, PasswordUtil.hashPassword(plainPassword));
                int affected = psUser.executeUpdate();
                if (affected == 0) {
                    conn.rollback();
                    return false;
                }

                int userId = 0;
                try (ResultSet generatedKeys = psUser.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        userId = generatedKeys.getInt(1);
                    }
                }

                try (PreparedStatement psEmp = conn.prepareStatement(insertEmpSql)) {
                    psEmp.setInt(1, userId);
                    psEmp.setString(2, companyName);
                    psEmp.setString(3, industry);
                    psEmp.setString(4, location);
                    psEmp.setString(5, website);
                    psEmp.setString(6, description);
                    psEmp.executeUpdate();
                }

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                ex.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public JobSeeker getJobSeekerByUserId(int userId) {
        String sql = "SELECT s.*, u.email FROM job_seekers s JOIN users u ON s.user_id = u.id WHERE s.user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    JobSeeker seeker = new JobSeeker();
                    seeker.setId(rs.getInt("id"));
                    seeker.setUserId(rs.getInt("user_id"));
                    seeker.setFullName(rs.getString("full_name"));
                    seeker.setPhone(rs.getString("phone"));
                    seeker.setHeadline(rs.getString("headline"));
                    seeker.setBio(rs.getString("bio"));
                    seeker.setSkills(rs.getString("skills"));
                    seeker.setLocation(rs.getString("location"));
                    seeker.setResumeFilename(rs.getString("resume_filename"));
                    seeker.setCreatedAt(rs.getTimestamp("created_at"));
                    seeker.setEmail(rs.getString("email"));
                    return seeker;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Employer getEmployerByUserId(int userId) {
        String sql = "SELECT e.*, u.email FROM employers e JOIN users u ON e.user_id = u.id WHERE e.user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Employer emp = new Employer();
                    emp.setId(rs.getInt("id"));
                    emp.setUserId(rs.getInt("user_id"));
                    emp.setCompanyName(rs.getString("company_name"));
                    emp.setCompanyLogo(rs.getString("company_logo"));
                    emp.setIndustry(rs.getString("industry"));
                    emp.setCompanyDescription(rs.getString("company_description"));
                    emp.setWebsite(rs.getString("website"));
                    emp.setLocation(rs.getString("location"));
                    emp.setCreatedAt(rs.getTimestamp("created_at"));
                    emp.setEmail(rs.getString("email"));
                    return emp;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateJobSeekerProfile(JobSeeker seeker) {
        String sql = "UPDATE job_seekers SET full_name = ?, phone = ?, headline = ?, bio = ?, skills = ?, location = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, seeker.getFullName());
            ps.setString(2, seeker.getPhone());
            ps.setString(3, seeker.getHeadline());
            ps.setString(4, seeker.getBio());
            ps.setString(5, seeker.getSkills());
            ps.setString(6, seeker.getLocation());
            ps.setInt(7, seeker.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateResume(int seekerId, String filename) {
        String sql = "UPDATE job_seekers SET resume_filename = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, filename);
            ps.setInt(2, seekerId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateEmployerProfile(Employer emp) {
        String sql = "UPDATE employers SET company_name = ?, industry = ?, location = ?, website = ?, company_description = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emp.getCompanyName());
            ps.setString(2, emp.getIndustry());
            ps.setString(3, emp.getLocation());
            ps.setString(4, emp.getWebsite());
            ps.setString(5, emp.getCompanyDescription());
            ps.setInt(6, emp.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(extractUserFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateUserStatus(int userId, String status) {
        String sql = "UPDATE users SET status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private User extractUserFromResultSet(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setEmail(rs.getString("email"));
        u.setPassword(rs.getString("password"));
        u.setRole(rs.getString("role"));
        u.setStatus(rs.getString("status"));
        u.setCreatedAt(rs.getTimestamp("created_at"));
        return u;
    }
}

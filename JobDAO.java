package com.jobportal.dao;

import com.jobportal.model.Job;
import com.jobportal.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JobDAO {

    public List<Job> searchJobs(String keyword, Integer categoryId, String location, String jobType, String statusFilter, int offset, int limit) {
        List<Job> jobs = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT j.*, e.company_name, e.company_logo, c.name as category_name " +
                "FROM jobs j " +
                "JOIN employers e ON j.employer_id = e.id " +
                "JOIN categories c ON j.category_id = c.id " +
                "WHERE 1=1 "
        );

        if (statusFilter != null && !statusFilter.isEmpty()) {
            sql.append("AND j.status = '").append(statusFilter).append("' ");
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (LOWER(j.title) LIKE ? OR LOWER(j.description) LIKE ? OR LOWER(e.company_name) LIKE ?) ");
        }

        if (categoryId != null && categoryId > 0) {
            sql.append("AND j.category_id = ? ");
        }

        if (location != null && !location.trim().isEmpty()) {
            sql.append("AND LOWER(j.location) LIKE ? ");
        }

        if (jobType != null && !jobType.trim().isEmpty()) {
            sql.append("AND j.job_type = ? ");
        }

        sql.append("ORDER BY j.created_at DESC LIMIT ? OFFSET ?");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int paramIndex = 1;
            if (keyword != null && !keyword.trim().isEmpty()) {
                String kw = "%" + keyword.toLowerCase().trim() + "%";
                ps.setString(paramIndex++, kw);
                ps.setString(paramIndex++, kw);
                ps.setString(paramIndex++, kw);
            }

            if (categoryId != null && categoryId > 0) {
                ps.setInt(paramIndex++, categoryId);
            }

            if (location != null && !location.trim().isEmpty()) {
                ps.setString(paramIndex++, "%" + location.toLowerCase().trim() + "%");
            }

            if (jobType != null && !jobType.trim().isEmpty()) {
                ps.setString(paramIndex++, jobType);
            }

            ps.setInt(paramIndex++, limit);
            ps.setInt(paramIndex++, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    jobs.add(extractJobFromResultSet(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return jobs;
    }

    public int getSearchJobsCount(String keyword, Integer categoryId, String location, String jobType, String statusFilter) {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM jobs j JOIN employers e ON j.employer_id = e.id WHERE 1=1 "
        );

        if (statusFilter != null && !statusFilter.isEmpty()) {
            sql.append("AND j.status = '").append(statusFilter).append("' ");
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (LOWER(j.title) LIKE ? OR LOWER(j.description) LIKE ? OR LOWER(e.company_name) LIKE ?) ");
        }

        if (categoryId != null && categoryId > 0) {
            sql.append("AND j.category_id = ? ");
        }

        if (location != null && !location.trim().isEmpty()) {
            sql.append("AND LOWER(j.location) LIKE ? ");
        }

        if (jobType != null && !jobType.trim().isEmpty()) {
            sql.append("AND j.job_type = ? ");
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int paramIndex = 1;
            if (keyword != null && !keyword.trim().isEmpty()) {
                String kw = "%" + keyword.toLowerCase().trim() + "%";
                ps.setString(paramIndex++, kw);
                ps.setString(paramIndex++, kw);
                ps.setString(paramIndex++, kw);
            }

            if (categoryId != null && categoryId > 0) {
                ps.setInt(paramIndex++, categoryId);
            }

            if (location != null && !location.trim().isEmpty()) {
                ps.setString(paramIndex++, "%" + location.toLowerCase().trim() + "%");
            }

            if (jobType != null && !jobType.trim().isEmpty()) {
                ps.setString(paramIndex++, jobType);
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public Job getJobById(int id) {
        String sql = "SELECT j.*, e.company_name, e.company_logo, c.name as category_name " +
                     "FROM jobs j " +
                     "JOIN employers e ON j.employer_id = e.id " +
                     "JOIN categories c ON j.category_id = c.id " +
                     "WHERE j.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractJobFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Job> getJobsByEmployerId(int employerId) {
        List<Job> jobs = new ArrayList<>();
        String sql = "SELECT j.*, e.company_name, e.company_logo, c.name as category_name " +
                     "FROM jobs j " +
                     "JOIN employers e ON j.employer_id = e.id " +
                     "JOIN categories c ON j.category_id = c.id " +
                     "WHERE j.employer_id = ? ORDER BY j.created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, employerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    jobs.add(extractJobFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return jobs;
    }

    public List<Job> getAllJobsForAdmin() {
        List<Job> jobs = new ArrayList<>();
        String sql = "SELECT j.*, e.company_name, e.company_logo, c.name as category_name " +
                     "FROM jobs j " +
                     "JOIN employers e ON j.employer_id = e.id " +
                     "JOIN categories c ON j.category_id = c.id " +
                     "ORDER BY j.created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                jobs.add(extractJobFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return jobs;
    }

    public boolean createJob(Job job) {
        String sql = "INSERT INTO jobs (employer_id, category_id, title, description, requirements, skills_required, location, job_type, salary_range, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, job.getEmployerId());
            ps.setInt(2, job.getCategoryId());
            ps.setString(3, job.getTitle());
            ps.setString(4, job.getDescription());
            ps.setString(5, job.getRequirements());
            ps.setString(6, job.getSkillsRequired());
            ps.setString(7, job.getLocation());
            ps.setString(8, job.getJobType());
            ps.setString(9, job.getSalaryRange());
            ps.setString(10, job.getStatus() != null ? job.getStatus() : "APPROVED");
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateJob(Job job) {
        String sql = "UPDATE jobs SET category_id = ?, title = ?, description = ?, requirements = ?, skills_required = ?, location = ?, job_type = ?, salary_range = ?, status = ? WHERE id = ? AND employer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, job.getCategoryId());
            ps.setString(2, job.getTitle());
            ps.setString(3, job.getDescription());
            ps.setString(4, job.getRequirements());
            ps.setString(5, job.getSkillsRequired());
            ps.setString(6, job.getLocation());
            ps.setString(7, job.getJobType());
            ps.setString(8, job.getSalaryRange());
            ps.setString(9, job.getStatus());
            ps.setInt(10, job.getId());
            ps.setInt(11, job.getEmployerId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateJobStatusByAdmin(int jobId, String status) {
        String sql = "UPDATE jobs SET status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, jobId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteJob(int jobId, int employerId) {
        String sql = "DELETE FROM jobs WHERE id = ? AND employer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jobId);
            ps.setInt(2, employerId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteJobByAdmin(int jobId) {
        String sql = "DELETE FROM jobs WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jobId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Job extractJobFromResultSet(ResultSet rs) throws SQLException {
        Job job = new Job();
        job.setId(rs.getInt("id"));
        job.setEmployerId(rs.getInt("employer_id"));
        job.setCategoryId(rs.getInt("category_id"));
        job.setTitle(rs.getString("title"));
        job.setDescription(rs.getString("description"));
        job.setRequirements(rs.getString("requirements"));
        job.setSkillsRequired(rs.getString("skills_required"));
        job.setLocation(rs.getString("location"));
        job.setJobType(rs.getString("job_type"));
        job.setSalaryRange(rs.getString("salary_range"));
        job.setStatus(rs.getString("status"));
        job.setCreatedAt(rs.getTimestamp("created_at"));
        try {
            job.setCompanyName(rs.getString("company_name"));
            job.setCompanyLogo(rs.getString("company_logo"));
            job.setCategoryName(rs.getString("category_name"));
        } catch (SQLException ignored) {}
        return job;
    }
}

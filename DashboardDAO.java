package com.jobportal.dao;

import com.jobportal.util.DBConnection;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

public class DashboardDAO {

    public Map<String, Integer> getAdminStats() {
        Map<String, Integer> stats = new HashMap<>();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users")) {
                if (rs.next()) stats.put("totalUsers", rs.getInt(1));
            }
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM employers")) {
                if (rs.next()) stats.put("totalEmployers", rs.getInt(1));
            }
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM job_seekers")) {
                if (rs.next()) stats.put("totalSeekers", rs.getInt(1));
            }
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM jobs")) {
                if (rs.next()) stats.put("totalJobs", rs.getInt(1));
            }
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM jobs WHERE status = 'PENDING'")) {
                if (rs.next()) stats.put("pendingJobs", rs.getInt(1));
            }
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM applications")) {
                if (rs.next()) stats.put("totalApplications", rs.getInt(1));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return stats;
    }

    public Map<String, Integer> getEmployerStats(int employerId) {
        Map<String, Integer> stats = new HashMap<>();
        String totalJobsSql = "SELECT COUNT(*) FROM jobs WHERE employer_id = " + employerId;
        String activeJobsSql = "SELECT COUNT(*) FROM jobs WHERE employer_id = " + employerId + " AND status = 'APPROVED'";
        String totalAppsSql = "SELECT COUNT(*) FROM applications a JOIN jobs j ON a.job_id = j.id WHERE j.employer_id = " + employerId;
        String pendingAppsSql = "SELECT COUNT(*) FROM applications a JOIN jobs j ON a.job_id = j.id WHERE j.employer_id = " + employerId + " AND a.status = 'APPLIED'";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            try (ResultSet rs = stmt.executeQuery(totalJobsSql)) {
                if (rs.next()) stats.put("postedJobs", rs.getInt(1));
            }
            try (ResultSet rs = stmt.executeQuery(activeJobsSql)) {
                if (rs.next()) stats.put("activeJobs", rs.getInt(1));
            }
            try (ResultSet rs = stmt.executeQuery(totalAppsSql)) {
                if (rs.next()) stats.put("totalApplicants", rs.getInt(1));
            }
            try (ResultSet rs = stmt.executeQuery(pendingAppsSql)) {
                if (rs.next()) stats.put("pendingApplicants", rs.getInt(1));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return stats;
    }
}

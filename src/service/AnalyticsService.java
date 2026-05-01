package service;

import db.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.LinkedHashMap;
import java.util.Map;

public class AnalyticsService {

    public int totalPatients() throws Exception {
        String sql = "SELECT COUNT(*) FROM PATIENT";
        try (Connection con = DBConnection.getInstance().getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    public int totalFailures() throws Exception {
        String sql = "SELECT COUNT(*) FROM FAILURE";
        try (Connection con = DBConnection.getInstance().getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    public Double averageRiskScore() throws Exception {
        String sql = "SELECT AVG(score_value) FROM RISK_SCORE";
        try (Connection con = DBConnection.getInstance().getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                double value = rs.getDouble(1);
                return rs.wasNull() ? null : value;
            }
            return null;
        }
    }

    public Double systemReliability() throws Exception {
        String sql = "SELECT AVG(reliability_score) FROM DEPARTMENT";
        try (Connection con = DBConnection.getInstance().getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                double value = rs.getDouble(1);
                return rs.wasNull() ? null : value;
            }
            return null;
        }
    }

    public int totalAssumptions() throws Exception {
        String sql = "SELECT COUNT(*) AS cnt FROM ASSUMPTION";
        try (Connection con = DBConnection.getInstance().getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("cnt");
            }
            return 0;
        }
    }

    public Map<String, Integer> getAssumptionStatusCounts() throws Exception {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("Pending", 0);
        map.put("Completed", 0);
        map.put("Failed", 0);

        String sql = "SELECT status_value, COUNT(*) AS cnt " +
                "FROM ASSUMPTION_STATUS " +
                "GROUP BY status_value " +
                "ORDER BY status_value";

        try (Connection con = DBConnection.getInstance().getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String status = rs.getString("status_value");
                int count = rs.getInt("cnt");
                if (status != null) {
                    String normalized = status.trim().toUpperCase();
                    if ("PENDING".equals(normalized)) {
                        map.put("Pending", map.get("Pending") + count);
                    } else if ("COMPLETED".equals(normalized) || "VERIFIED".equals(normalized)) {
                        map.put("Completed", map.get("Completed") + count);
                    } else if ("FAILED".equals(normalized)) {
                        map.put("Failed", map.get("Failed") + count);
                    } else {
                        map.put(status, count);
                    }
                }
            }
        }
        return map;
    }

    public Map<String, Integer> getRiskLevelCounts() throws Exception {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("HIGH", 0);
        map.put("MEDIUM", 0);
        map.put("LOW", 0);

        String sql = "SELECT UPPER(risk_level) AS risk_level, COUNT(*) AS cnt " +
                "FROM ASSUMPTION " +
                "GROUP BY UPPER(risk_level) " +
                "ORDER BY UPPER(risk_level)";

        try (Connection con = DBConnection.getInstance().getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String risk = rs.getString("risk_level");
                int count = rs.getInt("cnt");
                map.put(risk, count);
            }
        }
        return map;
    }

    public double reliabilityScore() throws Exception {
        int total = totalAssumptions();
        int failures = totalFailures();

        if (total <= 0) {
            return 100.0;
        }

        double score = 100.0 - (((double) failures / total) * 100.0);
        if (score < 0)
            score = 0;
        return Math.round(score * 100.0) / 100.0;
    }

    public Map<String, Integer> getDepartmentFailureCounts() throws Exception {
        Map<String, Integer> map = new LinkedHashMap<>();

        String sql = "SELECT d.department_name, COUNT(*) AS cnt " +
                "FROM ASSUMPTION a " +
                "JOIN ASSUMPTION_STATUS s ON s.assumption_id = a.assumption_id " +
                "JOIN CARE_ACTION c ON c.action_id = a.action_id " +
                "JOIN DEPARTMENT d ON d.department_id = c.department_id " +
                "WHERE UPPER(s.status_value) = 'FAILED' " +
                "GROUP BY d.department_name " +
                "ORDER BY cnt DESC";

        try (Connection con = DBConnection.getInstance().getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                map.put(rs.getString("department_name"), rs.getInt("cnt"));
            }
        }
        return map;
    }

    public Map<String, Double> getDepartmentAverageRisk() throws Exception {
        Map<String, Double> map = new LinkedHashMap<>();

        String sql = "SELECT d.department_name, ROUND(AVG(r.score_value), 2) AS avg_score " +
                "FROM RISK_SCORE r " +
                "JOIN FAILURE f ON f.failure_id = r.failure_id " +
                "JOIN ASSUMPTION a ON UPPER(a.risk_level) = UPPER(f.severity) " +
                "JOIN CARE_ACTION c ON c.action_id = a.action_id " +
                "JOIN DEPARTMENT d ON d.department_id = c.department_id " +
                "GROUP BY d.department_name " +
                "ORDER BY avg_score DESC";

        try (Connection con = DBConnection.getInstance().getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                map.put(rs.getString("department_name"), rs.getDouble("avg_score"));
            }
        }
        return map;
    }
}
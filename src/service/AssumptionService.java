package service;

import db.DBConnection;
import model.AssumptionRow;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AssumptionService {
    private final IdGeneratorService idGeneratorService = new IdGeneratorService();

    public List<AssumptionRow> getAssumptionsWithStatus() throws SQLException {
        String sql =
                "SELECT a.assumption_id, a.assumption_type, a.expected_time, a.risk_level, a.action_id, s.status_value " +
                "FROM ASSUMPTION a " +
                "JOIN ASSUMPTION_STATUS s ON s.assumption_id = a.assumption_id " +
                "ORDER BY a.assumption_id";

        List<AssumptionRow> list = new ArrayList<>();
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new AssumptionRow(
                        rs.getInt("assumption_id"),
                        rs.getString("assumption_type"),
                        rs.getInt("expected_time"),
                        rs.getString("risk_level"),
                        rs.getInt("action_id"),
                        rs.getString("status_value")
                ));
            }
        }
        return list;
    }

    /**
     * Creates a new ASSUMPTION and its ASSUMPTION_STATUS as "Pending".
     * This keeps the system beginner-friendly without requiring DB triggers/procedures.
     */
    public int createAssumption(int actionId, String assumptionType, int expectedTimeHours, String riskLevel) throws SQLException {
        int assumptionId = idGeneratorService.nextId("ASSUMPTION", "assumption_id");

        String insertAssumption = "INSERT INTO ASSUMPTION(assumption_id, assumption_type, expected_time, risk_level, action_id) " +
                "VALUES (?, ?, ?, ?, ?)";
        String insertStatus = "INSERT INTO ASSUMPTION_STATUS(assumption_id, status_value) VALUES (?, ?)";

        try (Connection con = DBConnection.getInstance().getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(insertAssumption)) {
                    ps.setInt(1, assumptionId);
                    ps.setString(2, assumptionType);
                    ps.setInt(3, expectedTimeHours);
                    ps.setString(4, riskLevel);
                    ps.setInt(5, actionId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(insertStatus)) {
                    ps.setInt(1, assumptionId);
                    ps.setString(2, "Pending");
                    ps.executeUpdate();
                }

                con.commit();
                return assumptionId;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    /**
     * Updates status in ASSUMPTION_STATUS.
     * If newStatus == "Failed", it automatically inserts into FAILURE.
     *
     * This method uses a single DB transaction for the update + failure insert.
     */
    public Integer updateAssumptionStatus(int assumptionId, String newStatus) throws SQLException {
        String getRiskSql = "SELECT risk_level FROM ASSUMPTION WHERE assumption_id = ?";
        String updateSql = "UPDATE ASSUMPTION_STATUS SET status_value = ? WHERE assumption_id = ?";

        try (Connection con = DBConnection.getInstance().getConnection()) {
            con.setAutoCommit(false);
            try {
                String riskLevel = null;
                try (PreparedStatement ps = con.prepareStatement(getRiskSql)) {
                    ps.setInt(1, assumptionId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            riskLevel = rs.getString("risk_level");
                        }
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                    ps.setString(1, newStatus);
                    ps.setInt(2, assumptionId);
                    ps.executeUpdate();
                }

                Integer newFailureId = null;
                if ("Failed".equalsIgnoreCase(newStatus)) {
                    // Insert failure using same transaction connection via local insert
                    newFailureId = createFailureAndRiskScoreInTransaction(con, riskLevel == null ? "UNKNOWN" : riskLevel);
                }

                con.commit();
                return newFailureId;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    private Integer createFailureAndRiskScoreInTransaction(Connection con, String severity) throws SQLException {
        int nextFailureId;
        String nextFailureSql = "SELECT NVL(MAX(failure_id), 0) + 1 AS next_id FROM FAILURE";
        try (PreparedStatement ps = con.prepareStatement(nextFailureSql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            nextFailureId = rs.getInt("next_id");
        }

        String insertFailureSql = "INSERT INTO FAILURE(failure_id, failure_time, severity) VALUES (?, SYSDATE, ?)";
        try (PreparedStatement ps = con.prepareStatement(insertFailureSql)) {
            ps.setInt(1, nextFailureId);
            ps.setString(2, severity);
            ps.executeUpdate();
        }

        // Also create a risk score entry (simple mapping for college project)
        int nextRiskId;
        String nextRiskSql = "SELECT NVL(MAX(risk_id), 0) + 1 AS next_id FROM RISK_SCORE";
        try (PreparedStatement ps = con.prepareStatement(nextRiskSql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            nextRiskId = rs.getInt("next_id");
        }

        double score = mapSeverityToScore(severity);
        String insertRiskSql = "INSERT INTO RISK_SCORE(risk_id, score_value, calculated_date, failure_id) VALUES (?, ?, SYSDATE, ?)";
        try (PreparedStatement ps = con.prepareStatement(insertRiskSql)) {
            ps.setInt(1, nextRiskId);
            ps.setDouble(2, score);
            ps.setInt(3, nextFailureId);
            ps.executeUpdate();
        }

        return nextFailureId;
    }

    private double mapSeverityToScore(String severity) {
        if (severity == null) return 50;
        String s = severity.trim().toUpperCase();
        if ("HIGH".equals(s)) return 85;
        if ("MEDIUM".equals(s)) return 60;
        if ("LOW".equals(s)) return 30;
        return 50;
    }
}

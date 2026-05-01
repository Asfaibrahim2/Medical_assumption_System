package service;

import db.DBConnection;
import model.RiskScore;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RiskScoreService {
    public List<RiskScore> getAllRiskScores() throws SQLException {
        String sql = "SELECT risk_id, score_value, calculated_date, failure_id FROM RISK_SCORE ORDER BY risk_id";
        List<RiskScore> list = new ArrayList<>();
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new RiskScore(
                        rs.getInt("risk_id"),
                        rs.getDouble("score_value"),
                        rs.getTimestamp("calculated_date"),
                        rs.getInt("failure_id")
                ));
            }
        }
        return list;
    }

    public Double averageRiskScore() throws SQLException {
        String sql = "SELECT AVG(score_value) AS avg_score FROM RISK_SCORE";
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            double avg = rs.getDouble("avg_score");
            if (rs.wasNull()) return null;
            return avg;
        }
    }
}

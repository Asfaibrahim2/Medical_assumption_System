package service;

import db.DBConnection;
import model.Failure;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FailureService {
    private final IdGeneratorService idGeneratorService = new IdGeneratorService();

    /**
     * Creates a FAILURE record using SYSDATE as failure_time.
     * @return new failure_id
     */
    public int createFailure(String severity) throws SQLException {
        int failureId = idGeneratorService.nextId("FAILURE", "failure_id");
        String sql = "INSERT INTO FAILURE(failure_id, failure_time, severity) VALUES (?, SYSDATE, ?)";
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, failureId);
            ps.setString(2, severity);
            ps.executeUpdate();
        }
        return failureId;
    }

    public List<Failure> getAllFailures() throws SQLException {
        String sql = "SELECT failure_id, failure_time, severity FROM FAILURE ORDER BY failure_id";
        List<Failure> list = new ArrayList<>();
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Failure(
                        rs.getInt("failure_id"),
                        rs.getTimestamp("failure_time"),
                        rs.getString("severity")
                ));
            }
        }
        return list;
    }

    public int countFailures() throws SQLException {
        String sql = "SELECT COUNT(*) AS cnt FROM FAILURE";
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt("cnt");
        }
    }
}

package service;

import db.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Simple ID generation helper for projects where sequences are not provided.
 * It uses MAX(id)+1. This is OK for a DBMS college project / single-user desktop app.
 *
 * If multiple users insert concurrently, use Oracle SEQUENCE instead.
 */
public class IdGeneratorService {
    public int nextId(String tableName, String idColumn) throws SQLException {
        String sql = "SELECT NVL(MAX(" + idColumn + "), 0) + 1 AS next_id FROM " + tableName;
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("next_id");
            }
            return 1;
        }
    }
}

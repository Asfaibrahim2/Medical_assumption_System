package service;

import db.DBConnection;
import model.CareAction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CareActionService {

    /**
     * Inserts a new CARE_ACTION row. Uses SYSDATE for action_time.
     */
    public void addCareAction(int actionId,
                              String actionType,
                              int patientId,
                              int doctorId,
                              int departmentId,
                              int workflowId) throws SQLException {

        String sql = "INSERT INTO CARE_ACTION(action_id, action_type, action_time, patient_id, doctor_id, department_id, workflow_id) " +
                "VALUES (?, ?, SYSDATE, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, actionId);
            ps.setString(2, actionType);
            ps.setInt(3, patientId);
            ps.setInt(4, doctorId);
            ps.setInt(5, departmentId);
            ps.setInt(6, workflowId);
            ps.executeUpdate();
        }
    }

    public List<CareAction> getAllCareActions() throws SQLException {
        String sql = "SELECT action_id, action_type, action_time, patient_id, doctor_id, department_id, workflow_id " +
                "FROM CARE_ACTION ORDER BY action_id";

        List<CareAction> list = new ArrayList<>();
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new CareAction(
                        rs.getInt("action_id"),
                        rs.getString("action_type"),
                        rs.getTimestamp("action_time"),
                        rs.getInt("patient_id"),
                        rs.getInt("doctor_id"),
                        rs.getInt("department_id"),
                        rs.getInt("workflow_id")
                ));
            }
        }
        return list;
    }
}

package service;

import db.DBConnection;
import model.Patient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PatientService {

    public void addPatient(int patientId, String name, int age, String gender) throws SQLException {
        String sql = "INSERT INTO PATIENT(patient_id, name, age, gender) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ps.setString(2, name);
            ps.setInt(3, age);
            ps.setString(4, gender);
            ps.executeUpdate();
        }
    }

    public List<Patient> getAllPatients() throws SQLException {
        String sql = "SELECT patient_id, name, age, gender FROM PATIENT ORDER BY patient_id";
        List<Patient> list = new ArrayList<>();
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Patient(
                        rs.getInt("patient_id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("gender")
                ));
            }
        }
        return list;
    }

    public int countPatients() throws SQLException {
        String sql = "SELECT COUNT(*) AS cnt FROM PATIENT";
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt("cnt");
        }
    }
}

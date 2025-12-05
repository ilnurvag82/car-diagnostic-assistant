package com.cardiagnostic.dao;

import com.cardiagnostic.Database;
import com.cardiagnostic.model.DiagnosisRecord;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DiagnosisDao {

    // Сохранить запись диагностики
    public boolean saveDiagnosis(DiagnosisRecord record) {
        String sql = "INSERT INTO diagnosis_history (car_name, symptoms, detected_problem) VALUES (?, ?, ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, record.getCarName());
            pstmt.setString(2, record.getSymptoms());
            pstmt.setString(3, record.getDetectedProblem());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Ошибка сохранения диагностики: " + e.getMessage());
        }
        return false;
    }

    // Получить всю историю
    public List<DiagnosisRecord> getAllHistory() {
        List<DiagnosisRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM diagnosis_history ORDER BY diagnosis_date DESC";

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                records.add(extractRecord(rs));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка получения истории: " + e.getMessage());
        }
        return records;
    }

    // Поиск по названию машины
    public List<DiagnosisRecord> searchByCarName(String carName) {
        List<DiagnosisRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM diagnosis_history WHERE car_name LIKE ? ORDER BY diagnosis_date DESC";

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + carName + "%");
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                records.add(extractRecord(rs));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка поиска по машине: " + e.getMessage());
        }
        return records;
    }

    // Удалить запись
    public boolean deleteRecord(int id) {
        String sql = "DELETE FROM diagnosis_history WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Ошибка удаления записи: " + e.getMessage());
        }
        return false;
    }

    // Извлечь DiagnosisRecord из ResultSet
    private DiagnosisRecord extractRecord(ResultSet rs) throws SQLException {
        DiagnosisRecord record = new DiagnosisRecord();
        record.setId(rs.getInt("id"));
        record.setCarName(rs.getString("car_name"));
        record.setSymptoms(rs.getString("symptoms"));
        record.setDetectedProblem(rs.getString("detected_problem"));

        Timestamp timestamp = rs.getTimestamp("diagnosis_date");
        if (timestamp != null) {
            record.setDiagnosisDate(timestamp.toLocalDateTime());
        }

        return record;
    }
}
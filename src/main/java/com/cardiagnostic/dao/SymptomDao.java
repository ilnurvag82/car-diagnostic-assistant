package com.cardiagnostic.dao;

import com.cardiagnostic.Database;
import com.cardiagnostic.model.Symptom;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SymptomDao {

    // Получить все симптомы
    public List<Symptom> getAllSymptoms() {
        List<Symptom> symptoms = new ArrayList<>();
        String sql = "SELECT * FROM symptoms ORDER BY description";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                symptoms.add(extractSymptom(rs));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка получения симптомов: " + e.getMessage());
        }
        return symptoms;
    }

    // Получить симптомы для проблемы
    public List<Symptom> getSymptomsForProblem(int problemId) {
        List<Symptom> symptoms = new ArrayList<>();
        String sql = "SELECT * FROM symptoms WHERE problem_id = ? ORDER BY description";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, problemId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                symptoms.add(extractSymptom(rs));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка получения симптомов: " + e.getMessage());
        }
        return symptoms;
    }

    // Получить симптом по описанию
    public Symptom getSymptomByDescription(String description) {
        String sql = "SELECT * FROM symptoms WHERE description = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, description);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractSymptom(rs);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка поиска симптома: " + e.getMessage());
        }
        return null;
    }

    // Добавить новый симптом
    public boolean addSymptom(Symptom symptom) {
        String sql = "INSERT INTO symptoms (problem_id, description) VALUES (?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, symptom.getProblemId());
            pstmt.setString(2, symptom.getDescription());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Ошибка добавления симптома: " + e.getMessage());
        }
        return false;
    }

    // Извлечь Symptom из ResultSet
    private Symptom extractSymptom(ResultSet rs) throws SQLException {
        Symptom symptom = new Symptom();
        symptom.setId(rs.getInt("id"));
        symptom.setProblemId(rs.getInt("problem_id"));
        symptom.setDescription(rs.getString("description"));
        return symptom;
    }

    // ПРАВИЛЬНЫЙ метод для получения соединения
    private Connection getConnection() {
        Connection conn = Database.getConnection();
        // Проверяем, не закрыто ли соединение
        try {
            if (conn != null && conn.isClosed()) {
                // Если соединение закрыто, получаем новое
                return Database.getNewConnection();
            }
        } catch (SQLException e) {
            System.err.println("Ошибка проверки соединения: " + e.getMessage());
        }
        return conn;
    }
}
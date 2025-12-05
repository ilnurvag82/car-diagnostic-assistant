package com.cardiagnostic.dao;

import com.cardiagnostic.Database;
import com.cardiagnostic.model.Problem;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProblemDao {

    // Получить все проблемы
    public List<Problem> getAllProblems() {
        List<Problem> problems = new ArrayList<>();
        String sql = "SELECT * FROM problems ORDER BY name";

        try (Connection conn = Database.getConnection();  // ПРАВИЛЬНО
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                problems.add(extractProblem(rs));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка получения проблем: " + e.getMessage());
        }
        return problems;
    }

    // Получить проблему по ID
    public Problem getProblemById(int id) {
        String sql = "SELECT * FROM problems WHERE id = ?";

        try (Connection conn = Database.getConnection();  // ПРАВИЛЬНО
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractProblem(rs);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка получения проблемы: " + e.getMessage());
        }
        return null;
    }

    // Получить проблемы по симптомам
    public List<Problem> getProblemsBySymptom(String symptomDescription) {
        List<Problem> problems = new ArrayList<>();
        String sql = """
            SELECT p.* FROM problems p
            JOIN symptoms s ON p.id = s.problem_id
            WHERE s.description LIKE ?
            GROUP BY p.id
            ORDER BY COUNT(s.id) DESC
        """;

        try (Connection conn = Database.getConnection();  // ПРАВИЛЬНО
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + symptomDescription + "%");
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                problems.add(extractProblem(rs));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка поиска проблем по симптому: " + e.getMessage());
        }
        return problems;
    }

    // Добавить новую проблему
    public boolean addProblem(Problem problem) {
        String sql = "INSERT INTO problems (name, category, description, fix_difficulty, estimated_cost) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Database.getConnection();  // ПРАВИЛЬНО
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, problem.getName());
            pstmt.setString(2, problem.getCategory());
            pstmt.setString(3, problem.getDescription());
            pstmt.setString(4, problem.getFixDifficulty());
            pstmt.setString(5, problem.getEstimatedCost());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    problem.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Ошибка добавления проблемы: " + e.getMessage());
        }
        return false;
    }

    // Удалить проблему
    public boolean deleteProblem(int id) {
        String sql = "DELETE FROM problems WHERE id = ?";

        try (Connection conn = Database.getConnection();  // ПРАВИЛЬНО
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Ошибка удаления проблемы: " + e.getMessage());
        }
        return false;
    }

    // Извлечь Problem из ResultSet
    private Problem extractProblem(ResultSet rs) throws SQLException {
        Problem problem = new Problem();
        problem.setId(rs.getInt("id"));
        problem.setName(rs.getString("name"));
        problem.setCategory(rs.getString("category"));
        problem.setDescription(rs.getString("description"));
        problem.setFixDifficulty(rs.getString("fix_difficulty"));
        problem.setEstimatedCost(rs.getString("estimated_cost"));
        return problem;
    }
}
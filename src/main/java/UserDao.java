package com.cardiagnostic.dao;

import com.cardiagnostic.Database;
import com.cardiagnostic.model.User;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;

public class UserDao {

    // Регистрация нового пользователя
    public boolean registerUser(User user, String plainPassword) {
        String sql = "INSERT INTO users (username, password_hash, email, full_name, role) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Хэшируем пароль (в реальном приложении используйте BCrypt)
            String passwordHash = hashPassword(plainPassword);

            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, passwordHash);
            pstmt.setString(3, user.getEmail());
            pstmt.setString(4, user.getFullName());
            pstmt.setString(5, user.getRole() != null ? user.getRole() : "user");

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Ошибка регистрации пользователя: " + e.getMessage());
            return false;
        }
    }

    // Авторизация пользователя
    public Optional<User> authenticate(String username, String plainPassword) {
        String sql = "SELECT * FROM users WHERE username = ? AND is_active = 1";

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String storedHash = rs.getString("password_hash");

                // Проверяем пароль (в реальном приложении используйте BCrypt.checkpw())
                if (verifyPassword(plainPassword, storedHash)) {
                    User user = extractUser(rs);

                    // Обновляем время последнего входа
                    updateLastLogin(user.getId());

                    return Optional.of(user);
                }
            }
        } catch (SQLException e) {
            System.err.println("Ошибка авторизации: " + e.getMessage());
        }

        return Optional.empty();
    }

    // Проверка существования пользователя
    public boolean userExists(String username, String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ? OR email = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, email);
            ResultSet rs = pstmt.executeQuery();

            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.err.println("Ошибка проверки пользователя: " + e.getMessage());
            return false;
        }
    }

    // Получить пользователя по ID
    public Optional<User> getUserById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return Optional.of(extractUser(rs));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка получения пользователя: " + e.getMessage());
        }

        return Optional.empty();
    }

    // Обновить профиль пользователя
    public boolean updateUserProfile(int userId, String email, String fullName) {
        String sql = "UPDATE users SET email = ?, full_name = ? WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            pstmt.setString(2, fullName);
            pstmt.setInt(3, userId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Ошибка обновления профиля: " + e.getMessage());
            return false;
        }
    }

    // Изменить пароль
    public boolean changePassword(int userId, String newPassword) {
        String sql = "UPDATE users SET password_hash = ? WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String passwordHash = hashPassword(newPassword);
            pstmt.setString(1, passwordHash);
            pstmt.setInt(2, userId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Ошибка изменения пароля: " + e.getMessage());
            return false;
        }
    }

    // Вспомогательные методы
    private void updateLastLogin(int userId) {
        String sql = "UPDATE users SET last_login = CURRENT_TIMESTAMP WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Ошибка обновления last_login: " + e.getMessage());
        }
    }

    private User extractUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setEmail(rs.getString("email"));
        user.setFullName(rs.getString("full_name"));
        user.setRole(rs.getString("role"));

        Timestamp timestamp = rs.getTimestamp("created_at");
        if (timestamp != null) {
            user.setCreatedAt(timestamp.toLocalDateTime());
        }

        timestamp = rs.getTimestamp("last_login");
        if (timestamp != null) {
            user.setLastLogin(timestamp.toLocalDateTime());
        }

        return user;
    }

    // Простое хэширование (ЗАМЕНИТЕ на BCrypt в реальном приложении!)
    private String hashPassword(String password) {
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();

            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }

            return hexString.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    private boolean verifyPassword(String plainPassword, String storedHash) {
        return hashPassword(plainPassword).equals(storedHash);
    }
}
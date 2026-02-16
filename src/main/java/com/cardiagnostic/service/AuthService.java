package com.cardiagnostic.service;

import com.cardiagnostic.dao.UserDao;
import com.cardiagnostic.model.User;
import java.util.Optional;

public class AuthService {
    private static AuthService instance;
    private User currentUser;
    private final UserDao userDao;

    private AuthService() {
        userDao = new UserDao();
        currentUser = null;
    }

    public static synchronized AuthService getInstance() {
        if (instance == null) {
            instance = new AuthService();
        }
        return instance;
    }

    // Регистрация
    public boolean register(String username, String email, String fullName, String password) {
        // Проверяем, существует ли пользователь
        if (userDao.userExists(username, email)) {
            return false;
        }

        // Создаем нового пользователя
        User newUser = new User(username, email, fullName, "user");

        // Регистрируем в БД
        return userDao.registerUser(newUser, password);
    }

    // Авторизация
    public boolean login(String username, String password) {
        Optional<User> userOptional = userDao.authenticate(username, password);

        if (userOptional.isPresent()) {
            currentUser = userOptional.get();
            return true;
        }

        return false;
    }

    // Выход
    public void logout() {
        currentUser = null;
    }

    // Проверка авторизации
    public boolean isAuthenticated() {
        return currentUser != null;
    }

    // Получить текущего пользователя
    public User getCurrentUser() {
        return currentUser;
    }

    // Проверка роли
    public boolean isAdmin() {
        return currentUser != null && "admin".equals(currentUser.getRole());
    }

    // Обновить профиль
    public boolean updateProfile(String email, String fullName) {
        if (currentUser == null) return false;

        boolean success = userDao.updateUserProfile(currentUser.getId(), email, fullName);
        if (success) {
            currentUser.setEmail(email);
            currentUser.setFullName(fullName);
        }
        return success;
    }

    // Смена пароля
    public boolean changePassword(String oldPassword, String newPassword) {
        if (currentUser == null) return false;

        // Проверяем старый пароль
        Optional<User> checkUser = userDao.authenticate(currentUser.getUsername(), oldPassword);
        if (checkUser.isEmpty()) {
            return false;
        }

        // Меняем пароль
        return userDao.changePassword(currentUser.getId(), newPassword);
    }
}
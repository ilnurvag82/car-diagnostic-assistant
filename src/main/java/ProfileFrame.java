package com.cardiagnostic.ui;

import com.cardiagnostic.service.AuthService;
import javax.swing.*;
import java.awt.*;

public class ProfileFrame extends JFrame {
    private JTextField fullNameField, emailField, usernameField;
    private JLabel roleLabel, createdLabel, lastLoginLabel;
    private final MainFrame parent;

    public ProfileFrame(MainFrame parent) {
        this.parent = parent;
        initializeUI();
        loadUserData();
    }

    private void initializeUI() {
        setTitle("Профиль пользователя");
        setSize(500, 450);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Заголовок
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("👤 Профиль пользователя");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(new Color(41, 128, 185));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        // Информация о пользователе
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Личная информация"),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 10, 5);

        // Поля для редактирования
        gbc.gridx = 0; gbc.gridy = 0;
        infoPanel.add(new JLabel("Полное имя:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        fullNameField = new JTextField(20);
        infoPanel.add(fullNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        infoPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        emailField = new JTextField(20);
        infoPanel.add(emailField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        infoPanel.add(new JLabel("Имя пользователя:"), gbc);
        gbc.gridx = 1;
        usernameField = new JTextField(20);
        usernameField.setEditable(false); // Нельзя менять username
        usernameField.setBackground(new Color(240, 240, 240));
        infoPanel.add(usernameField, gbc);

        // Статистика
        gbc.gridx = 0; gbc.gridy = 3;
        infoPanel.add(new JLabel("Роль:"), gbc);
        gbc.gridx = 1;
        roleLabel = new JLabel();
        roleLabel.setForeground(new Color(155, 89, 182));
        infoPanel.add(roleLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        infoPanel.add(new JLabel("Дата регистрации:"), gbc);
        gbc.gridx = 1;
        createdLabel = new JLabel();
        infoPanel.add(createdLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        infoPanel.add(new JLabel("Последний вход:"), gbc);
        gbc.gridx = 1;
        lastLoginLabel = new JLabel();
        infoPanel.add(lastLoginLabel, gbc);

        // Кнопки
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));

        JButton saveButton = new JButton("Сохранить изменения");
        saveButton.setBackground(new Color(46, 204, 113));
        saveButton.setForeground(Color.WHITE);
        saveButton.addActionListener(e -> saveProfile());

        JButton changePassButton = new JButton("Сменить пароль");
        changePassButton.setBackground(new Color(52, 152, 219));
        changePassButton.setForeground(Color.WHITE);
        changePassButton.addActionListener(e -> changePassword());

        JButton closeButton = new JButton("Закрыть");
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(changePassButton);
        buttonPanel.add(closeButton);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(infoPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadUserData() {
        AuthService authService = AuthService.getInstance();
        var user = authService.getCurrentUser();

        if (user != null) {
            fullNameField.setText(user.getFullName());
            emailField.setText(user.getEmail());
            usernameField.setText(user.getUsername());
            roleLabel.setText(user.getRole());

            if (user.getCreatedAt() != null) {
                createdLabel.setText(user.getCreatedAt().toString().replace("T", " "));
            }

            if (user.getLastLogin() != null) {
                lastLoginLabel.setText(user.getLastLogin().toString().replace("T", " "));
            } else {
                lastLoginLabel.setText("Никогда");
            }
        }
    }

    private void saveProfile() {
        String fullName = fullNameField.getText().trim();
        String email = emailField.getText().trim();

        if (fullName.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Заполните все поля",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!email.contains("@")) {
            JOptionPane.showMessageDialog(this,
                    "Введите корректный email",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        AuthService authService = AuthService.getInstance();

        if (authService.updateProfile(email, fullName)) {
            JOptionPane.showMessageDialog(this,
                    "Профиль успешно обновлен",
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);

            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Ошибка при обновлении профиля",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void changePassword() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));

        JPasswordField oldPassField = new JPasswordField(15);
        JPasswordField newPassField = new JPasswordField(15);
        JPasswordField confirmPassField = new JPasswordField(15);

        panel.add(new JLabel("Старый пароль:"));
        panel.add(oldPassField);
        panel.add(new JLabel("Новый пароль:"));
        panel.add(newPassField);
        panel.add(new JLabel("Подтвердите:"));
        panel.add(confirmPassField);

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Смена пароля", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            String oldPass = new String(oldPassField.getPassword());
            String newPass = new String(newPassField.getPassword());
            String confirmPass = new String(confirmPassField.getPassword());

            if (newPass.length() < 6) {
                JOptionPane.showMessageDialog(this,
                        "Новый пароль должен быть не менее 6 символов",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!newPass.equals(confirmPass)) {
                JOptionPane.showMessageDialog(this,
                        "Новые пароли не совпадают",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            AuthService authService = AuthService.getInstance();

            if (authService.changePassword(oldPass, newPass)) {
                JOptionPane.showMessageDialog(this,
                        "Пароль успешно изменен",
                        "Успех",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Неверный старый пароль",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
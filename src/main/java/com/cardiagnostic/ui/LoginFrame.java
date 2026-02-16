package com.cardiagnostic.ui;

import com.cardiagnostic.service.AuthService;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton, registerButton;
    private final Runnable onSuccess;

    public LoginFrame(Runnable onSuccess) {
        this.onSuccess = onSuccess;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Вход в систему - Car Diagnostic Assistant");
        setSize(400, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // Устанавливаем иконку
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/icon.png"));
            setIconImage(icon.getImage());
        } catch (Exception e) {
            // Иконка не найдена
        }

        // Основная панель
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(new Color(245, 245, 245));

        // Заголовок
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(245, 245, 245));

        JLabel titleLabel = new JLabel("🚗 Car Diagnostic Assistant");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setForeground(new Color(41, 128, 185));

        JLabel subtitleLabel = new JLabel("Система диагностики автомобилей");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        subtitleLabel.setForeground(Color.GRAY);

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);

        // Форма входа
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 10, 5);

        // Имя пользователя
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel userLabel = new JLabel("Имя пользователя:");
        userLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        formPanel.add(userLabel, gbc);

        gbc.gridx = 1; gbc.gridwidth = 2; gbc.weightx = 1.0;
        usernameField = new JTextField(15);
        usernameField.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(usernameField, gbc);

        // Пароль
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1; gbc.weightx = 0;
        JLabel passLabel = new JLabel("Пароль:");
        passLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        formPanel.add(passLabel, gbc);

        gbc.gridx = 1; gbc.gridwidth = 2; gbc.weightx = 1.0;
        passwordField = new JPasswordField(15);
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(passwordField, gbc);

        // Кнопки
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 3;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 5, 5, 5);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(Color.WHITE);

        loginButton = createStyledButton("Войти", new Color(46, 204, 113));
        loginButton.addActionListener(e -> performLogin());

        registerButton = createStyledButton("Регистрация", new Color(52, 152, 219));
        registerButton.addActionListener(e -> showRegistration());

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        formPanel.add(buttonPanel, gbc);

        // Добавляем обработку нажатия Enter
        usernameField.addActionListener(e -> passwordField.requestFocus());
        passwordField.addActionListener(e -> performLogin());

        // Добавляем компоненты
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);

        add(mainPanel);

        // Устанавливаем фокус
        SwingUtilities.invokeLater(() -> usernameField.requestFocus());
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 40));

        // Эффект при наведении
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });

        return button;
    }

    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Заполните все поля",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        AuthService authService = AuthService.getInstance();

        if (authService.login(username, password)) {
            JOptionPane.showMessageDialog(this,
                    "Добро пожаловать, " + authService.getCurrentUser().getFullName() + "!",
                    "Успешный вход",
                    JOptionPane.INFORMATION_MESSAGE);

            dispose();
            onSuccess.run();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Неверное имя пользователя или пароль",
                    "Ошибка входа",
                    JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            passwordField.requestFocus();
        }
    }

    private void showRegistration() {
        new RegistrationFrame(() -> {
            // После успешной регистрации
            JOptionPane.showMessageDialog(this,
                    "Регистрация успешна! Теперь войдите в систему.",
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);
        }).setVisible(true);
    }
}
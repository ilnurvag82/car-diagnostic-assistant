package com.cardiagnostic.ui;

import com.cardiagnostic.service.AuthService;
import javax.swing.*;
import java.awt.*;

public class RegistrationFrame extends JFrame {
    private JTextField usernameField, emailField, fullNameField;
    private JPasswordField passwordField, confirmPasswordField;
    private JButton registerButton;

    public RegistrationFrame(Runnable onSuccess) {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Регистрация - Car Diagnostic Assistant");
        setSize(450, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        // Основная панель
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Заголовок
        JLabel titleLabel = new JLabel("📝 Регистрация нового пользователя");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setForeground(new Color(41, 128, 185));

        // Форма регистрации
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Заполните форму"),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 10, 5);

        // Полное имя
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Полное имя:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        fullNameField = new JTextField(20);
        formPanel.add(fullNameField, gbc);

        // Email
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        emailField = new JTextField(20);
        formPanel.add(emailField, gbc);

        // Имя пользователя
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Имя пользователя:"), gbc);
        gbc.gridx = 1;
        usernameField = new JTextField(20);
        formPanel.add(usernameField, gbc);

        // Пароль
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Пароль:"), gbc);
        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        formPanel.add(passwordField, gbc);

        // Подтверждение пароля
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Подтвердите пароль:"), gbc);
        gbc.gridx = 1;
        confirmPasswordField = new JPasswordField(20);
        formPanel.add(confirmPasswordField, gbc);

        // Требования к паролю
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        JLabel passwordHint = new JLabel("<html><div style='font-size: 11px; color: #7f8c8d;'>"
                + "Пароль должен содержать минимум 6 символов</div></html>");
        formPanel.add(passwordHint, gbc);

        // Кнопки
        gbc.gridy = 6; gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 5, 5, 5);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));

        registerButton = new JButton("Зарегистрироваться");
        registerButton.setBackground(new Color(46, 204, 113));
        registerButton.setForeground(Color.WHITE);
        registerButton.setFont(new Font("Arial", Font.BOLD, 14));
        registerButton.addActionListener(e -> performRegistration());

        JButton cancelButton = new JButton("Отмена");
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(registerButton);
        buttonPanel.add(cancelButton);

        formPanel.add(buttonPanel, gbc);

        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);

        add(mainPanel);

        // Устанавливаем фокус
        SwingUtilities.invokeLater(() -> fullNameField.requestFocus());
    }

    private void performRegistration() {
        // Получаем данные
        String fullName = fullNameField.getText().trim();
        String email = emailField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        // Валидация
        StringBuilder errors = new StringBuilder();

        if (fullName.isEmpty()) {
            errors.append("• Введите полное имя\n");
        }

        if (email.isEmpty() || !email.contains("@")) {
            errors.append("• Введите корректный email\n");
        }

        if (username.isEmpty() || username.length() < 3) {
            errors.append("• Имя пользователя должно быть не менее 3 символов\n");
        }

        if (password.length() < 6) {
            errors.append("• Пароль должен быть не менее 6 символов\n");
        }

        if (!password.equals(confirmPassword)) {
            errors.append("• Пароли не совпадают\n");
        }

        if (errors.length() > 0) {
            JOptionPane.showMessageDialog(this,
                    "Исправьте следующие ошибки:\n\n" + errors.toString(),
                    "Ошибка ввода",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Регистрируем пользователя
        AuthService authService = AuthService.getInstance();

        if (authService.register(username, email, fullName, password)) {
            JOptionPane.showMessageDialog(this,
                    "Регистрация успешно завершена!\n\n"
                            + "Теперь вы можете войти в систему\n"
                            + "с вашими учетными данными.",
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);

            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Не удалось зарегистрировать пользователя.\n"
                            + "Возможно, имя пользователя или email уже заняты.",
                    "Ошибка регистрации",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
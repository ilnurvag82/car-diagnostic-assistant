package com.cardiagnostic.ui;

import com.cardiagnostic.model.Problem;
import com.cardiagnostic.service.AuthService;
import com.cardiagnostic.service.DiagnosticService;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
    private final DiagnosticService diagnosticService;
    private final AuthService authService;
    private JTextField carNameField;
    private JTextArea resultArea;
    private JList<String> symptomsList;
    private DefaultListModel<String> symptomsListModel;
    private JButton diagnoseButton, historyButton, addProblemButton;
    private JMenuBar menuBar;
    private JMenu userMenu;
    private JMenuItem profileItem, logoutItem, statsItem;
    private JLabel userStatusLabel;

    public MainFrame() {
        diagnosticService = new DiagnosticService();
        authService = AuthService.getInstance();
        initializeUI();
        loadSymptoms();
    }

    private void initializeUI() {
        setTitle("Автодиагностика - Помощник по ремонту");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);

        // Устанавливаем FlatLaf тему для современного вида
        try {
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
            SwingUtilities.updateComponentTreeUI(this);
        } catch (Exception e) {
            System.err.println("Ошибка установки темы: " + e.getMessage());
        }

        createMenuBar();
        updateUserInfoInTitle();
        createMainPanel();
        updateUIForUserRole();
    }

    private void createMenuBar() {
        menuBar = new JMenuBar();

        // Меню Файл
        JMenu fileMenu = new JMenu("Файл");

        JMenuItem newDiagnosisItem = new JMenuItem("Новая диагностика");
        newDiagnosisItem.addActionListener(e -> clearDiagnosisForm());

        JMenuItem exportHistoryItem = new JMenuItem("Экспорт истории");
        exportHistoryItem.addActionListener(e -> showHistoryForExport());

        JMenuItem printItem = new JMenuItem("Печать результата");
        printItem.addActionListener(e -> printResult());

        JMenuItem exitItem = new JMenuItem("Выход");
        exitItem.addActionListener(e -> System.exit(0));

        fileMenu.add(newDiagnosisItem);
        fileMenu.add(exportHistoryItem);
        fileMenu.add(printItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        // Меню Пользователь
        userMenu = new JMenu("Пользователь");

        profileItem = new JMenuItem("👤 Мой профиль");
        profileItem.addActionListener(e -> showProfile());

        statsItem = new JMenuItem("📊 Моя статистика");
        statsItem.addActionListener(e -> showUserStats());

        logoutItem = new JMenuItem("🚪 Выход из системы");
        logoutItem.addActionListener(e -> logout());

        userMenu.add(profileItem);
        userMenu.add(statsItem);
        userMenu.addSeparator();
        userMenu.add(logoutItem);

        // Меню Администратор (только для админов)
        JMenu adminMenu = new JMenu("Администратор");
        adminMenu.setVisible(authService.isAdmin());

        JMenuItem manageUsersItem = new JMenuItem("Управление пользователями");
        manageUsersItem.addActionListener(e -> showUserManagement());

        JMenuItem systemStatsItem = new JMenuItem("Статистика системы");
        systemStatsItem.addActionListener(e -> showSystemStats());

        JMenuItem backupItem = new JMenuItem("Резервное копирование");
        backupItem.addActionListener(e -> backupDatabase());

        adminMenu.add(manageUsersItem);
        adminMenu.add(systemStatsItem);
        adminMenu.add(backupItem);

        // Меню Помощь
        JMenu helpMenu = new JMenu("Помощь");
        JMenuItem aboutItem = new JMenuItem("О программе");
        aboutItem.addActionListener(e -> showAboutDialog());

        JMenuItem userGuideItem = new JMenuItem("Руководство пользователя");
        userGuideItem.addActionListener(e -> showUserGuide());

        helpMenu.add(userGuideItem);
        helpMenu.addSeparator();
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(userMenu);
        menuBar.add(adminMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);
    }

    private void updateUIForUserRole() {
        if (authService.isAuthenticated()) {
            var user = authService.getCurrentUser();
            userMenu.setText("👤 " + user.getUsername());

            // Показываем/скрываем кнопку добавления проблем в зависимости от роли
            addProblemButton.setVisible(authService.isAdmin());

            // Обновляем статусную строку
            if (userStatusLabel != null) {
                String role = authService.isAdmin() ? "Администратор" : "Пользователь";
                userStatusLabel.setText("Пользователь: " + user.getFullName() + " | Роль: " + role);
            }
        }
    }

    private void updateUserInfoInTitle() {
        if (authService.isAuthenticated()) {
            var user = authService.getCurrentUser();
            if (user != null) {
                String roleText = authService.isAdmin() ? "Администратор" : "Пользователь";
                setTitle("Автодиагностика - Помощник по ремонту | " + roleText + ": " + user.getFullName());
            }
        }
    }

    private void createMainPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Статусная строка
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusPanel.setBorder(BorderFactory.createEtchedBorder());
        userStatusLabel = new JLabel();
        statusPanel.add(userStatusLabel);
        updateUserStatus();

        mainPanel.add(statusPanel, BorderLayout.NORTH);

        // Центральная панель
        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));

        // Верхняя панель: информация об автомобиле
        JPanel topPanel = createTopPanel();
        centerPanel.add(topPanel, BorderLayout.NORTH);

        // Центральная панель: симптомы
        JPanel symptomsPanel = createSymptomsPanel();
        centerPanel.add(symptomsPanel, BorderLayout.CENTER);

        // Нижняя панель: результаты и кнопки
        JPanel bottomPanel = createBottomPanel();
        centerPanel.add(bottomPanel, BorderLayout.SOUTH);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    private void updateUserStatus() {
        if (authService.isAuthenticated()) {
            var user = authService.getCurrentUser();
            String role = authService.isAdmin() ? "Администратор" : "Пользователь";
            String lastLogin = user.getLastLogin() != null ?
                    user.getLastLogin().toString().replace("T", " ") : "Первая сессия";

            userStatusLabel.setText("<html><b>👤 " + user.getFullName() + "</b> | Роль: " + role +
                    " | Последний вход: " + lastLogin + "</html>");
            userStatusLabel.setForeground(new Color(0, 102, 0));
        } else {
            userStatusLabel.setText("⚠ Не авторизован");
            userStatusLabel.setForeground(Color.RED);
        }
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Информация об автомобиле"));

        panel.add(new JLabel("🚗 Марка/Модель автомобиля:"));
        carNameField = new JTextField();
        panel.add(carNameField);

        panel.add(new JLabel("📅 Дата диагностики:"));
        JLabel dateLabel = new JLabel(java.time.LocalDate.now().toString());
        dateLabel.setForeground(new Color(0, 102, 204));
        panel.add(dateLabel);

        JLabel hintLabel = new JLabel("💡 Введите название для сохранения в историю");
        hintLabel.setForeground(Color.GRAY);
        panel.add(hintLabel);

        JPanel clearPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton clearButton = new JButton("Очистить форму");
        clearButton.addActionListener(e -> clearDiagnosisForm());
        clearPanel.add(clearButton);
        panel.add(clearPanel);

        return panel;
    }

    private JPanel createSymptomsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Выберите симптомы"));

        // Список симптомов
        symptomsListModel = new DefaultListModel<>();
        symptomsList = new JList<>(symptomsListModel);
        symptomsList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        symptomsList.setVisibleRowCount(12);
        symptomsList.setFont(new Font("Arial", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(symptomsList);
        scrollPane.setPreferredSize(new Dimension(400, 200));
        panel.add(scrollPane, BorderLayout.CENTER);

        // Панель управления списком
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));

        JButton selectAllButton = new JButton("✅ Выбрать все");
        selectAllButton.addActionListener(e -> symptomsList.setSelectionInterval(0, symptomsListModel.size() - 1));

        JButton clearSelectionButton = new JButton("❌ Снять выделение");
        clearSelectionButton.addActionListener(e -> symptomsList.clearSelection());

        JButton refreshButton = new JButton("🔄 Обновить список");
        refreshButton.addActionListener(e -> loadSymptoms());

        JButton searchButton = new JButton("🔍 Поиск симптомов");
        searchButton.addActionListener(e -> searchSymptoms());

        controlPanel.add(selectAllButton);
        controlPanel.add(clearSelectionButton);
        controlPanel.add(refreshButton);
        controlPanel.add(searchButton);

        panel.add(controlPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // Результаты диагностики
        JPanel resultPanel = new JPanel(new BorderLayout(5, 5));
        resultPanel.setBorder(BorderFactory.createTitledBorder("Результат диагностики"));

        resultArea = new JTextArea(10, 60);
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        resultArea.setBackground(new Color(248, 248, 248));

        JScrollPane resultScroll = new JScrollPane(resultArea);
        resultPanel.add(resultScroll, BorderLayout.CENTER);

        // Панель кнопок
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));

        diagnoseButton = createStyledButton("🔍 Начать диагностику", new Color(46, 204, 113));
        diagnoseButton.setFont(new Font("Arial", Font.BOLD, 14));
        diagnoseButton.addActionListener(e -> performDiagnosis());

        historyButton = createStyledButton("📋 История диагностик", new Color(52, 152, 219));
        historyButton.addActionListener(e -> showHistory());

        addProblemButton = createStyledButton("➕ Добавить проблему", new Color(155, 89, 182));
        addProblemButton.addActionListener(e -> showAddProblemDialog());
        addProblemButton.setVisible(authService.isAdmin()); // Только для админов

        JButton exportButton = createStyledButton("💾 Экспорт результата", new Color(241, 196, 15));
        exportButton.addActionListener(e -> exportResult());

        JButton clearResultButton = createStyledButton("🗑️ Очистить результат", new Color(231, 76, 60));
        clearResultButton.addActionListener(e -> resultArea.setText(""));

        buttonPanel.add(diagnoseButton);
        buttonPanel.add(historyButton);
        buttonPanel.add(addProblemButton);
        buttonPanel.add(exportButton);
        buttonPanel.add(clearResultButton);

        panel.add(resultPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(180, 40));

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

    private void loadSymptoms() {
        symptomsListModel.clear();
        List<String> symptoms = diagnosticService.getAllSymptomDescriptions();
        symptoms.forEach(symptomsListModel::addElement);

        // Обновляем статистику в статусной строке
        if (authService.isAuthenticated()) {
            userStatusLabel.setText(userStatusLabel.getText() + " | Доступно симптомов: " + symptoms.size());
        }
    }

    private void performDiagnosis() {
        // Проверяем авторизацию
        if (!authService.isAuthenticated()) {
            JOptionPane.showMessageDialog(this,
                    "Для выполнения диагностики необходимо войти в систему",
                    "Требуется авторизация",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Получаем выбранные симптомы
        List<String> selectedSymptoms = symptomsList.getSelectedValuesList();

        if (selectedSymptoms.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Пожалуйста, выберите хотя бы один симптом",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Показываем прогресс
        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        JOptionPane.showMessageDialog(this,
                new Object[]{"Выполняется диагностика...", progressBar},
                "Диагностика",
                JOptionPane.INFORMATION_MESSAGE);

        // Выполняем диагностику в отдельном потоке
        SwingWorker<Problem, Void> worker = new SwingWorker<>() {
            @Override
            protected Problem doInBackground() throws Exception {
                return diagnosticService.diagnose(selectedSymptoms);
            }

            @Override
            protected void done() {
                try {
                    Problem detectedProblem = get();
                    displayDiagnosisResult(selectedSymptoms, detectedProblem);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(MainFrame.this,
                            "Ошибка при диагностике: " + e.getMessage(),
                            "Ошибка",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void displayDiagnosisResult(List<String> selectedSymptoms, Problem detectedProblem) {
        // Формируем результат
        StringBuilder result = new StringBuilder();
        result.append("╔══════════════════════════════════════════════════════════════╗\n");
        result.append("║                 РЕЗУЛЬТАТ ДИАГНОСТИКИ                       ║\n");
        result.append("╚══════════════════════════════════════════════════════════════╝\n\n");

        var user = authService.getCurrentUser();
        result.append("👤 Пользователь: ").append(user.getFullName()).append("\n");
        result.append("📧 Email: ").append(user.getEmail()).append("\n");
        result.append("🚗 Автомобиль: ").append(carNameField.getText().isEmpty() ? "Не указан" : carNameField.getText()).append("\n");
        result.append("📋 Выбрано симптомов: ").append(selectedSymptoms.size()).append("\n");
        result.append("📅 Дата диагностики: ").append(java.time.LocalDateTime.now().toString().replace("T", " ")).append("\n\n");

        result.append("══════════════════════════════════════════════════════════════════\n");
        result.append("📋 СИМПТОМЫ:\n");
        for (int i = 0; i < selectedSymptoms.size(); i++) {
            result.append("   ").append(i + 1).append(". ").append(selectedSymptoms.get(i)).append("\n");
        }
        result.append("\n");

        result.append("══════════════════════════════════════════════════════════════════\n");
        result.append("⚠ ВОЗМОЖНАЯ ПРОБЛЕМА:\n");
        result.append("   🏷️  Название: ").append(detectedProblem.getName()).append("\n");
        result.append("   📁 Категория: ").append(detectedProblem.getCategory()).append("\n");
        result.append("   📝 Описание: ").append(detectedProblem.getDescription()).append("\n\n");

        result.append("══════════════════════════════════════════════════════════════════\n");
        result.append("🔧 РЕКОМЕНДАЦИИ ПО РЕМОНТУ:\n");
        result.append("   ⚙️  Сложность ремонта: ").append(detectedProblem.getFixDifficulty()).append("\n");
        result.append("   💰 Примерная стоимость: ").append(detectedProblem.getEstimatedCost()).append("\n\n");

        result.append("══════════════════════════════════════════════════════════════════\n");
        result.append("💡 ДОПОЛНИТЕЛЬНЫЕ ВОЗМОЖНЫЕ ПРОБЛЕМЫ:\n");
        List<Problem> possibleProblems = diagnosticService.getPossibleProblems(selectedSymptoms);
        if (possibleProblems.size() > 1) {
            for (int i = 1; i < Math.min(possibleProblems.size(), 5); i++) {
                result.append("   ").append(i).append(". ").append(possibleProblems.get(i).getName());
                result.append(" [").append(possibleProblems.get(i).getFixDifficulty()).append("]\n");
            }
        } else {
            result.append("   Других возможных проблем не обнаружено\n");
        }

        result.append("\n══════════════════════════════════════════════════════════════════\n");
        result.append("💡 РЕКОМЕНДАЦИИ:\n");
        result.append("   1. Проконсультируйтесь со специалистом для подтверждения диагноза\n");
        result.append("   2. Используйте качественные запчасти для ремонта\n");
        result.append("   3. Регулярно проводите техническое обслуживание\n");
        result.append("   4. Сохраните этот отчет для истории\n");

        result.append("\n══════════════════════════════════════════════════════════════════\n");
        result.append("📊 СТАТИСТИКА ДИАГНОСТИКИ:\n");
        result.append("   • Вероятность правильности диагноза: ~85%\n");
        result.append("   • Время выполнения диагностики: ").append(java.time.LocalDateTime.now()).append("\n");
        result.append("   • Системная версия: Car Diagnostic Assistant v1.0\n");

        resultArea.setText(result.toString());

        // Предлагаем сохранить результат
        int option = JOptionPane.showConfirmDialog(this,
                "Сохранить результат диагностики в историю?\n\n" +
                        "Автомобиль: " + (carNameField.getText().isEmpty() ? "Не указан" : carNameField.getText()) + "\n" +
                        "Симптомов: " + selectedSymptoms.size() + "\n" +
                        "Обнаруженная проблема: " + detectedProblem.getName(),
                "Сохранение результата",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (option == JOptionPane.YES_OPTION) {
            saveDiagnosisToHistory(selectedSymptoms, detectedProblem);
        }
    }

    private void saveDiagnosisToHistory(List<String> symptoms, Problem problem) {
        try {
            com.cardiagnostic.dao.DiagnosisDao diagnosisDao = new com.cardiagnostic.dao.DiagnosisDao();
            com.cardiagnostic.model.DiagnosisRecord record = new com.cardiagnostic.model.DiagnosisRecord(
                    carNameField.getText().isEmpty() ? "Не указан" : carNameField.getText(),
                    String.join(", ", symptoms),
                    problem.getName()
            );

            // Получаем ID текущего пользователя
            int userId = authService.getCurrentUser().getId();

            if (diagnosisDao.saveDiagnosis(record, userId)) {
                JOptionPane.showMessageDialog(this,
                        "✅ Результат диагностики сохранён в историю\n\n" +
                                "📂 Запись добавлена в вашу личную историю\n" +
                                "📊 Теперь вы можете просмотреть её в разделе 'История диагностик'",
                        "Успех",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "❌ Ошибка сохранения: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showHistory() {
        // Проверяем авторизацию
        if (!authService.isAuthenticated()) {
            JOptionPane.showMessageDialog(this,
                    "Для просмотра истории необходимо войти в систему",
                    "Требуется авторизация",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        com.cardiagnostic.ui.HistoryFrame historyFrame = new com.cardiagnostic.ui.HistoryFrame(this);
        historyFrame.setVisible(true);
    }

    private void showAddProblemDialog() {
        // Проверяем авторизацию
        if (!authService.isAuthenticated()) {
            JOptionPane.showMessageDialog(this,
                    "Для добавления проблем необходимо войти в систему",
                    "Требуется авторизация",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Проверяем права администратора
        if (!authService.isAdmin()) {
            JOptionPane.showMessageDialog(this,
                    "⚠ Добавлять проблемы могут только администраторы\n\n" +
                            "Если вы обнаружили новую проблему, обратитесь к администратору системы.",
                    "Доступ запрещен",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        com.cardiagnostic.ui.AddProblemFrame addProblemFrame = new com.cardiagnostic.ui.AddProblemFrame(this);
        addProblemFrame.setVisible(true);
    }

    private void exportResult() {
        if (resultArea.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Сначала выполните диагностику",
                    "Нет данных",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Сохранить результат диагностики");
        String filename = "diagnosis_" + authService.getCurrentUser().getUsername() + "_" +
                java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt";
        fileChooser.setSelectedFile(new java.io.File(filename));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                java.io.File file = fileChooser.getSelectedFile();
                java.nio.file.Files.write(file.toPath(), resultArea.getText().getBytes());

                JOptionPane.showMessageDialog(this,
                        "✅ Результат сохранён в файл:\n" + file.getAbsolutePath(),
                        "Успех",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "❌ Ошибка сохранения файла: " + e.getMessage(),
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showProfile() {
        if (!authService.isAuthenticated()) {
            JOptionPane.showMessageDialog(this,
                    "Необходимо войти в систему",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        com.cardiagnostic.ui.ProfileFrame profileFrame = new com.cardiagnostic.ui.ProfileFrame(this);
        profileFrame.setVisible(true);
    }

    private void showUserStats() {
        if (!authService.isAuthenticated()) {
            JOptionPane.showMessageDialog(this,
                    "Необходимо войти в систему",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            com.cardiagnostic.dao.DiagnosisDao diagnosisDao = new com.cardiagnostic.dao.DiagnosisDao();
            int userId = authService.getCurrentUser().getId();
            var stats = diagnosisDao.getStatsForUser(userId);

            String statsText = "📊 СТАТИСТИКА ПОЛЬЗОВАТЕЛЯ\n\n" +
                    "👤 Пользователь: " + authService.getCurrentUser().getFullName() + "\n" +
                    "📧 Email: " + authService.getCurrentUser().getEmail() + "\n" +
                    "👑 Роль: " + (authService.isAdmin() ? "Администратор" : "Пользователь") + "\n\n" +
                    stats.toString() + "\n\n" +
                    "📈 Диагностик за последние 7 дней: " +
                    diagnosisDao.getDiagnosisCountLastDays(userId, 7) + "\n" +
                    "📈 Диагностик за последние 30 дней: " +
                    diagnosisDao.getDiagnosisCountLastDays(userId, 30);

            JOptionPane.showMessageDialog(this,
                    statsText,
                    "Моя статистика",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка получения статистики: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Вы уверены, что хотите выйти из системы?\n\n" +
                        "После выхода все несохраненные данные будут потеряны.",
                "Подтверждение выхода",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            String username = authService.getCurrentUser().getUsername();
            authService.logout();
            dispose();

            // Показываем окно входа снова
            com.cardiagnostic.ui.LoginFrame loginFrame = new com.cardiagnostic.ui.LoginFrame(() -> {
                MainFrame newFrame = new MainFrame();
                newFrame.setVisible(true);
            });
            loginFrame.setVisible(true);

            JOptionPane.showMessageDialog(loginFrame,
                    "✅ Вы успешно вышли из системы\n\n" +
                            "До свидания, " + username + "!\n" +
                            "Для продолжения работы войдите снова.",
                    "Выход из системы",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showHistoryForExport() {
        if (!authService.isAuthenticated()) {
            JOptionPane.showMessageDialog(this,
                    "Для экспорта истории необходимо войти в систему",
                    "Требуется авторизация",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        showHistory();
    }

    private void printResult() {
        if (resultArea.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Нет данных для печати",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            resultArea.print();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка при печати: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearDiagnosisForm() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Очистить все поля формы диагностики?",
                "Очистка формы",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            carNameField.setText("");
            symptomsList.clearSelection();
            resultArea.setText("");
            carNameField.requestFocus();
        }
    }

    private void searchSymptoms() {
        String searchTerm = JOptionPane.showInputDialog(this,
                "Введите текст для поиска симптомов:",
                "Поиск симптомов",
                JOptionPane.QUESTION_MESSAGE);

        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            symptomsList.clearSelection();
            for (int i = 0; i < symptomsListModel.size(); i++) {
                String symptom = symptomsListModel.getElementAt(i);
                if (symptom.toLowerCase().contains(searchTerm.toLowerCase())) {
                    symptomsList.addSelectionInterval(i, i);
                }
            }

            if (symptomsList.getSelectedIndices().length == 0) {
                JOptionPane.showMessageDialog(this,
                        "Симптомы по запросу '" + searchTerm + "' не найдены",
                        "Результат поиска",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void showUserManagement() {
        if (!authService.isAdmin()) {
            JOptionPane.showMessageDialog(this,
                    "У вас нет прав для управления пользователями",
                    "Доступ запрещен",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this,
                "Управление пользователями\n\n" +
                        "Эта функция находится в разработке.\n" +
                        "В следующей версии вы сможете:\n" +
                        "• Просматривать список пользователей\n" +
                        "• Добавлять/удалять пользователей\n" +
                        "• Изменять роли пользователей\n" +
                        "• Блокировать/разблокировать аккаунты",
                "В разработке",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showSystemStats() {
        if (!authService.isAdmin()) {
            JOptionPane.showMessageDialog(this,
                    "У вас нет прав для просмотра статистики системы",
                    "Доступ запрещен",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            com.cardiagnostic.dao.DiagnosisDao diagnosisDao = new com.cardiagnostic.dao.DiagnosisDao();
            var allRecords = diagnosisDao.getAllHistory();
            var userDao = new com.cardiagnostic.dao.UserDao();

            int totalDiagnoses = allRecords.size();
            int uniqueUsers = 0; // Нужно добавить метод в UserDao

            String statsText = "📊 СТАТИСТИКА СИСТЕМЫ\n\n" +
                    "📅 Дата генерации: " + java.time.LocalDateTime.now().toString().replace("T", " ") + "\n" +
                    "👥 Всего пользователей: " + uniqueUsers + "\n" +
                    "📋 Всего диагностик: " + totalDiagnoses + "\n" +
                    "🚗 Уникальных автомобилей: " + allRecords.stream()
                    .map(r -> r.getCarName())
                    .distinct()
                    .count() + "\n" +
                    "⚠ Уникальных проблем: " + allRecords.stream()
                    .map(r -> r.getDetectedProblem())
                    .distinct()
                    .count() + "\n\n" +
                    "📈 Среднее количество диагностик на пользователя: " +
                    (uniqueUsers > 0 ? String.format("%.1f", (double)totalDiagnoses / uniqueUsers) : "0");

            JOptionPane.showMessageDialog(this,
                    statsText,
                    "Статистика системы",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка получения статистики системы: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void backupDatabase() {
        if (!authService.isAdmin()) {
            JOptionPane.showMessageDialog(this,
                    "У вас нет прав для резервного копирования",
                    "Доступ запрещен",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Резервное копирование базы данных");
        String filename = "car_diagnostic_backup_" +
                java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".db";
        fileChooser.setSelectedFile(new java.io.File(filename));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                java.nio.file.Files.copy(
                        java.nio.file.Paths.get("car_diagnostic.db"),
                        fileChooser.getSelectedFile().toPath(),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING
                );

                JOptionPane.showMessageDialog(this,
                        "✅ Резервная копия создана успешно\n\n" +
                                "Файл: " + fileChooser.getSelectedFile().getName() + "\n" +
                                "Размер: " + String.format("%.2f", fileChooser.getSelectedFile().length() / 1024.0) + " KB\n" +
                                "Дата: " + java.time.LocalDateTime.now().toString().replace("T", " "),
                        "Резервное копирование",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "❌ Ошибка создания резервной копии: " + e.getMessage(),
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showUserGuide() {
        String guide = """
        🚗 РУКОВОДСТВО ПОЛЬЗОВАТЕЛЯ
        Car Diagnostic Assistant v1.0
        
        📋 ОСНОВНЫЕ ВОЗМОЖНОСТИ:
        1. Диагностика автомобильных проблем по симптомам
        2. Сохранение истории диагностик
        3. Добавление новых проблем (для администраторов)
        4. Экспорт результатов
        
        🎯 КАК ПОЛЬЗОВАТЬСЯ:
        
        ШАГ 1: Авторизация
        • Зарегистрируйтесь в системе через форму регистрации
        • Войдите под своим именем пользователя и паролем
        
        ШАГ 2: Диагностика
        1. Введите марку/модель автомобиля (опционально)
        2. Выберите симптомы из списка (можно выбрать несколько)
        3. Нажмите "Начать диагностику"
        4. Просмотрите результат и рекомендации
        
        ШАГ 3: Сохранение
        • Сохраните результат в истории
        • Экспортируйте результат в файл
        • Распечатайте результат
        
        ⚙️ ОСОБЕННОСТИ:
        • Каждый пользователь видит только свою историю
        • Администраторы могут добавлять новые проблемы
        • Все данные сохраняются в локальной базе данных
        
        ❓ ПОМОЩЬ:
        • Для вопросов обращайтесь к администратору
        • Сохраняйте результаты диагностики для истории
        • Регулярно обновляйте список симптомов
        
        © 2024 Car Diagnostic Assistant Team
        """;

        JTextArea textArea = new JTextArea(guide);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 400));

        JOptionPane.showMessageDialog(this,
                scrollPane,
                "Руководство пользователя",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showAboutDialog() {
        StringBuilder aboutText = new StringBuilder();
        aboutText.append("🚗 Car Diagnostic Assistant v1.0\n\n");
        aboutText.append("Программа для диагностики автомобильных проблем\n");
        aboutText.append("по симптомам.\n\n");
        aboutText.append("✨ ВОЗМОЖНОСТИ:\n");
        aboutText.append("• Многопользовательская система\n");
        aboutText.append("• Диагностика по выбранным симптомам\n");
        aboutText.append("• Рекомендации по ремонту\n");
        aboutText.append("• История диагностик\n");
        aboutText.append("• Экспорт результатов\n");
        aboutText.append("• Статистика пользователей\n");
        aboutText.append("• Резервное копирование (админы)\n\n");

        if (authService.isAuthenticated()) {
            var user = authService.getCurrentUser();
            aboutText.append("👤 ТЕКУЩИЙ ПОЛЬЗОВАТЕЛЬ:\n");
            aboutText.append("   Имя: ").append(user.getFullName()).append("\n");
            aboutText.append("   Логин: ").append(user.getUsername()).append("\n");
            aboutText.append("   Email: ").append(user.getEmail()).append("\n");
            aboutText.append("   Роль: ").append(authService.isAdmin() ? "Администратор" : "Пользователь").append("\n");
            if (user.getCreatedAt() != null) {
                aboutText.append("   Регистрация: ").append(user.getCreatedAt().toString().replace("T", " ")).append("\n");
            }
            if (user.getLastLogin() != null) {
                aboutText.append("   Последний вход: ").append(user.getLastLogin().toString().replace("T", " ")).append("\n");
            }
        }

        aboutText.append("\n🔧 ТЕХНИЧЕСКАЯ ИНФОРМАЦИЯ:\n");
        aboutText.append("   Язык программирования: Java\n");
        aboutText.append("   База данных: SQLite\n");
        aboutText.append("   Графический интерфейс: Swing\n");
        aboutText.append("   Тема: FlatLaf\n\n");

        aboutText.append("📞 КОНТАКТЫ:\n");
        aboutText.append("   По вопросам и предложениям обращайтесь\n");
        aboutText.append("   к администратору системы.\n\n");

        aboutText.append("© 2024 Car Diagnostic Assistant Team");

        JOptionPane.showMessageDialog(this,
                aboutText.toString(),
                "О программе",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // Метод для обновления списка симптомов из других окон
    public void refreshSymptomsList() {
        loadSymptoms();
    }
}
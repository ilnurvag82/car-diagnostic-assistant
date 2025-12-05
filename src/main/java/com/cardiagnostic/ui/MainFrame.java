package com.cardiagnostic.ui;

import com.cardiagnostic.model.Problem;
import com.cardiagnostic.service.DiagnosticService;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
    private final DiagnosticService diagnosticService;
    private JTextField carNameField;
    private JTextArea resultArea;
    private JList<String> symptomsList;
    private DefaultListModel<String> symptomsListModel;
    private JButton diagnoseButton, historyButton, addProblemButton;

    public MainFrame() {
        diagnosticService = new DiagnosticService();
        initializeUI();
        loadSymptoms();
    }

    private void initializeUI() {
        setTitle("Автодиагностика - Помощник по ремонту");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        // Устанавливаем FlatLaf тему для современного вида
        try {
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
            SwingUtilities.updateComponentTreeUI(this);
        } catch (Exception e) {
            System.err.println("Ошибка установки темы: " + e.getMessage());
        }

        createMenuBar();
        createMainPanel();
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("Файл");
        JMenuItem exitItem = new JMenuItem("Выход");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);

        JMenu helpMenu = new JMenu("Помощь");
        JMenuItem aboutItem = new JMenuItem("О программе");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);
    }

    private void createMainPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Верхняя панель: информация об автомобиле
        JPanel topPanel = createTopPanel();
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Центральная панель: симптомы
        JPanel centerPanel = createCenterPanel();
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Нижняя панель: результаты и кнопки
        JPanel bottomPanel = createBottomPanel();
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Информация об автомобиле"));

        panel.add(new JLabel("Марка/Модель автомобиля:"));
        carNameField = new JTextField();
        panel.add(carNameField);

        panel.add(new JLabel("Подсказка: Введите название для сохранения в историю"));
        JButton clearButton = new JButton("Очистить");
        clearButton.addActionListener(e -> carNameField.setText(""));
        panel.add(clearButton);

        return panel;
    }

    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Выберите симптомы"));

        // Список симптомов
        symptomsListModel = new DefaultListModel<>();
        symptomsList = new JList<>(symptomsListModel);
        symptomsList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        symptomsList.setVisibleRowCount(15);

        JScrollPane scrollPane = new JScrollPane(symptomsList);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Панель управления списком
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton selectAllButton = new JButton("Выбрать все");
        selectAllButton.addActionListener(e -> symptomsList.setSelectionInterval(0, symptomsListModel.size() - 1));

        JButton clearSelectionButton = new JButton("Снять выделение");
        clearSelectionButton.addActionListener(e -> symptomsList.clearSelection());

        JButton refreshButton = new JButton("Обновить список");
        refreshButton.addActionListener(e -> loadSymptoms());

        controlPanel.add(selectAllButton);
        controlPanel.add(clearSelectionButton);
        controlPanel.add(refreshButton);

        panel.add(controlPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // Результаты диагностики
        JPanel resultPanel = new JPanel(new BorderLayout(5, 5));
        resultPanel.setBorder(BorderFactory.createTitledBorder("Результат диагностики"));

        resultArea = new JTextArea(8, 50);
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane resultScroll = new JScrollPane(resultArea);
        resultPanel.add(resultScroll, BorderLayout.CENTER);

        // Панель кнопок
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        diagnoseButton = new JButton("Начать диагностику");
        diagnoseButton.setFont(new Font("Arial", Font.BOLD, 14));
        diagnoseButton.addActionListener(e -> performDiagnosis());

        historyButton = new JButton("История диагностик");
        historyButton.addActionListener(e -> showHistory());

        addProblemButton = new JButton("Добавить проблему");
        addProblemButton.addActionListener(e -> showAddProblemDialog());

        JButton exportButton = new JButton("Экспорт результата");
        exportButton.addActionListener(e -> exportResult());

        buttonPanel.add(diagnoseButton);
        buttonPanel.add(historyButton);
        buttonPanel.add(addProblemButton);
        buttonPanel.add(exportButton);

        panel.add(resultPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadSymptoms() {
        symptomsListModel.clear();
        List<String> symptoms = diagnosticService.getAllSymptomDescriptions();
        symptoms.forEach(symptomsListModel::addElement);
    }

    private void performDiagnosis() {
        // Получаем выбранные симптомы
        List<String> selectedSymptoms = symptomsList.getSelectedValuesList();

        if (selectedSymptoms.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Пожалуйста, выберите хотя бы один симптом",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Выполняем диагностику
        Problem detectedProblem = diagnosticService.diagnose(selectedSymptoms);

        // Формируем результат
        StringBuilder result = new StringBuilder();
        result.append("═══════════════════════════════════════════════════\n");
        result.append("              РЕЗУЛЬТАТ ДИАГНОСТИКИ\n");
        result.append("═══════════════════════════════════════════════════\n\n");

        result.append("🚗 Автомобиль: ").append(carNameField.getText().isEmpty() ? "Не указан" : carNameField.getText()).append("\n");
        result.append("📋 Выбранные симптомы: ").append(String.join(", ", selectedSymptoms)).append("\n\n");

        result.append("⚠ ВОЗМОЖНАЯ ПРОБЛЕМА:\n");
        result.append("   Название: ").append(detectedProblem.getName()).append("\n");
        result.append("   Категория: ").append(detectedProblem.getCategory()).append("\n");
        result.append("   Описание: ").append(detectedProblem.getDescription()).append("\n\n");

        result.append("🔧 РЕКОМЕНДАЦИИ ПО РЕМОНТУ:\n");
        result.append("   Сложность ремонта: ").append(detectedProblem.getFixDifficulty()).append("\n");
        result.append("   Примерная стоимость: ").append(detectedProblem.getEstimatedCost()).append("\n\n");

        result.append("💡 ДОПОЛНИТЕЛЬНЫЕ ВОЗМОЖНЫЕ ПРОБЛЕМЫ:\n");
        List<Problem> possibleProblems = diagnosticService.getPossibleProblems(selectedSymptoms);
        if (possibleProblems.size() > 1) {
            for (int i = 1; i < Math.min(possibleProblems.size(), 4); i++) {
                result.append("   ").append(i).append(". ").append(possibleProblems.get(i).getName()).append("\n");
            }
        } else {
            result.append("   Других возможных проблем не обнаружено\n");
        }

        result.append("\n═══════════════════════════════════════════════════\n");
        result.append("Рекомендуется проконсультироваться со специалистом!");

        resultArea.setText(result.toString());

        // Предлагаем сохранить результат
        if (!carNameField.getText().isEmpty()) {
            int option = JOptionPane.showConfirmDialog(this,
                    "Сохранить результат диагностики в историю?",
                    "Сохранение результата",
                    JOptionPane.YES_NO_OPTION);

            if (option == JOptionPane.YES_OPTION) {
                saveDiagnosisToHistory(selectedSymptoms, detectedProblem);
            }
        }
    }

    private void saveDiagnosisToHistory(List<String> symptoms, Problem problem) {
        try {
            com.cardiagnostic.dao.DiagnosisDao diagnosisDao = new com.cardiagnostic.dao.DiagnosisDao();
            com.cardiagnostic.model.DiagnosisRecord record = new com.cardiagnostic.model.DiagnosisRecord(
                    carNameField.getText(),
                    String.join(", ", symptoms),
                    problem.getName()
            );

            if (diagnosisDao.saveDiagnosis(record)) {
                JOptionPane.showMessageDialog(this,
                        "Результат диагностики сохранён в историю",
                        "Успех",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка сохранения: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showHistory() {
        com.cardiagnostic.ui.HistoryFrame historyFrame = new com.cardiagnostic.ui.HistoryFrame(this);
        historyFrame.setVisible(true);
    }

    private void showAddProblemDialog() {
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
        fileChooser.setSelectedFile(new java.io.File("diagnosis_result.txt"));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                java.io.File file = fileChooser.getSelectedFile();
                java.nio.file.Files.write(file.toPath(), resultArea.getText().getBytes());

                JOptionPane.showMessageDialog(this,
                        "Результат сохранён в файл: " + file.getName(),
                        "Успех",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Ошибка сохранения файла: " + e.getMessage(),
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showAboutDialog() {
        String aboutText = """
            🚗 Car Diagnostic Assistant v1.0
            
            Программа для диагностики автомобильных проблем
            по симптомам.
            
            Возможности:
            • Диагностика по выбранным симптомам
            • Рекомендации по ремонту
            • История диагностик
            • Экспорт результатов
            
            Разработано для обучения Java программированию
            © 2024
            """;

        JOptionPane.showMessageDialog(this,
                aboutText,
                "О программе",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // Метод для обновления списка симптомов из других окон
    public void refreshSymptomsList() {
        loadSymptoms();
    }
}
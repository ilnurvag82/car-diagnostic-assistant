package com.cardiagnostic.ui;

import com.cardiagnostic.dao.ProblemDao;
import com.cardiagnostic.dao.SymptomDao;
import com.cardiagnostic.model.Problem;
import com.cardiagnostic.model.Symptom;
import com.cardiagnostic.service.DiagnosticService;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class AddProblemFrame extends JFrame {
    private final MainFrame parent;
    private final DiagnosticService diagnosticService;
    private JTextField problemNameField, problemCategoryField;
    private JTextArea descriptionArea, symptomInputArea;
    private JComboBox<String> difficultyCombo, costCombo;

    public AddProblemFrame(MainFrame parent) {
        this.parent = parent;
        this.diagnosticService = new DiagnosticService();
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Добавить новую проблему");
        setSize(600, 500);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Форма для добавления проблемы
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Информация о проблеме"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Название проблемы
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Название проблемы:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        problemNameField = new JTextField();
        formPanel.add(problemNameField, gbc);

        // Категория
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Категория:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        problemCategoryField = new JTextField();
        // Можно заменить на JComboBox с существующими категориями
        List<String> categories = diagnosticService.getAllCategories();
        if (!categories.isEmpty()) {
            problemCategoryField.setText(categories.get(0));
        }
        formPanel.add(problemCategoryField, gbc);

        // Сложность ремонта
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Сложность ремонта:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        difficultyCombo = new JComboBox<>(new String[]{"Легко", "Средне", "Сложно"});
        formPanel.add(difficultyCombo, gbc);

        // Примерная стоимость
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formPanel.add(new JLabel("Примерная стоимость:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        costCombo = new JComboBox<>(new String[]{"Низкая", "Средняя", "Высокая"});
        formPanel.add(costCombo, gbc);

        // Описание
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        formPanel.add(new JLabel("Описание:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; gbc.weightx = 1.0;
        descriptionArea = new JTextArea(3, 30);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        formPanel.add(new JScrollPane(descriptionArea), gbc);

        mainPanel.add(formPanel, BorderLayout.NORTH);

        // Поле для ввода симптомов
        JPanel symptomPanel = new JPanel(new BorderLayout(5, 5));
        symptomPanel.setBorder(BorderFactory.createTitledBorder("Симптомы (каждый симптом с новой строки)"));

        symptomInputArea = new JTextArea(8, 30);
        symptomInputArea.setLineWrap(true);
        symptomInputArea.setWrapStyleWord(true);

        // Подсказки симптомов
        StringBuilder hint = new StringBuilder("Примеры симптомов:\n");
        List<String> existingSymptoms = diagnosticService.getAllSymptomDescriptions();
        int count = Math.min(existingSymptoms.size(), 10);
        for (int i = 0; i < count; i++) {
            hint.append("- ").append(existingSymptoms.get(i)).append("\n");
        }
        symptomInputArea.setText(hint.toString());

        symptomPanel.add(new JScrollPane(symptomInputArea), BorderLayout.CENTER);

        // Панель подсказок
        JPanel hintPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        hintPanel.add(new JLabel("💡 Каждый симптом вводите с новой строки"));
        symptomPanel.add(hintPanel, BorderLayout.SOUTH);

        mainPanel.add(symptomPanel, BorderLayout.CENTER);

        // Панель кнопок
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton saveButton = new JButton("Сохранить проблему");
        saveButton.addActionListener(e -> saveProblem());

        JButton cancelButton = new JButton("Отмена");
        cancelButton.addActionListener(e -> dispose());

        JButton clearButton = new JButton("Очистить форму");
        clearButton.addActionListener(e -> clearForm());

        buttonPanel.add(saveButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(cancelButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void saveProblem() {
        // Проверяем заполненность полей
        if (problemNameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Введите название проблемы",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (problemCategoryField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Введите категорию проблемы",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Создаем объект проблемы
        Problem problem = new Problem(
                problemNameField.getText().trim(),
                problemCategoryField.getText().trim(),
                descriptionArea.getText().trim(),
                (String) difficultyCombo.getSelectedItem(),
                (String) costCombo.getSelectedItem()
        );

        // Сохраняем проблему в БД
        ProblemDao problemDao = new ProblemDao();
        if (!problemDao.addProblem(problem)) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка при сохранении проблемы",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Получаем ID сохраненной проблемы
        int problemId = problem.getId();

        // Сохраняем симптомы
        String[] symptomLines = symptomInputArea.getText().split("\n");
        SymptomDao symptomDao = new SymptomDao();
        List<String> savedSymptoms = new ArrayList<>();

        for (String line : symptomLines) {
            String symptomText = line.trim();
            if (!symptomText.isEmpty() && !symptomText.startsWith("Примеры симптомов")) {
                Symptom symptom = new Symptom(problemId, symptomText);
                if (symptomDao.addSymptom(symptom)) {
                    savedSymptoms.add(symptomText);
                }
            }
        }

        // Показываем результат
        String message = String.format(
                "Проблема успешно сохранена!\n\n" +
                        "Название: %s\n" +
                        "Категория: %s\n" +
                        "Сохранено симптомов: %d\n\n" +
                        "Теперь эта проблема будет учитываться при диагностике.",
                problem.getName(),
                problem.getCategory(),
                savedSymptoms.size()
        );

        JOptionPane.showMessageDialog(this,
                message,
                "Успех",
                JOptionPane.INFORMATION_MESSAGE);

        // Обновляем список симптомов в главном окне
        parent.refreshSymptomsList();

        // Очищаем форму для добавления следующей проблемы
        clearForm();
    }

    private void clearForm() {
        problemNameField.setText("");
        problemCategoryField.setText("");
        descriptionArea.setText("");
        difficultyCombo.setSelectedIndex(0);
        costCombo.setSelectedIndex(0);

        StringBuilder hint = new StringBuilder("Примеры симптомов:\n");
        List<String> existingSymptoms = diagnosticService.getAllSymptomDescriptions();
        int count = Math.min(existingSymptoms.size(), 10);
        for (int i = 0; i < count; i++) {
            hint.append("- ").append(existingSymptoms.get(i)).append("\n");
        }
        symptomInputArea.setText(hint.toString());

        problemNameField.requestFocus();
    }
}
package com.cardiagnostic.ui;

import com.cardiagnostic.dao.DiagnosisDao;
import com.cardiagnostic.model.DiagnosisRecord;
import com.cardiagnostic.service.AuthService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class HistoryFrame extends JFrame {
    private final MainFrame parent;
    private final AuthService authService;
    private JTable historyTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField searchField;
    private JComboBox<String> searchTypeCombo;
    private JLabel statsLabel;
    private JButton exportButton, deleteButton, refreshButton;
    private DiagnosisDao diagnosisDao;

    public HistoryFrame(MainFrame parent) {
        this.parent = parent;
        this.authService = AuthService.getInstance();
        this.diagnosisDao = new DiagnosisDao();
        initializeUI();
        loadHistory();
        updateStats();
    }

    private void initializeUI() {
        setTitle("История диагностик");
        setSize(1000, 600);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Устанавливаем иконку
        try {
            setIconImage(new ImageIcon(getClass().getResource("/history_icon.png")).getImage());
        } catch (Exception e) {
            // Иконка не найдена
        }

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Заголовок
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("📋 История диагностик");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(new Color(41, 128, 185));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        // Статистика
        statsLabel = new JLabel();
        statsLabel.setForeground(new Color(155, 89, 182));
        headerPanel.add(statsLabel, BorderLayout.EAST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Панель поиска и фильтров
        JPanel searchPanel = createSearchPanel();
        mainPanel.add(searchPanel, BorderLayout.NORTH);

        // Таблица истории
        createHistoryTable();
        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Записи истории диагностик"));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Панель кнопок
        JPanel buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Поиск и фильтрация"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Тип поиска
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panel.add(new JLabel("Искать по:"), gbc);

        gbc.gridx = 1; gbc.weightx = 0.2;
        searchTypeCombo = new JComboBox<>(new String[]{
                "Автомобилю", "Симптомам", "Проблеме", "Дате"
        });
        panel.add(searchTypeCombo, gbc);

        // Поле поиска
        gbc.gridx = 2; gbc.weightx = 0.6;
        searchField = new JTextField();
        searchField.addActionListener(e -> searchHistory());
        panel.add(searchField, gbc);

        // Кнопка поиска
        gbc.gridx = 3; gbc.weightx = 0.2;
        JButton searchButton = new JButton("🔍 Найти");
        searchButton.addActionListener(e -> searchHistory());
        panel.add(searchButton, gbc);

        // Панель дополнительных фильтров
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Дополнительные фильтры"));

        JButton filterDateButton = new JButton("📅 Фильтр по дате");
        filterDateButton.addActionListener(e -> filterByDate());

        JButton clearFiltersButton = new JButton("❌ Сбросить фильтры");
        clearFiltersButton.addActionListener(e -> clearFilters());

        filterPanel.add(filterDateButton);
        filterPanel.add(clearFiltersButton);

        JPanel container = new JPanel(new BorderLayout());
        container.add(panel, BorderLayout.NORTH);
        container.add(filterPanel, BorderLayout.SOUTH);

        return container;
    }

    private void createHistoryTable() {
        String[] columns = {"ID", "Автомобиль", "Симптомы", "Обнаруженная проблема", "Дата диагностики"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Таблица только для чтения
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class; // ID
                return String.class;
            }
        };

        historyTable = new JTable(tableModel);
        historyTable.setAutoCreateRowSorter(true);
        historyTable.setRowHeight(25);
        historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        historyTable.setFont(new Font("Arial", Font.PLAIN, 12));

        // Создаем сортировщик
        sorter = new TableRowSorter<>(tableModel);
        historyTable.setRowSorter(sorter);

        // Настройка ширины колонок
        historyTable.getColumnModel().getColumn(0).setPreferredWidth(50);   // ID
        historyTable.getColumnModel().getColumn(1).setPreferredWidth(150);  // Автомобиль
        historyTable.getColumnModel().getColumn(2).setPreferredWidth(300);  // Симптомы
        historyTable.getColumnModel().getColumn(3).setPreferredWidth(250);  // Проблема
        historyTable.getColumnModel().getColumn(4).setPreferredWidth(150);  // Дата

        // Добавляем слушатель для обновления статистики при выборе строки
        historyTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateSelectionStats();
            }
        });
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        // Левые кнопки
        refreshButton = new JButton("🔄 Обновить");
        refreshButton.addActionListener(e -> loadHistory());

        deleteButton = new JButton("🗑️ Удалить выбранное");
        deleteButton.setEnabled(false);
        deleteButton.addActionListener(e -> deleteSelectedRecord());

        JButton deleteAllButton = new JButton("🗑️ Очистить всю историю");
        deleteAllButton.addActionListener(e -> clearAllHistory());

        leftPanel.add(refreshButton);
        leftPanel.add(deleteButton);
        leftPanel.add(deleteAllButton);

        // Правые кнопки
        exportButton = new JButton("💾 Экспорт в CSV");
        exportButton.addActionListener(e -> exportHistory());

        JButton printButton = new JButton("🖨️ Печать");
        printButton.addActionListener(e -> printHistory());

        JButton closeButton = new JButton("✖ Закрыть");
        closeButton.addActionListener(e -> dispose());

        rightPanel.add(exportButton);
        rightPanel.add(printButton);
        rightPanel.add(closeButton);

        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(rightPanel, BorderLayout.EAST);

        return panel;
    }

    private void loadHistory() {
        tableModel.setRowCount(0); // Очищаем таблицу

        List<DiagnosisRecord> records;

        // Получаем историю в зависимости от роли пользователя
        if (authService.isAdmin()) {
            // Администраторы видят все записи
            records = diagnosisDao.getAllHistory();
        } else {
            // Обычные пользователи видят только свои записи
            int userId = authService.getCurrentUser().getId();
            records = diagnosisDao.getHistoryForUser(userId);
        }

        for (DiagnosisRecord record : records) {
            tableModel.addRow(new Object[]{
                    record.getId(),
                    record.getCarName(),
                    formatSymptoms(record.getSymptoms()),
                    record.getDetectedProblem(),
                    record.getFormattedDate()
            });
        }

        if (records.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "История диагностик пуста\n\n" +
                            "Выполните диагностику автомобиля, чтобы увидеть здесь записи.",
                    "Информация",
                    JOptionPane.INFORMATION_MESSAGE);
        }

        updateStats();
        deleteButton.setEnabled(false);
    }

    private String formatSymptoms(String symptoms) {
        if (symptoms.length() > 100) {
            return symptoms.substring(0, 97) + "...";
        }
        return symptoms;
    }

    private void updateStats() {
        int totalRecords = tableModel.getRowCount();
        int selectedCount = historyTable.getSelectedRowCount();

        String userInfo = authService.isAdmin() ? " (Все пользователи)" : " (Ваши записи)";

        statsLabel.setText("<html><b>Всего записей:</b> " + totalRecords + userInfo +
                " | <b>Выбрано:</b> " + selectedCount + "</html>");
    }

    private void updateSelectionStats() {
        int selectedCount = historyTable.getSelectedRowCount();
        deleteButton.setEnabled(selectedCount > 0);
        updateStats();
    }

    private void searchHistory() {
        String searchText = searchField.getText().trim();
        String searchType = (String) searchTypeCombo.getSelectedItem();

        if (searchText.isEmpty()) {
            loadHistory();
            return;
        }

        tableModel.setRowCount(0);

        List<DiagnosisRecord> records;

        // Определяем тип поиска
        switch (searchType) {
            case "Автомобилю":
                if (authService.isAdmin()) {
                    records = diagnosisDao.searchByCarName(searchText);
                } else {
                    int userId = authService.getCurrentUser().getId();
                    records = diagnosisDao.searchByCarNameForUser(userId, searchText);
                }
                break;

            case "Проблеме":
                if (authService.isAdmin()) {
                    // Для админов нужен отдельный метод поиска по проблеме
                    records = diagnosisDao.getAllHistory().stream()
                            .filter(r -> r.getDetectedProblem().toLowerCase().contains(searchText.toLowerCase()))
                            .toList();
                } else {
                    int userId = authService.getCurrentUser().getId();
                    records = diagnosisDao.searchByProblemForUser(userId, searchText);
                }
                break;

            case "Симптомам":
                // Фильтруем по симптомам на клиентской стороне
                List<DiagnosisRecord> allRecords;
                if (authService.isAdmin()) {
                    allRecords = diagnosisDao.getAllHistory();
                } else {
                    int userId = authService.getCurrentUser().getId();
                    allRecords = diagnosisDao.getHistoryForUser(userId);
                }
                records = allRecords.stream()
                        .filter(r -> r.getSymptoms().toLowerCase().contains(searchText.toLowerCase()))
                        .toList();
                break;

            case "Дате":
                // Фильтруем по дате на клиентской стороне
                List<DiagnosisRecord> dateRecords;
                if (authService.isAdmin()) {
                    dateRecords = diagnosisDao.getAllHistory();
                } else {
                    int userId = authService.getCurrentUser().getId();
                    dateRecords = diagnosisDao.getHistoryForUser(userId);
                }
                records = dateRecords.stream()
                        .filter(r -> r.getFormattedDate().contains(searchText))
                        .toList();
                break;

            default:
                records = List.of();
        }

        for (DiagnosisRecord record : records) {
            tableModel.addRow(new Object[]{
                    record.getId(),
                    record.getCarName(),
                    formatSymptoms(record.getSymptoms()),
                    record.getDetectedProblem(),
                    record.getFormattedDate()
            });
        }

        if (records.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "По запросу '" + searchText + "' ничего не найдено\n\n" +
                            "Попробуйте изменить критерии поиска.",
                    "Результат поиска",
                    JOptionPane.INFORMATION_MESSAGE);
        }

        updateStats();
    }

    private void filterByDate() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));

        JTextField startDateField = new JTextField(java.time.LocalDate.now().minusDays(30).toString());
        JTextField endDateField = new JTextField(java.time.LocalDate.now().toString());

        panel.add(new JLabel("Начальная дата (ГГГГ-ММ-ДД):"));
        panel.add(startDateField);
        panel.add(new JLabel("Конечная дата (ГГГГ-ММ-ДД):"));
        panel.add(endDateField);

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Фильтр по дате", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            try {
                java.time.LocalDate startDate = java.time.LocalDate.parse(startDateField.getText());
                java.time.LocalDate endDate = java.time.LocalDate.parse(endDateField.getText());

                if (startDate.isAfter(endDate)) {
                    JOptionPane.showMessageDialog(this,
                            "Начальная дата не может быть позже конечной",
                            "Ошибка",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                tableModel.setRowCount(0);
                List<DiagnosisRecord> records;

                if (authService.isAdmin()) {
                    records = diagnosisDao.getDiagnosesByDateRange(
                            startDate.atStartOfDay(),
                            endDate.plusDays(1).atStartOfDay()
                    );
                } else {
                    int userId = authService.getCurrentUser().getId();
                    records = diagnosisDao.getHistoryForUserByDate(
                            userId,
                            startDate.atStartOfDay(),
                            endDate.plusDays(1).atStartOfDay()
                    );
                }

                for (DiagnosisRecord record : records) {
                    tableModel.addRow(new Object[]{
                            record.getId(),
                            record.getCarName(),
                            formatSymptoms(record.getSymptoms()),
                            record.getDetectedProblem(),
                            record.getFormattedDate()
                    });
                }

                if (records.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "За указанный период записей не найдено",
                            "Результат",
                            JOptionPane.INFORMATION_MESSAGE);
                }

                updateStats();

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Ошибка в формате даты. Используйте формат ГГГГ-ММ-ДД",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearFilters() {
        searchField.setText("");
        loadHistory();
    }

    private void deleteSelectedRecord() {
        int selectedRow = historyTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Пожалуйста, выберите запись для удаления",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Получаем реальный индекс строки (с учётом сортировки)
        int modelRow = historyTable.convertRowIndexToModel(selectedRow);
        int recordId = (Integer) tableModel.getValueAt(modelRow, 0);
        String carName = (String) tableModel.getValueAt(modelRow, 1);
        String problem = (String) tableModel.getValueAt(modelRow, 3);
        String date = (String) tableModel.getValueAt(modelRow, 4);

        int confirm = JOptionPane.showConfirmDialog(this,
                "<html><b>Вы уверены, что хотите удалить выбранную запись?</b><br><br>" +
                        "ID: " + recordId + "<br>" +
                        "Автомобиль: " + carName + "<br>" +
                        "Проблема: " + problem + "<br>" +
                        "Дата: " + date + "</html>",
                "Подтверждение удаления",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success;

            if (authService.isAdmin()) {
                // Администраторы могут удалять любые записи
                success = diagnosisDao.deleteRecordAdmin(recordId);
            } else {
                // Обычные пользователи могут удалять только свои записи
                int userId = authService.getCurrentUser().getId();
                success = diagnosisDao.deleteRecord(recordId, userId);
            }

            if (success) {
                JOptionPane.showMessageDialog(this,
                        "✅ Запись успешно удалена",
                        "Успех",
                        JOptionPane.INFORMATION_MESSAGE);
                loadHistory();
            } else {
                JOptionPane.showMessageDialog(this,
                        "❌ Ошибка при удалении записи\n\n" +
                                "Возможно, запись не существует или у вас нет прав на её удаление.",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearAllHistory() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "<html><b>Вы уверены, что хотите удалить ВСЮ историю диагностик?</b><br><br>" +
                        "Это действие <font color='red'>НЕОБРАТИМО</font> и приведет к удалению:<br>" +
                        "• Всех записей истории" + (authService.isAdmin() ? " всех пользователей" : "") + "<br>" +
                        "• Статистики диагностик<br><br>" +
                        "Вы не сможете восстановить данные после удаления!</html>",
                "Подтверждение очистки",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int deletedCount = 0;

                if (authService.isAdmin()) {
                    // Администратор удаляет все записи
                    List<DiagnosisRecord> allRecords = diagnosisDao.getAllHistory();
                    for (DiagnosisRecord record : allRecords) {
                        if (diagnosisDao.deleteRecordAdmin(record.getId())) {
                            deletedCount++;
                        }
                    }
                } else {
                    // Обычный пользователь удаляет только свои записи
                    int userId = authService.getCurrentUser().getId();
                    List<DiagnosisRecord> userRecords = diagnosisDao.getHistoryForUser(userId);
                    for (DiagnosisRecord record : userRecords) {
                        if (diagnosisDao.deleteRecord(record.getId(), userId)) {
                            deletedCount++;
                        }
                    }
                }

                JOptionPane.showMessageDialog(this,
                        "✅ Удалено записей: " + deletedCount,
                        "Очистка завершена",
                        JOptionPane.INFORMATION_MESSAGE);

                loadHistory();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "❌ Ошибка при очистке истории: " + e.getMessage(),
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportHistory() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Нет данных для экспорта",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Экспорт истории диагностик");
        String filename = "diagnosis_history_" + authService.getCurrentUser().getUsername() + "_" +
                java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv";
        fileChooser.setSelectedFile(new java.io.File(filename));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                java.io.File file = fileChooser.getSelectedFile();
                java.io.PrintWriter writer = new java.io.PrintWriter(file, "UTF-8");

                // Заголовки
                writer.println("ID;Автомобиль;Симптомы;Обнаруженная проблема;Дата диагностики");

                // Данные
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    writer.println(
                            tableModel.getValueAt(i, 0) + ";" +
                                    "\"" + tableModel.getValueAt(i, 1) + "\";" +
                                    "\"" + tableModel.getValueAt(i, 2) + "\";" +
                                    "\"" + tableModel.getValueAt(i, 3) + "\";" +
                                    "\"" + tableModel.getValueAt(i, 4) + "\""
                    );
                }

                writer.close();

                JOptionPane.showMessageDialog(this,
                        "✅ История экспортирована в файл:\n" + file.getName() + "\n\n" +
                                "Всего экспортировано записей: " + tableModel.getRowCount(),
                        "Успех",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "❌ Ошибка экспорта: " + e.getMessage(),
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void printHistory() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Нет данных для печати",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            JTextArea textArea = new JTextArea();
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 10));

            StringBuilder sb = new StringBuilder();
            sb.append("История диагностик\n");
            sb.append("Дата генерации: ").append(java.time.LocalDateTime.now().toString().replace("T", " ")).append("\n");
            sb.append("Пользователь: ").append(authService.getCurrentUser().getFullName()).append("\n");
            sb.append("Всего записей: ").append(tableModel.getRowCount()).append("\n\n");

            // Заголовки
            sb.append(String.format("%-5s %-20s %-30s %-25s %-20s\n",
                    "ID", "Автомобиль", "Симптомы", "Проблема", "Дата"));
            sb.append("=".repeat(120)).append("\n");

            // Данные
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                String symptoms = (String) tableModel.getValueAt(i, 2);
                if (symptoms.length() > 25) {
                    symptoms = symptoms.substring(0, 22) + "...";
                }

                String problem = (String) tableModel.getValueAt(i, 3);
                if (problem.length() > 20) {
                    problem = problem.substring(0, 17) + "...";
                }

                sb.append(String.format("%-5d %-20s %-30s %-25s %-20s\n",
                        (Integer) tableModel.getValueAt(i, 0),
                        ((String) tableModel.getValueAt(i, 1)).length() > 15 ?
                                ((String) tableModel.getValueAt(i, 1)).substring(0, 12) + "..." :
                                tableModel.getValueAt(i, 1),
                        symptoms,
                        problem,
                        tableModel.getValueAt(i, 4)
                ));
            }

            textArea.setText(sb.toString());
            textArea.print();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "❌ Ошибка при печати: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
package com.cardiagnostic.ui;

import com.cardiagnostic.dao.DiagnosisDao;
import com.cardiagnostic.model.DiagnosisRecord;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class HistoryFrame extends JFrame {
    private final com.cardiagnostic.ui.MainFrame parent;
    private JTable historyTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public HistoryFrame(com.cardiagnostic.ui.MainFrame parent) {
        this.parent = parent;
        initializeUI();
        loadHistory();
    }

    private void initializeUI() {
        setTitle("История диагностик");
        setSize(900, 500);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Панель поиска
        JPanel searchPanel = new JPanel(new BorderLayout(10, 10));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Поиск"));

        searchPanel.add(new JLabel("Поиск по названию автомобиля:"), BorderLayout.WEST);
        searchField = new JTextField();
        searchPanel.add(searchField, BorderLayout.CENTER);

        JButton searchButton = new JButton("Найти");
        searchButton.addActionListener(e -> searchHistory());
        searchPanel.add(searchButton, BorderLayout.EAST);

        mainPanel.add(searchPanel, BorderLayout.NORTH);

        // Таблица истории
        String[] columns = {"ID", "Автомобиль", "Симптомы", "Обнаруженная проблема", "Дата диагностики"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Таблица только для чтения
            }
        };

        historyTable = new JTable(tableModel);
        historyTable.setAutoCreateRowSorter(true);
        historyTable.setRowHeight(25);

        // Настройка ширины колонок
        historyTable.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        historyTable.getColumnModel().getColumn(1).setPreferredWidth(150); // Автомобиль
        historyTable.getColumnModel().getColumn(2).setPreferredWidth(300); // Симптомы
        historyTable.getColumnModel().getColumn(3).setPreferredWidth(200); // Проблема
        historyTable.getColumnModel().getColumn(4).setPreferredWidth(150); // Дата

        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("История диагностик"));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Панель кнопок
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton refreshButton = new JButton("Обновить");
        refreshButton.addActionListener(e -> loadHistory());

        JButton deleteButton = new JButton("Удалить выбранное");
        deleteButton.addActionListener(e -> deleteSelectedRecord());

        JButton clearAllButton = new JButton("Очистить всю историю");
        clearAllButton.addActionListener(e -> clearAllHistory());

        JButton exportButton = new JButton("Экспорт истории");
        exportButton.addActionListener(e -> exportHistory());

        JButton closeButton = new JButton("Закрыть");
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(refreshButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearAllButton);
        buttonPanel.add(exportButton);
        buttonPanel.add(closeButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadHistory() {
        tableModel.setRowCount(0); // Очищаем таблицу

        DiagnosisDao diagnosisDao = new DiagnosisDao();
        List<DiagnosisRecord> records = diagnosisDao.getAllHistory();

        for (DiagnosisRecord record : records) {
            tableModel.addRow(new Object[]{
                    record.getId(),
                    record.getCarName(),
                    record.getSymptoms(),
                    record.getDetectedProblem(),
                    record.getFormattedDate()
            });
        }

        if (records.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "История диагностик пуста",
                    "Информация",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void searchHistory() {
        String searchText = searchField.getText().trim();

        if (searchText.isEmpty()) {
            loadHistory();
            return;
        }

        tableModel.setRowCount(0);

        DiagnosisDao diagnosisDao = new DiagnosisDao();
        List<DiagnosisRecord> records = diagnosisDao.searchByCarName(searchText);

        for (DiagnosisRecord record : records) {
            tableModel.addRow(new Object[]{
                    record.getId(),
                    record.getCarName(),
                    record.getSymptoms(),
                    record.getDetectedProblem(),
                    record.getFormattedDate()
            });
        }

        if (records.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "По запросу '" + searchText + "' ничего не найдено",
                    "Результат поиска",
                    JOptionPane.INFORMATION_MESSAGE);
        }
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
        int recordId = (int) tableModel.getValueAt(modelRow, 0);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Вы уверены, что хотите удалить выбранную запись?",
                "Подтверждение удаления",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            DiagnosisDao diagnosisDao = new DiagnosisDao();
            if (diagnosisDao.deleteRecord(recordId)) {
                JOptionPane.showMessageDialog(this,
                        "Запись успешно удалена",
                        "Успех",
                        JOptionPane.INFORMATION_MESSAGE);
                loadHistory();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Ошибка при удалении записи",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearAllHistory() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Вы уверены, что хотите удалить ВСЮ историю диагностик?\nЭто действие нельзя отменить.",
                "Подтверждение очистки",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                DiagnosisDao diagnosisDao = new DiagnosisDao();
                // Получаем все ID и удаляем по одному
                List<DiagnosisRecord> allRecords = diagnosisDao.getAllHistory();
                int deletedCount = 0;

                for (DiagnosisRecord record : allRecords) {
                    if (diagnosisDao.deleteRecord(record.getId())) {
                        deletedCount++;
                    }
                }

                JOptionPane.showMessageDialog(this,
                        "Удалено записей: " + deletedCount,
                        "Очистка завершена",
                        JOptionPane.INFORMATION_MESSAGE);

                loadHistory();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Ошибка при очистке истории: " + e.getMessage(),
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
        fileChooser.setSelectedFile(new java.io.File("diagnosis_history.csv"));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                java.io.File file = fileChooser.getSelectedFile();
                java.io.PrintWriter writer = new java.io.PrintWriter(file);

                // Заголовки
                writer.println("ID;Автомобиль;Симптомы;Обнаруженная проблема;Дата диагностики");

                // Данные
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    writer.println(
                            tableModel.getValueAt(i, 0) + ";" +
                                    tableModel.getValueAt(i, 1) + ";" +
                                    tableModel.getValueAt(i, 2) + ";" +
                                    tableModel.getValueAt(i, 3) + ";" +
                                    tableModel.getValueAt(i, 4)
                    );
                }

                writer.close();

                JOptionPane.showMessageDialog(this,
                        "История экспортирована в файл: " + file.getName(),
                        "Успех",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Ошибка экспорта: " + e.getMessage(),
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
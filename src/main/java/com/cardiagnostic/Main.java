package com.cardiagnostic;

import com.cardiagnostic.ui.MainFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Инициализируем БД
        com.cardiagnostic.Database.getConnection();

        // Запускаем GUI в потоке событий Swing
        SwingUtilities.invokeLater(() -> {
            try {
                // Устанавливаем тему FlatLaf
                UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
            } catch (Exception e) {
                System.err.println("Ошибка установки темы: " + e.getMessage());
            }

            MainFrame mainFrame = new MainFrame();
            mainFrame.setVisible(true);

            // Показываем приветственное сообщение
            showWelcomeMessage(mainFrame);
        });

        // Добавляем обработчик завершения работы
        Runtime.getRuntime().addShutdownHook(new Thread(com.cardiagnostic.Database::closeConnection));
    }

    private static void showWelcomeMessage(MainFrame frame) {
        String welcomeMessage = """
            🚗 Добро пожаловать в Car Diagnostic Assistant!
            
            Это программа помогает диагностировать проблемы 
            автомобиля по симптомам.
            
            Как пользоваться:
            1. Введите марку/модель автомобиля (опционально)
            2. Выберите симптомы из списка
            3. Нажмите "Начать диагностику"
            4. Получите рекомендации по ремонту
            
            ✨ Особенности:
            • История всех диагностик
            • Возможность добавлять новые проблемы
            • Экспорт результатов
            
            Начните с выбора симптомов слева!
            """;

        JOptionPane.showMessageDialog(frame,
                welcomeMessage,
                "Добро пожаловать!",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
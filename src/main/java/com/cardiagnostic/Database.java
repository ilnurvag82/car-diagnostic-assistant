package com.cardiagnostic;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private static final String DB_URL = "jdbc:sqlite:car_diagnostic.db";
    private static volatile Connection connection = null; // volatile для потокобезопасности
    private static boolean initialized = false; // Флаг инициализации
    private static final Object lock = new Object(); // Объект для синхронизации

    // Получаем соединение с БД
    public static Connection getConnection() {
        if (connection == null) {
            synchronized (lock) {
                if (connection == null) { // Double-checked locking
                    try {
                        // Открываем новое соединение каждый раз
                        connection = DriverManager.getConnection(DB_URL);
                        // Включаем поддержку внешних ключей для SQLite
                        try (Statement stmt = connection.createStatement()) {
                            stmt.execute("PRAGMA foreign_keys = ON");
                        }
                        System.out.println("Подключение к БД установлено");

                        // Инициализируем только один раз
                        if (!initialized) {
                            initializeDatabase();
                            seedInitialData();
                            initialized = true;
                        }
                    } catch (SQLException e) {
                        System.err.println("Ошибка подключения к БД: " + e.getMessage());
                        throw new RuntimeException("Не удалось подключиться к БД", e);
                    }
                }
            }
        }

        // Проверяем, что соединение еще валидно
        try {
            if (connection == null || connection.isClosed()) {
                closeConnection(); // Закрываем старое соединение
                // Сбрасываем флаг, чтобы создать новое
                synchronized (lock) {
                    connection = null;
                    connection = DriverManager.getConnection(DB_URL);
                    try (Statement stmt = connection.createStatement()) {
                        stmt.execute("PRAGMA foreign_keys = ON");
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Ошибка проверки соединения: " + e.getMessage());
        }

        return connection;
    }

    // Инициализируем таблицы
    private static void initializeDatabase() {
        String[] sqlStatements = {
                // Таблица проблем
                "CREATE TABLE IF NOT EXISTS problems (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "name TEXT NOT NULL," +
                        "category TEXT," +
                        "description TEXT," +
                        "fix_difficulty TEXT," +
                        "estimated_cost TEXT)",

                // Таблица симптомов
                "CREATE TABLE IF NOT EXISTS symptoms (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "problem_id INTEGER NOT NULL," +
                        "description TEXT NOT NULL," +
                        "FOREIGN KEY (problem_id) REFERENCES problems(id) ON DELETE CASCADE)",

                // Таблица истории диагностик
                "CREATE TABLE IF NOT EXISTS diagnosis_history (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "car_name TEXT," +
                        "symptoms TEXT," +
                        "detected_problem TEXT," +
                        "diagnosis_date DATETIME DEFAULT CURRENT_TIMESTAMP)"
        };

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            // Выполняем все SQL-запросы в одной транзакции
            for (String sql : sqlStatements) {
                stmt.execute(sql);
            }
            System.out.println("Таблицы БД инициализированы");
        } catch (SQLException e) {
            System.err.println("Ошибка инициализации БД: " + e.getMessage());
            throw new RuntimeException("Ошибка инициализации БД", e);
        }
    }

    // Заполняем начальными данными
    private static void seedInitialData() {
        // Получаем соединение и выполняем в блоке try-with-resources для каждого запроса
        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false); // Начинаем транзакцию

            try (Statement stmt = conn.createStatement()) {
                // Проверяем, есть ли уже данные
                var rs = stmt.executeQuery("SELECT COUNT(*) as count FROM problems");
                if (rs.next() && rs.getInt("count") == 0) {
                    System.out.println("Заполняем БД начальными данными...");

                    // Добавляем типичные проблемы
                    String[] problems = {
                            "INSERT INTO problems (name, category, description, fix_difficulty, estimated_cost) VALUES " +
                                    "('Неисправность свечей зажигания', 'Двигатель', 'Износ или загрязнение свечей зажигания', 'Легко', 'Низкая')",

                            "INSERT INTO problems (name, category, description, fix_difficulty, estimated_cost) VALUES " +
                                    "('Загрязнение воздушного фильтра', 'Двигатель', 'Воздушный фильтр требует замены', 'Легко', 'Низкая')",

                            "INSERT INTO problems (name, category, description, fix_difficulty, estimated_cost) VALUES " +
                                    "('Низкое давление в шинах', 'Ходовая', 'Требуется подкачка шин до рекомендуемого давления', 'Легко', 'Низкая')",

                            "INSERT INTO problems (name, category, description, fix_difficulty, estimated_cost) VALUES " +
                                    "('Износ тормозных колодок', 'Тормоза', 'Тормозные колодки изношены и требуют замены', 'Средне', 'Средняя')",

                            "INSERT INTO problems (name, category, description, fix_difficulty, estimated_cost) VALUES " +
                                    "('Разрядка аккумулятора', 'Электрика', 'Аккумуляторная батарея разряжена или требует замены', 'Легко', 'Средняя')"
                    };

                    for (String sql : problems) {
                        stmt.execute(sql);
                    }

                    // Добавляем симптомы для этих проблем
                    String[] symptoms = {
                            "INSERT INTO symptoms (problem_id, description) VALUES (1, 'Двигатель троит на холостых')",
                            "INSERT INTO symptoms (problem_id, description) VALUES (1, 'Плохой запуск на холодную')",
                            "INSERT INTO symptoms (problem_id, description) VALUES (1, 'Повышенный расход топлива')",
                            "INSERT INTO symptoms (problem_id, description) VALUES (2, 'Потеря мощности двигателя')",
                            "INSERT INTO symptoms (problem_id, description) VALUES (2, 'Повышенный расход топлива')",
                            "INSERT INTO symptoms (problem_id, description) VALUES (3, 'Увеличенный тормозной путь')",
                            "INSERT INTO symptoms (problem_id, description) VALUES (3, 'Повышенный износ шин')",
                            "INSERT INTO symptoms (problem_id, description) VALUES (4, 'Скрип или свист при торможении')",
                            "INSERT INTO symptoms (problem_id, description) VALUES (4, 'Вибрация руля при торможении')",
                            "INSERT INTO symptoms (problem_id, description) VALUES (5, 'Тусклый свет фар')",
                            "INSERT INTO symptoms (problem_id, description) VALUES (5, 'Проблемы с запуском двигателя')",
                            "INSERT INTO symptoms (problem_id, description) VALUES (5, 'Мигающая лампочка аккумулятора')"
                    };

                    for (String sql : symptoms) {
                        stmt.execute(sql);
                    }

                    conn.commit(); // Фиксируем транзакцию
                    System.out.println("Начальные данные добавлены");
                } else {
                    conn.rollback(); // Откатываем, если данные уже есть
                }
            }
        } catch (SQLException e) {
            try {
                if (conn != null && !conn.isClosed()) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                System.err.println("Ошибка отката транзакции: " + ex.getMessage());
            }
            System.err.println("Ошибка заполнения начальных данных: " + e.getMessage());
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true); // Возвращаем автоматический коммит
                }
            } catch (SQLException e) {
                System.err.println("Ошибка установки autoCommit: " + e.getMessage());
            }
        }
    }

    // Закрываем соединение
    public static void closeConnection() {
        synchronized (lock) {
            if (connection != null) {
                try {
                    if (!connection.isClosed()) {
                        connection.close();
                        System.out.println("Соединение с БД закрыто");
                    }
                } catch (SQLException e) {
                    System.err.println("Ошибка закрытия соединения: " + e.getMessage());
                } finally {
                    connection = null;
                    initialized = false; // Сбрасываем флаг инициализации
                }
            }
        }
    }

    // Метод для явного получения нового соединения (при необходимости)
    public static Connection getNewConnection() {
        closeConnection(); // Закрываем старое соединение
        return getConnection(); // Открываем новое
    }
}
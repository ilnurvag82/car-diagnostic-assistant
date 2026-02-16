package com.cardiagnostic;

import java.sql.*;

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
                // Таблица пользователей (должна быть первой из-за внешних ключей)
                "CREATE TABLE IF NOT EXISTS users (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "username TEXT UNIQUE NOT NULL," +
                        "password_hash TEXT NOT NULL," +
                        "email TEXT UNIQUE NOT NULL," +
                        "full_name TEXT NOT NULL," +
                        "role TEXT DEFAULT 'user'," +
                        "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                        "last_login DATETIME," +
                        "is_active BOOLEAN DEFAULT 1)",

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

                // Таблица истории диагностик (с user_id)
                "CREATE TABLE IF NOT EXISTS diagnosis_history (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "user_id INTEGER NOT NULL," +
                        "car_name TEXT," +
                        "symptoms TEXT," +
                        "detected_problem TEXT," +
                        "diagnosis_date DATETIME DEFAULT CURRENT_TIMESTAMP," +
                        "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)"
        };

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            // Выполняем все SQL-запросы в одной транзакции
            conn.setAutoCommit(false);

            for (String sql : sqlStatements) {
                try {
                    stmt.execute(sql);
                } catch (SQLException e) {
                    System.err.println("Ошибка выполнения SQL: " + sql);
                    System.err.println("Сообщение: " + e.getMessage());
                    throw e;
                }
            }

            conn.commit();
            conn.setAutoCommit(true);
            System.out.println("Таблицы БД инициализированы");
        } catch (SQLException e) {
            System.err.println("Ошибка инициализации БД: " + e.getMessage());
            try {
                Connection conn = getConnection();
                if (conn != null) {
                    conn.rollback();
                    conn.setAutoCommit(true);
                }
            } catch (SQLException ex) {
                System.err.println("Ошибка отката транзакции: " + ex.getMessage());
            }
            throw new RuntimeException("Ошибка инициализации БД", e);
        }
    }

    // Заполняем начальными данными
    private static void seedInitialData() {
        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false); // Начинаем транзакцию

            try (Statement stmt = conn.createStatement()) {
                // Проверяем, есть ли уже данные в таблице пользователей
                var rs = stmt.executeQuery("SELECT COUNT(*) as count FROM users");
                int userCount = 0;
                if (rs.next()) {
                    userCount = rs.getInt("count");
                }

                if (userCount == 0) {
                    System.out.println("База данных пользователей пуста.");
                    System.out.println("Для использования системы необходимо зарегистрировать первого пользователя.");
                }

                // Проверяем, есть ли уже данные в таблице проблем
                rs = stmt.executeQuery("SELECT COUNT(*) as count FROM problems");
                int problemCount = 0;
                if (rs.next()) {
                    problemCount = rs.getInt("count");
                }

                if (problemCount == 0) {
                    System.out.println("Заполняем БД начальными проблемами и симптомами...");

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

                    System.out.println("Проблемы и симптомы добавлены");
                }

                // Обновляем старые записи diagnosis_history, если они есть без user_id
                try {
                    // Проверяем, существует ли колонка user_id в таблице diagnosis_history
                    rs = stmt.executeQuery("PRAGMA table_info(diagnosis_history)");
                    boolean hasUserIdColumn = false;
                    while (rs.next()) {
                        if ("user_id".equals(rs.getString("name"))) {
                            hasUserIdColumn = true;
                            break;
                        }
                    }

                    if (hasUserIdColumn) {
                        // Проверяем, есть ли записи без user_id
                        rs = stmt.executeQuery("SELECT COUNT(*) as count FROM diagnosis_history WHERE user_id IS NULL OR user_id = 0");
                        if (rs.next() && rs.getInt("count") > 0) {
                            System.out.println("Обновляем старые записи истории диагностик...");

                            // Находим любого существующего пользователя
                            rs = stmt.executeQuery("SELECT id FROM users LIMIT 1");
                            if (rs.next()) {
                                int adminId = rs.getInt("id");
                                String updateSql = "UPDATE diagnosis_history SET user_id = " + adminId +
                                        " WHERE user_id IS NULL OR user_id = 0";
                                stmt.execute(updateSql);
                                System.out.println("Записи истории диагностик обновлены");
                            }
                        }
                    }
                } catch (SQLException e) {
                    System.err.println("Ошибка при обновлении старых записей: " + e.getMessage());
                    // Не прерываем выполнение, если это не критично
                }

                conn.commit(); // Фиксируем транзакцию
                System.out.println("Начальные данные успешно добавлены");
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
            // Не бросаем исключение дальше, т.к. это не критично для работы приложения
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

    // Метод для миграции старой базы данных (если нужно)
    public static void migrateOldDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            System.out.println("Проверяем структуру базы данных...");

            // Проверяем, существует ли таблица diagnosis_history
            ResultSet rs = stmt.executeQuery(
                    "SELECT name FROM sqlite_master WHERE type='table' AND name='diagnosis_history'"
            );

            if (!rs.next()) {
                System.out.println("Таблица diagnosis_history не существует. Создаем новую...");
                // Таблица будет создана при инициализации
                return;
            }

            // Проверяем, существует ли колонка user_id
            rs = stmt.executeQuery("PRAGMA table_info(diagnosis_history)");
            boolean hasUserIdColumn = false;
            boolean hasOldStructure = false;

            while (rs.next()) {
                String columnName = rs.getString("name");
                if ("user_id".equals(columnName)) {
                    hasUserIdColumn = true;
                }
                if ("car_name".equals(columnName)) {
                    hasOldStructure = true;
                }
            }

            if (!hasUserIdColumn && hasOldStructure) {
                System.out.println("Обнаружена старая версия таблицы diagnosis_history. Выполняем миграцию...");

                // Создаем временную таблицу с новой структурой
                stmt.execute("CREATE TABLE IF NOT EXISTS diagnosis_history_new (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "user_id INTEGER NOT NULL DEFAULT 1," +
                        "car_name TEXT," +
                        "symptoms TEXT," +
                        "detected_problem TEXT," +
                        "diagnosis_date DATETIME DEFAULT CURRENT_TIMESTAMP," +
                        "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)");

                // Копируем данные из старой таблицы
                // Сначала проверяем, существует ли таблица users и есть ли пользователь
                rs = stmt.executeQuery("SELECT id FROM users LIMIT 1");
                int defaultUserId = 1; // Значение по умолчанию
                if (rs.next()) {
                    defaultUserId = rs.getInt("id");
                }

                stmt.execute("INSERT INTO diagnosis_history_new (id, user_id, car_name, symptoms, detected_problem, diagnosis_date) " +
                        "SELECT id, " + defaultUserId + ", car_name, symptoms, detected_problem, diagnosis_date FROM diagnosis_history");

                // Удаляем старую таблицу
                stmt.execute("DROP TABLE diagnosis_history");

                // Переименовываем новую таблицу
                stmt.execute("ALTER TABLE diagnosis_history_new RENAME TO diagnosis_history");

                System.out.println("Миграция базы данных выполнена успешно. Добавлен user_id.");

            } else if (hasUserIdColumn) {
                System.out.println("Таблица diagnosis_history уже имеет колонку user_id.");
            } else {
                System.out.println("Таблица diagnosis_history имеет неожиданную структуру.");
            }

        } catch (SQLException e) {
            System.err.println("Ошибка миграции базы данных: " + e.getMessage());
            // Продолжаем работу, даже если миграция не удалась
        }
    }
}
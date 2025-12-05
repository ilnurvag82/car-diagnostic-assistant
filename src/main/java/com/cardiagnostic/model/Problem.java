package com.cardiagnostic.model;

public class Problem {
    private int id;
    private String name;
    private String category;
    private String description;
    private String fixDifficulty; // "Легко", "Средне", "Сложно"
    private String estimatedCost; // "Низкая", "Средняя", "Высокая"

    // Конструкторы
    public Problem() {}

    public Problem(String name, String category, String description,
                   String fixDifficulty, String estimatedCost) {
        this.name = name;
        this.category = category;
        this.description = description;
        this.fixDifficulty = fixDifficulty;
        this.estimatedCost = estimatedCost;
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getFixDifficulty() { return fixDifficulty; }
    public void setFixDifficulty(String fixDifficulty) { this.fixDifficulty = fixDifficulty; }

    public String getEstimatedCost() { return estimatedCost; }
    public void setEstimatedCost(String estimatedCost) { this.estimatedCost = estimatedCost; }

    @Override
    public String toString() {
        return name;
    }
}

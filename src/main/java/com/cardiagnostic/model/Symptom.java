package com.cardiagnostic.model;

public class Symptom {
    private int id;
    private int problemId;
    private String description;

    public Symptom() {}

    public Symptom(int problemId, String description) {
        this.problemId = problemId;
        this.description = description;
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getProblemId() { return problemId; }
    public void setProblemId(int problemId) { this.problemId = problemId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return description;
    }
}
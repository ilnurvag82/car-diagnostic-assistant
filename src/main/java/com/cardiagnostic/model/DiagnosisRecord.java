package com.cardiagnostic.model;

import java.time.LocalDateTime;

public class DiagnosisRecord {
    private int id;
    private String carName;
    private String symptoms; // Сохраняем как строку через запятую
    private String detectedProblem;
    private LocalDateTime diagnosisDate;

    public DiagnosisRecord() {}

    public DiagnosisRecord(String carName, String symptoms, String detectedProblem) {
        this.carName = carName;
        this.symptoms = symptoms;
        this.detectedProblem = detectedProblem;
        this.diagnosisDate = LocalDateTime.now();
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCarName() { return carName; }
    public void setCarName(String carName) { this.carName = carName; }

    public String getSymptoms() { return symptoms; }
    public void setSymptoms(String symptoms) { this.symptoms = symptoms; }

    public String getDetectedProblem() { return detectedProblem; }
    public void setDetectedProblem(String detectedProblem) { this.detectedProblem = detectedProblem; }

    public LocalDateTime getDiagnosisDate() { return diagnosisDate; }
    public void setDiagnosisDate(LocalDateTime diagnosisDate) { this.diagnosisDate = diagnosisDate; }

    public String getFormattedDate() {
        return diagnosisDate.toString().replace("T", " ");
    }
}
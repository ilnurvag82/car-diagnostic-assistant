package com.cardiagnostic.service;

import com.cardiagnostic.dao.ProblemDao;
import com.cardiagnostic.dao.SymptomDao;
import com.cardiagnostic.model.Problem;
import java.util.*;

public class DiagnosticService {
    private final ProblemDao problemDao;
    private final SymptomDao symptomDao;

    public DiagnosticService() {
        this.problemDao = new ProblemDao();
        this.symptomDao = new SymptomDao();
    }

    // Основной метод диагностики
    public Problem diagnose(List<String> selectedSymptoms) {
        if (selectedSymptoms == null || selectedSymptoms.isEmpty()) {
            return getDefaultProblem();
        }

        // Считаем баллы для каждой проблемы
        Map<Problem, Integer> problemScores = new HashMap<>();

        for (String symptomDesc : selectedSymptoms) {
            List<Problem> problems = problemDao.getProblemsBySymptom(symptomDesc);

            for (Problem problem : problems) {
                int currentScore = problemScores.getOrDefault(problem, 0);
                problemScores.put(problem, currentScore + 1);
            }
        }

        // Если нашлись совпадения
        if (!problemScores.isEmpty()) {
            // Находим проблему с максимальным количеством баллов
            return problemScores.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse(getDefaultProblem());
        }

        // Если совпадений нет
        return getDefaultProblem();
    }

    // Альтернативный метод диагностики по категориям
    public Problem diagnoseByCategory(List<String> selectedSymptoms) {
        if (selectedSymptoms == null || selectedSymptoms.isEmpty()) {
            return getDefaultProblem();
        }

        // Считаем симптомы по категориям
        Map<String, Integer> categoryCount = new HashMap<>();

        for (String symptomDesc : selectedSymptoms) {
            List<Problem> problems = problemDao.getProblemsBySymptom(symptomDesc);

            for (Problem problem : problems) {
                String category = problem.getCategory();
                categoryCount.put(category,
                        categoryCount.getOrDefault(category, 0) + 1);
            }
        }

        // Находим самую частую категорию
        if (!categoryCount.isEmpty()) {
            String topCategory = categoryCount.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("Общие");

            // Возвращаем самую частую проблему в этой категории
            return getMostCommonProblemInCategory(topCategory);
        }

        return getDefaultProblem();
    }

    // Получить проблемы для выбранных симптомов (для отображения списка)
    public List<Problem> getPossibleProblems(List<String> selectedSymptoms) {
        Set<Problem> problemsSet = new HashSet<>();

        for (String symptomDesc : selectedSymptoms) {
            problemsSet.addAll(problemDao.getProblemsBySymptom(symptomDesc));
        }

        List<Problem> problems = new ArrayList<>(problemsSet);
        problems.sort(Comparator.comparing(Problem::getName));

        return problems;
    }

    // Получить все доступные симптомы
    public List<String> getAllSymptomDescriptions() {
        List<String> symptoms = new ArrayList<>();
        symptomDao.getAllSymptoms().forEach(s -> symptoms.add(s.getDescription()));
        symptoms.sort(String::compareTo);
        return symptoms;
    }

    // Получить все категории
    public List<String> getAllCategories() {
        Set<String> categories = new HashSet<>();
        problemDao.getAllProblems().forEach(p -> categories.add(p.getCategory()));
        List<String> categoryList = new ArrayList<>(categories);
        categoryList.sort(String::compareTo);
        return categoryList;
    }

    // Вспомогательные методы
    private Problem getDefaultProblem() {
        Problem problem = new Problem();
        problem.setName("Неизвестная проблема");
        problem.setCategory("Общие");
        problem.setDescription("Требуется дополнительная диагностика у специалиста");
        problem.setFixDifficulty("Неизвестно");
        problem.setEstimatedCost("Неизвестно");
        return problem;
    }

    private Problem getMostCommonProblemInCategory(String category) {
        List<Problem> problemsInCategory = new ArrayList<>();

        for (Problem problem : problemDao.getAllProblems()) {
            if (category.equals(problem.getCategory())) {
                problemsInCategory.add(problem);
            }
        }

        if (!problemsInCategory.isEmpty()) {
            // Возвращаем первую проблему в категории (можно улучшить логику)
            return problemsInCategory.get(0);
        }

        return getDefaultProblem();
    }
}
package com.gradetracker;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class GradeManager {

    private final List<Student> students = new ArrayList<>();
    private int idCounter = 1000;

    public Student addStudent(String name) {
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Student name cannot be empty.");
        String id = "STU-" + (++idCounter);
        Student s = new Student(id, name.trim());
        students.add(s);
        return s;
    }

    public boolean removeStudent(String id) {
        return students.removeIf(s -> s.getId().equalsIgnoreCase(id));
    }

    public Optional<Student> findById(String id) {
        return students.stream()
                .filter(s -> s.getId().equalsIgnoreCase(id))
                .findFirst();
    }

    public List<Student> getAllStudents() {
        return new ArrayList<>(students);
    }

    public double getClassAverage() {
        return students.stream()
                .filter(s -> !s.getGrades().isEmpty())
                .mapToDouble(Student::getAverage)
                .average()
                .orElse(0.0);
    }

    public Student getTopStudent() {
        return students.stream()
                .filter(s -> !s.getGrades().isEmpty())
                .max(Comparator.comparingDouble(Student::getAverage))
                .orElse(null);
    }

    public Student getLowestStudent() {
        return students.stream()
                .filter(s -> !s.getGrades().isEmpty())
                .min(Comparator.comparingDouble(Student::getAverage))
                .orElse(null);
    }

    public long getPassCount() {
        return students.stream()
                .filter(s -> !s.getGrades().isEmpty())
                .filter(s -> s.getAverage() >= 60)
                .count();
    }

    public long getFailCount() {
        return students.stream()
                .filter(s -> !s.getGrades().isEmpty())
                .filter(s -> s.getAverage() < 60)
                .count();
    }

    public int getStudentCount() {
        return students.size();
    }

    public List<Student> getSortedByAverage() {
        List<Student> sorted = new ArrayList<>(students);
        sorted.sort(Comparator.comparingDouble(Student::getAverage).reversed());
        return sorted;
    }

    public List<Student> getSortedByName() {
        List<Student> sorted = new ArrayList<>(students);
        sorted.sort(Comparator.comparing(Student::getName, String.CASE_INSENSITIVE_ORDER));
        return sorted;
    }
}
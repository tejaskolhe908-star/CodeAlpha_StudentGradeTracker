package com.gradetracker;

import java.util.ArrayList;
import java.util.List;

public class Student {

    private String id;
    private String name;
    private List<Double> grades;

    public Student(String id, String name) {
        this.id = id;
        this.name = name;
        this.grades = new ArrayList<>();
    }

    public void addGrade(double grade) {
        if (grade < 0 || grade > 100)
            throw new IllegalArgumentException("Grade must be between 0 and 100.");
        grades.add(grade);
    }

    public void removeGrade(int index) {
        if (index < 0 || index >= grades.size())
            throw new IndexOutOfBoundsException("Invalid grade index.");
        grades.remove(index);
    }

    public void clearGrades() {
        grades.clear();
    }

    public double getAverage() {
        if (grades.isEmpty()) return 0.0;
        double sum = 0;
        for (double g : grades) sum += g;
        return Math.round((sum / grades.size()) * 100.0) / 100.0;
    }

    public double getHighest() {
        return grades.stream().mapToDouble(Double::doubleValue).max().orElse(0.0);
    }

    public double getLowest() {
        return grades.stream().mapToDouble(Double::doubleValue).min().orElse(0.0);
    }

    public String getLetterGrade() {
        double avg = getAverage();
        if (avg >= 90) return "A";
        else if (avg >= 80) return "B";
        else if (avg >= 70) return "C";
        else if (avg >= 60) return "D";
        else return "F";
    }

    public double getGPA() {
        String letter = getLetterGrade();
        switch (letter) {
            case "A": return 4.0;
            case "B": return 3.0;
            case "C": return 2.0;
            case "D": return 1.0;
            default:  return 0.0;
        }
    }

    public String getStatus() {
        return getAverage() >= 60 ? "PASS" : "FAIL";
    }

    public String getId()              { return id; }
    public String getName()            { return name; }
    public void setName(String name)   { this.name = name; }
    public List<Double> getGrades()    { return new ArrayList<>(grades); }

    @Override
    public String toString() {
        return String.format("Student[id=%s, name=%s, avg=%.2f, grade=%s]",
                id, name, getAverage(), getLetterGrade());
    }
}
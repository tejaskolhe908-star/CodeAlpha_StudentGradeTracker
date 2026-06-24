package com.gradetracker;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            GradeManager manager = new GradeManager();
            loadSampleData(manager);
            GradeTrackerGUI gui = new GradeTrackerGUI(manager);
            gui.setVisible(true);
        });
    }

    private static void loadSampleData(GradeManager manager) {
        Student s1 = manager.addStudent("Aanya Sharma");
        s1.addGrade(92); s1.addGrade(88); s1.addGrade(95);

        Student s2 = manager.addStudent("Rahul Mehta");
        s2.addGrade(76); s2.addGrade(81); s2.addGrade(70);

        Student s3 = manager.addStudent("Priya Iyer");
        s3.addGrade(55); s3.addGrade(60); s3.addGrade(58);

        Student s4 = manager.addStudent("Karan Patel");
        s4.addGrade(99); s4.addGrade(97); s4.addGrade(100);

        Student s5 = manager.addStudent("Sneha Joshi");
        s5.addGrade(45); s5.addGrade(52); s5.addGrade(48);
    }
}
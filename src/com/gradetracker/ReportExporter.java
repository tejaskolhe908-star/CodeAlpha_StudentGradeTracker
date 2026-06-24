package com.gradetracker;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReportExporter {

    private static final String REPORTS_DIR = "reports";

    public static String exportReport(GradeManager manager) throws IOException {
        Files.createDirectories(Paths.get(REPORTS_DIR));

        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filePath = REPORTS_DIR + "/GradeReport_" + timestamp + ".txt";

        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            pw.println("=".repeat(60));
            pw.println("         STUDENT GRADE TRACKER — SUMMARY REPORT");
            pw.println("         Generated: " + LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")));
            pw.println("=".repeat(60));
            pw.println();

            pw.printf("%-10s %-20s %-8s %-8s %-8s %-6s %-4s %-6s%n",
                    "ID", "Name", "Average", "Highest", "Lowest", "Grade", "GPA", "Status");
            pw.println("-".repeat(75));

            List<Student> sorted = manager.getSortedByAverage();
            for (Student s : sorted) {
                if (s.getGrades().isEmpty()) continue;
                pw.printf("%-10s %-20s %-8.2f %-8.2f %-8.2f %-6s %-4.1f %-6s%n",
                        s.getId(),
                        s.getName(),
                        s.getAverage(),
                        s.getHighest(),
                        s.getLowest(),
                        s.getLetterGrade(),
                        s.getGPA(),
                        s.getStatus()
                );
            }

            pw.println("-".repeat(75));
            pw.println();
            pw.println("CLASS STATISTICS");
            pw.println("-".repeat(40));
            pw.printf("Total Students   : %d%n", manager.getStudentCount());
            pw.printf("Class Average    : %.2f%n", manager.getClassAverage());
            Student top = manager.getTopStudent();
            Student low = manager.getLowestStudent();
            if (top != null) pw.printf("Top Performer    : %s (%.2f)%n", top.getName(), top.getAverage());
            if (low != null) pw.printf("Needs Improvement: %s (%.2f)%n", low.getName(), low.getAverage());
            pw.printf("Passed           : %d  |  Failed: %d%n",
                    manager.getPassCount(), manager.getFailCount());
            pw.println();
            pw.println("=".repeat(60));
            pw.println("                   END OF REPORT");
            pw.println("=".repeat(60));
        }

        return filePath;
    }
}
package com.gradetracker;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.List;

public class GradeTrackerGUI extends JFrame {

    private static final Color BG_DARK      = new Color(15, 23, 42);
    private static final Color BG_CARD      = new Color(30, 41, 59);
    private static final Color BG_INPUT     = new Color(51, 65, 85);
    private static final Color ACCENT_BLUE  = new Color(56, 189, 248);
    private static final Color ACCENT_GREEN = new Color(52, 211, 153);
    private static final Color ACCENT_AMBER = new Color(251, 191, 36);
    private static final Color ACCENT_RED   = new Color(248, 113, 113);
    private static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    private static final Color TEXT_MUTED   = new Color(148, 163, 184);

    private final GradeManager manager;
    private Student selectedStudent = null;

    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JTextField nameField;
    private JTextField gradeField;
    private JLabel avgLabel, highLabel, lowLabel, gpaLabel, statusLabel;
    private JLabel classAvgLabel, topStudentLabel, passFailLabel;
    private JList<String> gradeList;
    private DefaultListModel<String> gradeListModel;
    private JLabel selectedNameLabel;

    public GradeTrackerGUI(GradeManager manager) {
        this.manager = manager;
        setupFrame();
        buildUI();
        refreshAll();
    }

    private void setupFrame() {
        setTitle("Student Grade Tracker — CodeAlpha Internship Project");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setMinimumSize(new Dimension(950, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout(12, 12));
    }

    private void buildUI() {
        add(buildHeader(),      BorderLayout.NORTH);
        add(buildLeftPanel(),   BorderLayout.WEST);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildRightPanel(),  BorderLayout.EAST);
        add(buildStatusBar(),   BorderLayout.SOUTH);
    }

    // ── Header ────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel panel = cardPanel();
        panel.setBorder(new EmptyBorder(14, 20, 14, 20));
        panel.setLayout(new BorderLayout());

        JLabel title = new JLabel("  Student Grade Tracker");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ACCENT_BLUE);

        JLabel sub = new JLabel("CodeAlpha Internship — Java Project");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(TEXT_MUTED);

        JPanel left = cardPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(title);
        left.add(Box.createVerticalStrut(2));
        left.add(sub);

        JPanel statsRow = cardPanel();
        statsRow.setLayout(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        classAvgLabel   = headerStatLabel("Class Avg: —", ACCENT_BLUE);
        topStudentLabel = headerStatLabel("Top: —", ACCENT_GREEN);
        passFailLabel   = headerStatLabel("Pass/Fail: —", ACCENT_AMBER);
        statsRow.add(classAvgLabel);
        statsRow.add(topStudentLabel);
        statsRow.add(passFailLabel);

        panel.add(left, BorderLayout.WEST);
        panel.add(statsRow, BorderLayout.EAST);
        return panel;
    }

    private JLabel headerStatLabel(String text, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(color);
        return l;
    }

    // ── Left Panel ────────────────────────────────────────────
    private JPanel buildLeftPanel() {
        JPanel panel = cardPanel();
        panel.setPreferredSize(new Dimension(230, 0));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        panel.add(sectionLabel("ADD STUDENT"));
        panel.add(Box.createVerticalStrut(8));
        nameField = styledField("Full name...");
        panel.add(nameField);
        panel.add(Box.createVerticalStrut(8));

        JButton addBtn = accentButton("+ Add Student", ACCENT_GREEN);
        addBtn.addActionListener(e -> addStudent());
        addBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(addBtn);

        panel.add(Box.createVerticalStrut(20));
        panel.add(sectionLabel("ADD GRADE"));
        panel.add(Box.createVerticalStrut(8));
        gradeField = styledField("Score (0-100)...");
        panel.add(gradeField);
        panel.add(Box.createVerticalStrut(8));

        JButton gradeBtn = accentButton("+ Add Grade", ACCENT_BLUE);
        gradeBtn.addActionListener(e -> addGrade());
        gradeBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(gradeBtn);

        panel.add(Box.createVerticalStrut(8));

        JButton clearGradeBtn = accentButton("X Remove Selected Grade", ACCENT_RED);
        clearGradeBtn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        clearGradeBtn.addActionListener(e -> removeSelectedGrade());
        clearGradeBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(clearGradeBtn);

        panel.add(Box.createVerticalStrut(20));
        panel.add(sectionLabel("ACTIONS"));
        panel.add(Box.createVerticalStrut(8));

        JButton removeBtn = accentButton("Remove Student", ACCENT_RED);
        removeBtn.addActionListener(e -> removeStudent());
        removeBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(removeBtn);

        panel.add(Box.createVerticalStrut(8));

        JButton exportBtn = accentButton("Export Report (.txt)", ACCENT_AMBER);
        exportBtn.addActionListener(e -> exportReport());
        exportBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(exportBtn);

        panel.add(Box.createVerticalGlue());
        return panel;
    }

    // ── Center Panel ──────────────────────────────────────────
    private JPanel buildCenterPanel() {
        JPanel panel = cardPanel();
        panel.setLayout(new BorderLayout(0, 10));
        panel.setBorder(new EmptyBorder(16, 12, 16, 12));

        panel.add(sectionLabel("ALL STUDENTS"), BorderLayout.NORTH);

        String[] cols = {"ID", "Name", "Grades", "Average", "Highest", "Lowest", "Grade", "GPA", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        studentTable = new JTable(tableModel);
        styleTable(studentTable);
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) onStudentSelected();
        });

        JScrollPane scroll = new JScrollPane(studentTable);
        scroll.getViewport().setBackground(BG_CARD);
        scroll.setBorder(BorderFactory.createLineBorder(BG_INPUT, 1));
        panel.add(scroll, BorderLayout.CENTER);

        JPanel sortRow = cardPanel();
        sortRow.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JLabel sortLbl = new JLabel("Sort by:");
        sortLbl.setForeground(TEXT_MUTED);
        sortLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sortRow.add(sortLbl);

        JButton byAvg  = smallButton("Average (High to Low)");
        byAvg.addActionListener(e -> refreshTableWith(manager.getSortedByAverage()));
        JButton byName = smallButton("Name A-Z");
        byName.addActionListener(e -> refreshTableWith(manager.getSortedByName()));
        sortRow.add(byAvg);
        sortRow.add(byName);
        panel.add(sortRow, BorderLayout.SOUTH);

        return panel;
    }

    // ── Right Panel ───────────────────────────────────────────
    private JPanel buildRightPanel() {
        JPanel panel = cardPanel();
        panel.setPreferredSize(new Dimension(220, 0));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        panel.add(sectionLabel("STUDENT DETAIL"));
        panel.add(Box.createVerticalStrut(6));

        selectedNameLabel = new JLabel("Select a student");
        selectedNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        selectedNameLabel.setForeground(ACCENT_BLUE);
        selectedNameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(selectedNameLabel);

        panel.add(Box.createVerticalStrut(14));

        avgLabel    = statRow("Average",  "—", ACCENT_BLUE,  panel);
        highLabel   = statRow("Highest",  "—", ACCENT_GREEN, panel);
        lowLabel    = statRow("Lowest",   "—", ACCENT_RED,   panel);
        gpaLabel    = statRow("GPA",      "—", ACCENT_AMBER, panel);
        statusLabel = statRow("Status",   "—", TEXT_PRIMARY, panel);

        panel.add(Box.createVerticalStrut(16));
        panel.add(sectionLabel("GRADES LIST"));
        panel.add(Box.createVerticalStrut(6));

        gradeListModel = new DefaultListModel<>();
        gradeList = new JList<>(gradeListModel);
        gradeList.setBackground(BG_INPUT);
        gradeList.setForeground(TEXT_PRIMARY);
        gradeList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gradeList.setSelectionBackground(new Color(56, 100, 148));
        gradeList.setSelectionForeground(TEXT_PRIMARY);

        // Fix: make grade list focusable and clickable properly
        gradeList.setFocusable(true);
        gradeList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int index = gradeList.locationToIndex(e.getPoint());
                if (index >= 0) {
                    gradeList.setSelectedIndex(index);
                }
            }
        });

        JScrollPane gs = new JScrollPane(gradeList);
        gs.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        gs.setPreferredSize(new Dimension(190, 180));
        gs.setAlignmentX(Component.LEFT_ALIGNMENT);
        gs.setBorder(BorderFactory.createLineBorder(new Color(71, 85, 105), 1));
        panel.add(gs);

        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private JLabel statRow(String label, String value, Color color, JPanel parent) {
        JPanel row = cardPanel();
        row.setLayout(new BorderLayout());
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(label);
        lbl.setForeground(TEXT_MUTED);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JLabel val = new JLabel(value);
        val.setForeground(color);
        val.setFont(new Font("Segoe UI", Font.BOLD, 13));

        row.add(lbl, BorderLayout.WEST);
        row.add(val, BorderLayout.EAST);
        parent.add(row);
        parent.add(Box.createVerticalStrut(6));
        return val;
    }

    // ── Status Bar ────────────────────────────────────────────
    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 4));
        bar.setBackground(BG_CARD);
        JLabel info = new JLabel("Ready  |  Select a student to view details  |  Click a grade in Grades List then click Remove");
        info.setForeground(TEXT_MUTED);
        info.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        bar.add(info);
        return bar;
    }

    // ── Actions ───────────────────────────────────────────────
    private void addStudent() {
        String name = nameField.getText().trim();
        if (name.isEmpty() || name.equals("Full name...")) {
            showError("Please enter a student name.");
            return;
        }
        manager.addStudent(name);
        nameField.setText("");
        nameField.setForeground(TEXT_MUTED);
        nameField.setText("Full name...");
        refreshAll();
        showInfo("Student \"" + name + "\" added successfully.");
    }

    private void addGrade() {
        if (selectedStudent == null) {
            showError("Please click on a student row in the table first.");
            return;
        }
        String text = gradeField.getText().trim();
        if (text.equals("Score (0-100)...") || text.isEmpty()) {
            showError("Please enter a score first.");
            return;
        }
        try {
            double grade = Double.parseDouble(text);
            selectedStudent.addGrade(grade);
            gradeField.setText("");
            gradeField.setForeground(TEXT_MUTED);
            gradeField.setText("Score (0-100)...");
            refreshAll();
            reSelectStudent(selectedStudent.getId());
        } catch (NumberFormatException ex) {
            showError("Enter a valid number (e.g. 85.5)");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void removeSelectedGrade() {
        if (selectedStudent == null) {
            showError("Please click on a student row in the table first.");
            return;
        }
        int idx = gradeList.getSelectedIndex();
        if (idx == -1) {
            showError("Please click on a grade in the GRADES LIST on the right panel first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Remove grade #" + (idx + 1) + " from " + selectedStudent.getName() + "?",
                "Confirm Remove", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            selectedStudent.removeGrade(idx);
            refreshAll();
            reSelectStudent(selectedStudent.getId());
        }
    }

    private void removeStudent() {
        if (selectedStudent == null) {
            showError("Please click on a student row in the table first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Remove student \"" + selectedStudent.getName() + "\" and all their grades?",
                "Confirm Removal", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            manager.removeStudent(selectedStudent.getId());
            selectedStudent = null;
            clearDetailPanel();
            refreshAll();
        }
    }

    private void exportReport() {
        if (manager.getStudentCount() == 0) {
            showError("No students to export.");
            return;
        }
        try {
            String path = ReportExporter.exportReport(manager);
            showInfo("Report saved to:\n" + path);
        } catch (IOException ex) {
            showError("Export failed: " + ex.getMessage());
        }
    }

    // ── Refresh Helpers ───────────────────────────────────────
    private void refreshAll() {
        refreshTableWith(manager.getAllStudents());
        updateHeaderStats();
    }

    private void refreshTableWith(List<Student> students) {
        tableModel.setRowCount(0);
        for (Student s : students) {
            tableModel.addRow(new Object[]{
                s.getId(),
                s.getName(),
                s.getGrades().size() + " grade(s)",
                s.getGrades().isEmpty() ? "—" : String.format("%.2f", s.getAverage()),
                s.getGrades().isEmpty() ? "—" : String.format("%.2f", s.getHighest()),
                s.getGrades().isEmpty() ? "—" : String.format("%.2f", s.getLowest()),
                s.getGrades().isEmpty() ? "—" : s.getLetterGrade(),
                s.getGrades().isEmpty() ? "—" : String.format("%.1f", s.getGPA()),
                s.getGrades().isEmpty() ? "—" : s.getStatus()
            });
        }
    }

    private void updateHeaderStats() {
        classAvgLabel.setText(String.format("Class Avg: %.2f", manager.getClassAverage()));
        Student top = manager.getTopStudent();
        topStudentLabel.setText(top != null ? "Top: " + top.getName() : "Top: —");
        passFailLabel.setText("Pass: " + manager.getPassCount() + "  Fail: " + manager.getFailCount());
    }

    private void onStudentSelected() {
        int row = studentTable.getSelectedRow();
        if (row == -1) return;
        String id = (String) tableModel.getValueAt(row, 0);
        manager.findById(id).ifPresent(s -> {
            selectedStudent = s;
            updateDetailPanel(s);
        });
    }

    private void reSelectStudent(String id) {
        manager.findById(id).ifPresent(s -> {
            selectedStudent = s;
            updateDetailPanel(s);
        });
    }

    private void updateDetailPanel(Student s) {
        selectedNameLabel.setText(s.getName());
        avgLabel.setText(s.getGrades().isEmpty() ? "—" : String.format("%.2f", s.getAverage()));
        highLabel.setText(s.getGrades().isEmpty() ? "—" : String.format("%.2f", s.getHighest()));
        lowLabel.setText(s.getGrades().isEmpty() ? "—" : String.format("%.2f", s.getLowest()));
        gpaLabel.setText(s.getGrades().isEmpty() ? "—" : String.format("%.1f / 4.0", s.getGPA()));
        statusLabel.setText(s.getGrades().isEmpty() ? "—" : s.getStatus());
        statusLabel.setForeground("PASS".equals(s.getStatus()) ? ACCENT_GREEN : ACCENT_RED);

        gradeListModel.clear();
        List<Double> grades = s.getGrades();
        for (int i = 0; i < grades.size(); i++) {
            gradeListModel.addElement(String.format("  #%d  ->  %.2f  [%s]",
                    i + 1, grades.get(i), letterFor(grades.get(i))));
        }
    }

    private void clearDetailPanel() {
        selectedNameLabel.setText("Select a student");
        avgLabel.setText("—");
        highLabel.setText("—");
        lowLabel.setText("—");
        gpaLabel.setText("—");
        statusLabel.setText("—");
        gradeListModel.clear();
    }

    private String letterFor(double grade) {
        if (grade >= 90) return "A";
        if (grade >= 80) return "B";
        if (grade >= 70) return "C";
        if (grade >= 60) return "D";
        return "F";
    }

    // ── UI Helpers ────────────────────────────────────────────
    private JPanel cardPanel() {
        JPanel p = new JPanel();
        p.setBackground(BG_CARD);
        return p;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(TEXT_MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JTextField styledField(String placeholder) {
        JTextField f = new JTextField(placeholder);
        f.setBackground(BG_INPUT);
        f.setForeground(TEXT_MUTED);
        f.setCaretColor(TEXT_PRIMARY);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(71, 85, 105), 1),
                new EmptyBorder(6, 10, 6, 10)));
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (f.getText().equals(placeholder)) {
                    f.setText("");
                    f.setForeground(TEXT_PRIMARY);
                }
            }
            public void focusLost(FocusEvent e) {
                if (f.getText().isEmpty()) {
                    f.setText(placeholder);
                    f.setForeground(TEXT_MUTED);
                }
            }
        });
        return f;
    }

    private JButton accentButton(String text, Color color) {
        JButton b = new JButton(text);
        b.setBackground(BG_INPUT);
        b.setForeground(color);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 1),
                new EmptyBorder(7, 12, 7, 12)));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                b.setBackground(color);
                b.setForeground(BG_DARK);
            }
            public void mouseExited(MouseEvent e) {
                b.setBackground(BG_INPUT);
                b.setForeground(color);
            }
        });
        return b;
    }

    private JButton smallButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(BG_INPUT);
        b.setForeground(TEXT_MUTED);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        b.setBorder(new EmptyBorder(4, 10, 4, 10));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void styleTable(JTable table) {
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_PRIMARY);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(32);
        table.setGridColor(BG_INPUT);
        table.setSelectionBackground(new Color(30, 70, 120));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setShowVerticalLines(false);
        table.getTableHeader().setBackground(BG_INPUT);
        table.getTableHeader().setForeground(ACCENT_BLUE);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        table.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                l.setHorizontalAlignment(CENTER);
                if ("PASS".equals(v))      l.setForeground(ACCENT_GREEN);
                else if ("FAIL".equals(v)) l.setForeground(ACCENT_RED);
                else                       l.setForeground(TEXT_MUTED);
                return l;
            }
        });
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}
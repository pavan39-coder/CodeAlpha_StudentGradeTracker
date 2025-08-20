package grades;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.*;

public class StudentGradeManagerGUI extends JFrame {
    private JTextField nameField, gradeField;
    private JButton addButton, reportButton, saveButton, loadButton, rankButton;
    private JTable table;
    private DefaultTableModel tableModel;

    private ArrayList<String> studentNames = new ArrayList<>();
    private ArrayList<Integer> studentGrades = new ArrayList<>();

    public StudentGradeManagerGUI() {
        setTitle("Student Grade Manager");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Input Panel
        JPanel inputPanel = new JPanel(new FlowLayout());
        inputPanel.add(new JLabel("Name:"));
        nameField = new JTextField(10);
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("Grade:"));
        gradeField = new JTextField(5);
        inputPanel.add(gradeField);

        addButton = new JButton("Add Student");
        inputPanel.add(addButton);

        reportButton = new JButton("Show Report");
        inputPanel.add(reportButton);

        rankButton = new JButton("Show Rankings");
        inputPanel.add(rankButton);

        saveButton = new JButton("Save Data");
        inputPanel.add(saveButton);

        loadButton = new JButton("Load Data");
        inputPanel.add(loadButton);

        // Table for displaying students
        tableModel = new DefaultTableModel(new String[]{"Name", "Grade"}, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        // Layout
        setLayout(new BorderLayout());
        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Action Listeners
        addButton.addActionListener(e -> addStudent());
        reportButton.addActionListener(e -> showReport());
        saveButton.addActionListener(e -> saveData());
        loadButton.addActionListener(e -> loadData());
        rankButton.addActionListener(e -> showRankings());
    }

    private void addStudent() {
        String name = nameField.getText().trim();
        String gradeText = gradeField.getText().trim();

        if (name.isEmpty() || gradeText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both name and grade.");
            return;
        }

        try {
            int grade = Integer.parseInt(gradeText);
            studentNames.add(name);
            studentGrades.add(grade);
            tableModel.addRow(new Object[]{name, grade});

            nameField.setText("");
            gradeField.setText("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid grade (number).");
        }
    }

    private void showReport() {
        if (studentGrades.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No student data available.");
            return;
        }

        int sum = 0, highest = Integer.MIN_VALUE, lowest = Integer.MAX_VALUE;
        int highIndex = 0, lowIndex = 0;

        for (int i = 0; i < studentGrades.size(); i++) {
            int grade = studentGrades.get(i);
            sum += grade;
            if (grade > highest) {
                highest = grade;
                highIndex = i;
            }
            if (grade < lowest) {
                lowest = grade;
                lowIndex = i;
            }
        }

        double average = (double) sum / studentGrades.size();

        String report = "Total Students: " + studentGrades.size() +
                        "\nAverage Score: " + average +
                        "\nHighest Score: " + highest + " (" + studentNames.get(highIndex) + ")" +
                        "\nLowest Score: " + lowest + " (" + studentNames.get(lowIndex) + ")";

        JOptionPane.showMessageDialog(this, report, "Summary Report", JOptionPane.INFORMATION_MESSAGE);
    }

    private void saveData() {
        try (PrintWriter writer = new PrintWriter(new FileWriter("students.txt"))) {
            for (int i = 0; i < studentNames.size(); i++) {
                writer.println(studentNames.get(i) + "," + studentGrades.get(i));
            }
            JOptionPane.showMessageDialog(this, "Data saved successfully to students.txt");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving data: " + e.getMessage());
        }
    }

    private void loadData() {
        studentNames.clear();
        studentGrades.clear();
        tableModel.setRowCount(0);

        try (BufferedReader reader = new BufferedReader(new FileReader("students.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    String name = parts[0];
                    int grade = Integer.parseInt(parts[1]);
                    studentNames.add(name);
                    studentGrades.add(grade);
                    tableModel.addRow(new Object[]{name, grade});
                }
            }
            JOptionPane.showMessageDialog(this, "Data loaded successfully from students.txt");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage());
        }
    }

    private void showRankings() {
        if (studentGrades.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No student data available.");
            return;
        }

        // Create list of (name, grade)
        ArrayList<Student> students = new ArrayList<>();
        for (int i = 0; i < studentNames.size(); i++) {
            students.add(new Student(studentNames.get(i), studentGrades.get(i)));
        }

        // Sort by grade (descending)
        students.sort((s1, s2) -> Integer.compare(s2.grade, s1.grade));

        // Build ranking string
        StringBuilder ranking = new StringBuilder("🏆 Student Rankings:\n");
        int rank = 1;
        for (Student s : students) {
            ranking.append(rank++).append(". ").append(s.name).append(" - ").append(s.grade).append("\n");
        }

        JOptionPane.showMessageDialog(this, ranking.toString(), "Rankings", JOptionPane.INFORMATION_MESSAGE);
    }

    // Helper class for sorting
    static class Student {
        String name;
        int grade;
        Student(String name, int grade) {
            this.name = name;
            this.grade = grade;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentGradeManagerGUI().setVisible(true));
    }
}

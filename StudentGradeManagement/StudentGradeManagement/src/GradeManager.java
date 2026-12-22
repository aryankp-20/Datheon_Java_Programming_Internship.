import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
  GradeManager is the "brain" of the program.
 */
public class GradeManager {

    /** All students live here. ArrayList = a resizable array that keeps insertion order. */
    private final ArrayList<Student> students = new ArrayList<>();

    // ------------------------------------------------------------------
    // Add / search / update
    // ------------------------------------------------------------------

    /**
     * Registers a new student.
     * @throws IllegalArgumentException if the ID is already used, or the ID/name is invalid
     */
    public void addStudent(int studentId, String name) {
        if (findStudentById(studentId) != null) {
            throw new IllegalArgumentException("Student ID " + studentId + " already exists.");
        }
        // The Student constructor itself checks the ID and name.
        students.add(new Student(studentId, name));
    }

    /** Returns the student with this ID, or null if nobody has it. */
    public Student findStudentById(int studentId) {
        for (Student s : students) {
            if (s.getStudentId() == studentId) {
                return s;
            }
        }
        return null;
    }

    /**
     * Adds or updates the marks of one subject for one student.
     * @throws IllegalArgumentException for unknown ID, unknown subject or marks outside 0-100
     */
    public void recordMarks(int studentId, String subject, int marks) {
        Student s = findStudentById(studentId);
        if (s == null) {
            throw new IllegalArgumentException("No student found with ID " + studentId + ".");
        }
        s.setMarks(subject, marks); // Student validates the marks
    }

    /** Returns a read-only view of the list so callers cannot add duplicates behind our back. */
    public List<Student> getAllStudents() {
        return Collections.unmodifiableList(students);
    }

    public int getStudentCount() {
        return students.size();
    }

    // ------------------------------------------------------------------
    // Statistics
    // ------------------------------------------------------------------

    /**
     * Collects every student's average percentage.
     * Students with NO marks yet are skipped, otherwise they would drag the
     * class average down with a fake 0.
     */
    private List<Double> collectAverages() {
        List<Double> averages = new ArrayList<>();
        for (Student s : students) {
            if (s.getSubjectsRecorded() > 0) {
                averages.add(s.getAveragePercentage());
            }
        }
        return averages;
    }

    /** Collects every recorded mark for one subject (students missing it are skipped). */
    private List<Double> collectSubjectMarks(String subject) {
        List<Double> marks = new ArrayList<>();
        for (Student s : students) {
            Integer m = s.getMarks(subject);
            if (m != null) {
                marks.add((double) m);
            }
        }
        return marks;
    }

    /** Mean of a list of numbers. Returns 0 for an empty list. */
    private static double average(List<Double> values) {
        if (values.isEmpty()) {
            return 0.0;
        }
        double sum = 0;
        for (double v : values) {
            sum += v;
        }
        return sum / values.size();
    }

    /**
     * Median = the middle value once the numbers are sorted.
     * Odd count  -> the single middle number.
     * Even count -> the mean of the two middle numbers.
     * Returns 0 for an empty list.
     */
    private static double median(List<Double> values) {
        if (values.isEmpty()) {
            return 0.0;
        }
        List<Double> sorted = new ArrayList<>(values); // copy: do not reorder the original
        Collections.sort(sorted);
        int n = sorted.size();
        int mid = n / 2;
        if (n % 2 == 1) {
            return sorted.get(mid);
        }
        return (sorted.get(mid - 1) + sorted.get(mid)) / 2.0;
    }

    /** Class average of the students' average percentages. */
    public double getClassAverage() {
        return average(collectAverages());
    }

    /** Class median of the students' average percentages. */
    public double getClassMedian() {
        return median(collectAverages());
    }

    public double getSubjectAverage(String subject) {
        return average(collectSubjectMarks(subject));
    }

    public double getSubjectMedian(String subject) {
        return median(collectSubjectMarks(subject));
    }

    // ------------------------------------------------------------------
    // Reports (these return Strings; Main decides when to print them)
    // ------------------------------------------------------------------

    /** Table listing every student on one line. */
    public String generateStudentTable() {
        if (students.isEmpty()) {
            return "No students registered yet.";
        }
        StringBuilder sb = new StringBuilder();
        String header = String.format("%-5s %-20s %6s %8s %8s %9s %7s %8s %5s",
                "ID", "Name", "Math", "Science", "English", "Computer", "Total", "Avg %", "GPA");
        sb.append(header).append("\n");
        sb.append("-".repeat(header.length())).append("\n");
        for (Student s : students) {
            sb.append(String.format("%-5d %-20s %6s %8s %8s %9s %7d %8s %5s",
                    s.getStudentId(),
                    shorten(s.getName(), 20),
                    marksText(s, "Math"), marksText(s, "Science"),
                    marksText(s, "English"), marksText(s, "Computer"),
                    s.getTotalMarks(),
                    s.getSubjectsRecorded() == 0 ? "N/A" : String.format("%.2f", s.getAveragePercentage()),
                    s.getSubjectsRecorded() == 0 ? "N/A" : String.format("%.1f", s.getGpa())));
            sb.append("\n");
        }
        return sb.toString();
    }

    /** Class average / median, overall and per subject. */
    public String generateClassStatistics() {
        if (collectAverages().isEmpty()) {
            return "No marks recorded yet, so statistics cannot be calculated.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Students with marks : %d of %d%n", collectAverages().size(), students.size()));
        sb.append(String.format("Class average (Avg %%): %.2f%n", getClassAverage()));
        sb.append(String.format("Class median  (Avg %%): %.2f%n%n", getClassMedian()));

        String header = String.format("%-10s %9s %9s %9s %9s", "Subject", "Average", "Median", "Highest", "Lowest");
        sb.append(header).append("\n");
        sb.append("-".repeat(header.length())).append("\n");
        for (String subject : Student.SUBJECTS) {
            List<Double> marks = collectSubjectMarks(subject);
            if (marks.isEmpty()) {
                sb.append(String.format("%-10s %9s%n", subject, "no data"));
            } else {
                sb.append(String.format("%-10s %9.2f %9.2f %9.0f %9.0f%n", subject,
                        getSubjectAverage(subject), getSubjectMedian(subject),
                        Collections.max(marks), Collections.min(marks)));
            }
        }
        return sb.toString();
    }

    /**
     * Individual report card for one student.
     * @throws IllegalArgumentException if the ID does not exist
     */
    public String generateReportCard(int studentId) {
        Student s = findStudentById(studentId);
        if (s == null) {
            throw new IllegalArgumentException("No student found with ID " + studentId + ".");
        }
        String line = "=".repeat(52);
        StringBuilder sb = new StringBuilder();
        sb.append(line).append("\n");
        sb.append("                 STUDENT REPORT CARD\n");
        sb.append(line).append("\n");
        sb.append(String.format("Student ID : %d%n", s.getStudentId()));
        sb.append(String.format("Name       : %s%n", s.getName()));
        sb.append("-".repeat(52)).append("\n");
        sb.append(String.format("%-10s %8s %7s %12s%n", "Subject", "Marks", "Grade", "Class Avg"));
        sb.append("-".repeat(52)).append("\n");
        for (String subject : Student.SUBJECTS) {
            Integer m = s.getMarks(subject);
            if (m == null) {
                sb.append(String.format("%-10s %8s %7s %12.2f%n", subject, "N/A", "-", getSubjectAverage(subject)));
            } else {
                sb.append(String.format("%-10s %8d %7s %12.2f%n", subject, m,
                        Student.letterGradeFor(m), getSubjectAverage(subject)));
            }
        }
        sb.append("-".repeat(52)).append("\n");
        sb.append(String.format("Total Marks        : %d / %d%n", s.getTotalMarks(), Student.MAX_TOTAL));
        if (s.getSubjectsRecorded() == 0) {
            sb.append("Average Percentage : N/A (no marks recorded)\n");
            sb.append("GPA                : N/A\n");
        } else {
            sb.append(String.format("Average Percentage : %.2f%%%n", s.getAveragePercentage()));
            sb.append(String.format("GPA (assumed 4.0)  : %.1f   Overall Grade: %s%n", s.getGpa(), s.getLetterGrade()));
            sb.append(String.format("Class Rank         : %d of %d%n", rankOf(s), collectAverages().size()));
        }
        if (!s.hasAllMarks()) {
            sb.append("NOTE: Some subjects have no marks yet; the total is out of 400\n");
            sb.append("      but the average only uses the recorded subjects.\n");
        }
        sb.append(line).append("\n");
        return sb.toString();
    }

    /** Rank 1 = highest average percentage. Ties share the same rank. */
    private int rankOf(Student target) {
        int rank = 1;
        for (Student other : students) {
            if (other.getSubjectsRecorded() > 0
                    && other.getAveragePercentage() > target.getAveragePercentage()) {
                rank++;
            }
        }
        return rank;
    }

    /** "88" or "-" when the subject has no marks. */
    private static String marksText(Student s, String subject) {
        Integer m = s.getMarks(subject);
        return m == null ? "-" : String.valueOf(m);
    }

    /** Cuts long names so the table columns stay aligned. */
    private static String shorten(String text, int maxLength) {
        return text.length() <= maxLength ? text : text.substring(0, maxLength - 1) + ".";
    }

    // ------------------------------------------------------------------
    // CSV import
    // ------------------------------------------------------------------

    /**
     *
     */
    public List<String> loadFromCsv(String filePath) throws IOException {
        List<String> warnings = new ArrayList<>();
        int imported = 0;

        // try-with-resources closes the file automatically, even if an error happens.
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine();          // first line = header
            if (line == null) {
                warnings.add("CSV file is empty.");
                return warnings;
            }
            // Some editors (e.g. Excel) put an invisible BOM character at the start of the file.
            line = line.replace("﻿", "");
            if (!line.trim().toLowerCase().startsWith("student_id")) {
                warnings.add("Line 1: header not recognised; treating it as a header anyway.");
            }

            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;                          // ignore blank lines
                }
                String problem = importCsvRow(line, lineNumber, warnings);
                if (problem != null) {
                    warnings.add("Line " + lineNumber + " skipped: " + problem);
                } else {
                    imported++;
                }
            }
        }
        warnings.add(0, "CSV import finished: " + imported + " student(s) loaded.");
        return warnings;
    }

    /**
     * Handles ONE csv line. Returns null on success, or a text describing why
     * the whole row had to be skipped.
     */
    private String importCsvRow(String line, int lineNumber, List<String> warnings) {
        // split(",", -1) keeps trailing empty columns, so "101,Aarav,,," is detected as 6 columns.
        String[] parts = line.split(",", -1);
        int expectedColumns = 2 + Student.SUBJECTS.length;
        if (parts.length != expectedColumns) {
            return "expected " + expectedColumns + " columns but found " + parts.length + " -> \"" + line + "\"";
        }

        int id;
        try {
            id = Integer.parseInt(parts[0].trim());
        } catch (NumberFormatException e) {
            return "student_id \"" + parts[0].trim() + "\" is not a whole number";
        }

        // Create the student through addStudent(), so ALL the normal rules
        // (positive ID, unique ID, non-empty name) apply to CSV rows too.
        try {
            addStudent(id, parts[1]);
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }

        // Marks: columns 2..5 correspond to Student.SUBJECTS[0..3]
        for (int i = 0; i < Student.SUBJECTS.length; i++) {
            String subject = Student.SUBJECTS[i];
            String text = parts[2 + i].trim();
            if (text.isEmpty()) {
                warnings.add("Line " + lineNumber + ": " + subject + " marks missing for student " + id + " (left blank).");
                continue;
            }
            try {
                recordMarks(id, subject, Integer.parseInt(text));
            } catch (NumberFormatException e) {
                warnings.add("Line " + lineNumber + ": " + subject + " marks \"" + text
                        + "\" is not a whole number for student " + id + " (left blank).");
            } catch (IllegalArgumentException e) {
                warnings.add("Line " + lineNumber + ": " + subject + " marks " + text
                        + " rejected for student " + id + " - " + e.getMessage() + " (left blank).");
            }
        }
        return null;
    }
}

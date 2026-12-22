import java.util.HashMap;
import java.util.Map;

/**
 * Student represents ONE student: an ID, a name and subject-wise marks.
 *
 * OOP idea used here: ENCAPSULATION.
 * All fields are private, so other classes can only change them through
 * methods (setters) that check the data first. That is how we guarantee
 * that marks are always between 0 and 100.
 */
public class Student {

    // ------------------------------------------------------------------
    // Shared (static) configuration - belongs to the class, not to one student
    // ------------------------------------------------------------------

    /** The four subjects in the assignment. Order here = order in reports. */
    public static final String[] SUBJECTS = {"Math", "Science", "English", "Computer"};

    public static final int MIN_MARKS = 0;
    public static final int MAX_MARKS = 100;

    /** Total marks possible when every subject is recorded (4 x 100 = 400). */
    public static final int MAX_TOTAL = SUBJECTS.length * MAX_MARKS;

    /*
     * GPA CONVERSION RULE  (CONFIGURABLE - edit these two arrays to change it)
     *
     * IMPORTANT: The assignment does NOT give an official GPA scale.
     * The values below are an ASSUMED, commonly used 4.0 scale chosen only so
     * the program can show a GPA. It is NOT an official institutional GPA.
     *
     * How it works: the first threshold that the average percentage reaches
     * decides the grade. Thresholds must be listed from highest to lowest.
     *
     *   average >= 90  -> 4.0 (A)
     *   average >= 80  -> 3.0 (B)
     *   average >= 70  -> 2.0 (C)
     *   average >= 60  -> 1.0 (D)
     *   otherwise      -> 0.0 (F)
     */
    private static final double[] GPA_MIN_PERCENT = {90, 80, 70, 60, 0};
    private static final double[] GPA_POINTS      = {4.0, 3.0, 2.0, 1.0, 0.0};
    private static final String[] GPA_LETTERS     = {"A", "B", "C", "D", "F"};

    // ------------------------------------------------------------------
    // Private attributes (instance data - each Student has its own copy)
    // ------------------------------------------------------------------

    private final int studentId;              // never changes after creation
    private String name;
    private final Map<String, Integer> grades; // subject name -> marks

    // ------------------------------------------------------------------
    // Constructors
    // ------------------------------------------------------------------

    /** Creates a student with no marks recorded yet. */
    public Student(int studentId, String name) {
        if (studentId <= 0) {
            throw new IllegalArgumentException("Student ID must be a positive number.");
        }
        this.studentId = studentId;
        this.name = cleanName(name);   // same validation helper the setter uses
        this.grades = new HashMap<>();
    }

    /** Creates a student and copies an existing subject -> marks map into it. */
    public Student(int studentId, String name, Map<String, Integer> initialGrades) {
        this(studentId, name);         // call the first constructor
        for (Map.Entry<String, Integer> entry : initialGrades.entrySet()) {
            checkMarks(entry.getKey(), entry.getValue()); // validates every mark
            grades.put(entry.getKey(), entry.getValue());
        }
    }

    // ------------------------------------------------------------------
    // Getters and setters
    // ------------------------------------------------------------------

    public int getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    /** Sets the name. Rejects null or blank names. */
    public void setName(String name) {
        this.name = cleanName(name);
    }

    /** Shared by the constructor and setName(): validates and trims a name. */
    private static String cleanName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name cannot be empty.");
        }
        return name.trim();
    }

    /**
     * Returns the marks for a subject, or null if none recorded yet.
     * (Integer, not int, so that "no marks" can be represented by null.)
     */
    public Integer getMarks(String subject) {
        return grades.get(subject);
    }

    /** Returns a COPY of the grades map so outsiders cannot bypass validation. */
    public Map<String, Integer> getGrades() {
        return new HashMap<>(grades);
    }

    /**
     * Adds or updates the marks for one subject.
     * put() on a HashMap adds the key if it is new, or replaces the old value
     * if the key already exists - so one method does both "record" and "update".
     */
    public void setMarks(String subject, int marks) {
        checkMarks(subject, marks);
        grades.put(subject, marks);
    }

    /** The ONE place where subject and marks are validated. Throws if invalid. */
    private static void checkMarks(String subject, int marks) {
        if (!isValidSubject(subject)) {
            throw new IllegalArgumentException("Unknown subject: " + subject);
        }
        if (marks < MIN_MARKS || marks > MAX_MARKS) {
            throw new IllegalArgumentException(
                    "Marks must be between " + MIN_MARKS + " and " + MAX_MARKS + ".");
        }
    }

    /** True if the subject is one of the four known subjects. */
    public static boolean isValidSubject(String subject) {
        for (String s : SUBJECTS) {
            if (s.equals(subject)) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------
    // Calculations
    // ------------------------------------------------------------------

    /** How many subjects have marks recorded (0 to 4). */
    public int getSubjectsRecorded() {
        return grades.size();
    }

    /** True when all four subjects have marks. */
    public boolean hasAllMarks() {
        return grades.size() == SUBJECTS.length;
    }

    /** Sum of all recorded marks (out of 400 when all four are recorded). */
    public int getTotalMarks() {
        int total = 0;
        for (int marks : grades.values()) {
            total += marks;
        }
        return total;
    }

    /**
     * Average percentage over the subjects that have marks.
     * Each subject is out of 100, so the average of the marks IS a percentage.
     * Returns 0 if no marks are recorded (check getSubjectsRecorded() first
     * if you need to tell "no data" apart from a real 0).
     */
    public double getAveragePercentage() {
        if (grades.isEmpty()) {
            return 0.0;
        }
        return (double) getTotalMarks() / grades.size();
    }

    /** GPA on the ASSUMED 4.0 scale described at the top of this class. */
    public double getGpa() {
        return GPA_POINTS[gradeIndex(getAveragePercentage())];
    }

    /** Letter grade (A-F) for the overall average, using the same assumed scale. */
    public String getLetterGrade() {
        return GPA_LETTERS[gradeIndex(getAveragePercentage())];
    }

    /** Letter grade for a single subject's marks (same assumed scale). */
    public static String letterGradeFor(int marks) {
        return GPA_LETTERS[gradeIndex(marks)];
    }

    /** Finds which row of the GPA scale a percentage falls into. */
    private static int gradeIndex(double percent) {
        for (int i = 0; i < GPA_MIN_PERCENT.length; i++) {
            if (percent >= GPA_MIN_PERCENT[i]) {
                return i;
            }
        }
        return GPA_MIN_PERCENT.length - 1; // safety net (should not be reached)
    }

    @Override
    public String toString() {
        return "Student{id=" + studentId + ", name=" + name + ", grades=" + grades + "}";
    }
}

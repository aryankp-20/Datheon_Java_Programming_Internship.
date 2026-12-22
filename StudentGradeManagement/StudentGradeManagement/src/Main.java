import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

/**
 * Main contains the menu and talks to the user.
 * It never does calculations itself - it asks GradeManager to do them.
 */
public class Main {

    /** Default CSV location, relative to the project folder (where you run the program). */
    private static final String DEFAULT_CSV = "data/sample_student_grades.csv";

    // One Scanner for the whole program (creating several on System.in causes problems).
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        GradeManager manager = new GradeManager();

        // Optional: java Main path/to/file.csv  overrides the default file.
        String csvPath = (args.length > 0) ? args[0] : findDefaultCsv();
        loadCsv(manager, csvPath);

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice (1-7): ");
            System.out.println();
            switch (choice) {
                case 1:
                    addStudent(manager);
                    break;
                case 2:
                    recordMarks(manager);
                    break;
                case 3:
                    System.out.println(manager.generateStudentTable());
                    break;
                case 4:
                    searchStudent(manager);
                    break;
                case 5:
                    System.out.println(manager.generateClassStatistics());
                    break;
                case 6:
                    printReportCard(manager);
                    break;
                case 7:
                    running = false;
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number from 1 to 7.");
            }
        }
        scanner.close();
    }

    // ------------------------------------------------------------------
    // Menu and input helpers
    // ------------------------------------------------------------------

    private static void printMenu() {
        System.out.println();
        System.out.println(" Student Grade Management System ");
        System.out.println("1. Add Student");
        System.out.println("2. Record / Update Marks");
        System.out.println("3. View All Students");
        System.out.println("4. Search Student by ID");
        System.out.println("5. Calculate Class Average and Median");
        System.out.println("6. Generate Individual Report Card");
        System.out.println("7. Exit");
      
    }

    /**
     * Keeps asking until the user types a whole number.
     * This is why typing "abc" never crashes the program.
     * If input ends (e.g. piped input runs out) we exit cleanly.
     */
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                System.out.println("\nNo more input. Exiting.");
                System.exit(0);
            }
            String text = scanner.nextLine().trim();
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("  Invalid input: please enter a whole number.");
            }
        }
    }

    /** Reads one line of text (used for names). */
    private static String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            System.out.println("\nNo more input. Exiting.");
            System.exit(0);
        }
        return scanner.nextLine();
    }

    // ------------------------------------------------------------------
    // One method per menu option
    // ------------------------------------------------------------------

    private static void addStudent(GradeManager manager) {
        int id = readInt("Enter new student ID: ");
        String name = readLine("Enter student name: ");
        try {
            manager.addStudent(id, name);
            System.out.println("Student added successfully. Use option 2 to record marks.");
        } catch (IllegalArgumentException e) {
            // Duplicate ID, empty name or non-positive ID all end up here.
            System.out.println("Could not add student: " + e.getMessage());
        }
    }

    private static void recordMarks(GradeManager manager) {
        int id = readInt("Enter student ID: ");
        Student student = manager.findStudentById(id);
        if (student == null) {
            System.out.println("No student found with ID " + id + ".");
            return;
        }
        System.out.println("Student: " + student.getName());
        for (int i = 0; i < Student.SUBJECTS.length; i++) {
            System.out.println("  " + (i + 1) + ". " + Student.SUBJECTS[i]);
        }
        int all = Student.SUBJECTS.length + 1;
        System.out.println("  " + all + ". All subjects");
        int choice = readInt("Choose subject (1-" + all + "): ");

        if (choice == all) {
            // Enter every subject one after another.
            for (String subject : Student.SUBJECTS) {
                askAndSaveMarks(manager, id, subject);
            }
        } else if (choice >= 1 && choice <= Student.SUBJECTS.length) {
            askAndSaveMarks(manager, id, Student.SUBJECTS[choice - 1]);
        } else {
            System.out.println("Invalid subject choice.");
        }
    }

    /** Asks for marks until a valid 0-100 value is saved. */
    private static void askAndSaveMarks(GradeManager manager, int id, String subject) {
        while (true) {
            int marks = readInt("Enter " + subject + " marks (0-100): ");
            try {
                manager.recordMarks(id, subject, marks);
                System.out.println("  Saved: " + subject + " = " + marks);
                return;
            } catch (IllegalArgumentException e) {
                System.out.println("  " + e.getMessage() + " Try again.");
            }
        }
    }

    private static void searchStudent(GradeManager manager) {
        int id = readInt("Enter student ID to search: ");
        Student s = manager.findStudentById(id);
        if (s == null) {
            System.out.println("No student found with ID " + id + ".");
            return;
        }
        System.out.println("ID    : " + s.getStudentId());
        System.out.println("Name  : " + s.getName());
        for (String subject : Student.SUBJECTS) {
            Integer m = s.getMarks(subject);
            System.out.println(String.format("%-9s: %s", subject, m == null ? "not recorded" : m));
        }
        System.out.println(String.format("Total : %d / %d", s.getTotalMarks(), Student.MAX_TOTAL));
    }

    private static void printReportCard(GradeManager manager) {
        int id = readInt("Enter student ID: ");
        try {
            System.out.println(manager.generateReportCard(id));
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // CSV loading at start-up
    // ------------------------------------------------------------------

    /** Looks for the CSV in the project folder, or one level up (if run from inside src/). */
    private static String findDefaultCsv() {
        if (new File(DEFAULT_CSV).exists()) {
            return DEFAULT_CSV;
        }
        if (new File("../" + DEFAULT_CSV).exists()) {
            return "../" + DEFAULT_CSV;
        }
        return DEFAULT_CSV; // not found; loadCsv will report it
    }

    private static void loadCsv(GradeManager manager, String path) {
        System.out.println("Loading students from: " + path);
        try {
            List<String> messages = manager.loadFromCsv(path);
            for (String message : messages) {
                System.out.println("  " + message);
            }
        } catch (IOException e) {
            System.out.println("  Could not read CSV file (" + e.getMessage() + ").");
            System.out.println("  Starting with an empty student list.");
        }
    }
}

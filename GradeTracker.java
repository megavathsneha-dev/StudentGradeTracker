
import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

public class GradeTracker {

    public static ArrayList<Student> students = new ArrayList<>();
    private static final String FILE_NAME = "students.txt";

    // Load student records from file
    public static void loadStudents() {
        students.clear();

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",", -1);

                if (data.length != 7) {
                    continue;
                }

                try {
                    String id = data[0].trim();
                    String name = data[1].trim();

                    int[] marks = new int[5];

                    for (int i = 0; i < 5; i++) {
                        marks[i] = Integer.parseInt(data[i + 2].trim());
                    }

                    students.add(new Student(id, name, marks));

                }  catch (IllegalArgumentException e)  {
                    System.out.println("Skipping invalid record: " + line);
                }
            }

        } catch (IOException e) {
            System.out.println("Error loading records: " + e.getMessage());
        }
    }

    // Save all records to file
    public static void saveRecords() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {

            for (Student student : students) {
                writer.print(student.getId() + ",");
                writer.print(student.getName());

                for (int mark : student.getMarks()) {
                    writer.print("," + mark);
                }

                writer.println();
            }

        } catch (IOException e) {
            System.out.println("Error saving records: " + e.getMessage());
        }
    }

    // Add student
    public static boolean addStudent(Student student) {
        for (Student s : students) {
            if (s.getId().equalsIgnoreCase(student.getId())) {
                return false;
            }
        }

        students.add(student);
        saveRecords();
        return true;
    }

    // Search student by ID
    public static Student searchStudent(String id) {
        for (Student student : students) {
            if (student.getId().equalsIgnoreCase(id)) {
                return student;
            }
        }

        return null;
    }

    // Update student
    public static boolean updateStudent(String id, String name, int[] marks) {
        Student oldStudent = searchStudent(id);

        if (oldStudent == null) {
            return false;
        }

        int index = students.indexOf(oldStudent);

        students.set(index, new Student(id, name, marks));
        saveRecords();

        return true;
    }

    // Delete student
    public static boolean deleteStudent(String id) {
        Student student = searchStudent(id);

        if (student == null) {
            return false;
        }

        students.remove(student);
        saveRecords();

        return true;
    }

    // Calculate class average
    public static double getClassAverage() {
        if (students.isEmpty()) {
            return 0;
        }

        double total = 0;

        for (Student student : students) {
            total += student.calculateAverage();
        }

        return total / students.size();
    }

    // Find highest-scoring student
    public static Student getTopStudent() {
        if (students.isEmpty()) {
            return null;
        }

        Student top = students.get(0);

        for (Student student : students) {
            if (student.calculateAverage() > top.calculateAverage()) {
                top = student;
            }
        }

        return top;
    }

    // Console application
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        loadStudents();

        while (true) {
            System.out.println("\n========== STUDENT GRADE TRACKER ==========");
            System.out.println("1. Add Student");
            System.out.println("2. View All Students");
            System.out.println("3. Search Student");
            System.out.println("4. Update Student");
            System.out.println("5. Delete Student");
            System.out.println("6. Generate Report");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");

            int choice;

            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid number.");
                continue;
            }

            switch (choice) {
                case 1:
                    addStudentMenu(sc);
                    break;

                case 2:
                    viewStudents();
                    break;

                case 3:
                    System.out.print("Enter Student ID: ");
                    Student found = searchStudent(sc.nextLine());

                    if (found != null) {
                        found.displayDetails();
                    } else {
                        System.out.println("Student not found.");
                    }
                    break;

                case 4:
                    updateStudentMenu(sc);
                    break;

                case 5:
                    System.out.print("Enter Student ID: ");
                    if (deleteStudent(sc.nextLine())) {
                        System.out.println("Student deleted successfully.");
                    } else {
                        System.out.println("Student not found.");
                    }
                    break;

                case 6:
                    generateReport();
                    break;

                case 7:
                    saveRecords();
                    System.out.println("Thank you for using Student Grade Tracker!");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private static void addStudentMenu(Scanner sc) {
        try {
            System.out.print("Enter Student ID: ");
            String id = sc.nextLine().trim();

            System.out.print("Enter Student Name: ");
            String name = sc.nextLine().trim();

            int[] marks = readMarks(sc);

            Student student = new Student(id, name, marks);

            if (addStudent(student)) {
                System.out.println("Student added successfully!");
            } else {
                System.out.println("Student ID already exists.");
            }

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void updateStudentMenu(Scanner sc) {
        System.out.print("Enter Student ID to update: ");
        String id = sc.nextLine().trim();

        if (searchStudent(id) == null) {
            System.out.println("Student not found.");
            return;
        }

        try {
            System.out.print("Enter New Student Name: ");
            String name = sc.nextLine().trim();

            int[] marks = readMarks(sc);

            updateStudent(id, name, marks);
            System.out.println("Student updated successfully!");

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private static int[] readMarks(Scanner sc) {
        String[] subjects = {
            "Java", "Python", "DBMS", "OS", "Networks"
        };

        int[] marks = new int[5];

        for (int i = 0; i < 5; i++) {
            System.out.print("Enter " + subjects[i] + " marks (0-100): ");

            marks[i] = Integer.parseInt(sc.nextLine());

            if (marks[i] < 0 || marks[i] > 100) {
                throw new IllegalArgumentException(
                    "Marks must be between 0 and 100."
                );
            }
        }

        return marks;
    }

    private static void viewStudents() {
        if (students.isEmpty()) {
            System.out.println("No student records available.");
            return;
        }

        for (Student student : students) {
            student.displayDetails();
            System.out.println("-----------------------------------");
        }
    }

    private static void generateReport() {
        if (students.isEmpty()) {
            System.out.println("No records available for report.");
            return;
        }

        System.out.println("\n========== CLASS REPORT ==========");
        System.out.println("Total Students: " + students.size());
        System.out.printf("Class Average: %.2f%n", getClassAverage());

        Student top = getTopStudent();

        System.out.println("Top Student: " + top.getName());
        System.out.printf("Top Average: %.2f%n", top.calculateAverage());

        System.out.println("\nStudent Performance:");

        for (Student student : students) {
            System.out.printf(
                "%s | %s | Average: %.2f | Grade: %s%n",
                student.getId(),
                student.getName(),
                student.calculateAverage(),
                student.calculateGrade()
            );
        }
    }
}
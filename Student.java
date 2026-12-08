
import java.util.Arrays;

public class Student {
    private final String id;
    private final String name;
    private final int[] marks;

    public Student(String id, String name, int[] marks) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name cannot be empty.");
        }
        if (marks == null || marks.length != 5) {
            throw new IllegalArgumentException("Exactly five subject marks are required.");
        }

        for (int mark : marks) {
            if (mark < 0 || mark > 100) {
                throw new IllegalArgumentException("Marks must be between 0 and 100.");
            }
        }

        this.id = id.trim();
        this.name = name.trim();
        this.marks = Arrays.copyOf(marks, marks.length);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getMark(int index) {
        return marks[index];
    }

    public int[] getMarks() {
        return Arrays.copyOf(marks, marks.length);
    }

    public int calculateTotal() {
        int total = 0;
        for (int mark : marks) {
            total += mark;
        }
        return total;
    }

    public double calculateAverage() {
        return calculateTotal() / (double) marks.length;
    }

    public int getHighest() {
        int highest = marks[0];
        for (int mark : marks) {
            highest = Math.max(highest, mark);
        }
        return highest;
    }

    public int getLowest() {
        int lowest = marks[0];
        for (int mark : marks) {
            lowest = Math.min(lowest, mark);
        }
        return lowest;
    }

    public String calculateGrade() {
        double average = calculateAverage();

        if (average >= 90) return "A+";
        if (average >= 80) return "A";
        if (average >= 70) return "B";
        if (average >= 60) return "C";
        if (average >= 50) return "D";
        return "F";
    }

    public void displayDetails() {
        System.out.println("\nStudent ID: " + id);
        System.out.println("Student Name: " + name);
        System.out.println("Total Marks: " + calculateTotal());
        System.out.printf("Average: %.2f%n", calculateAverage());
        System.out.println("Highest Mark: " + getHighest());
        System.out.println("Lowest Mark: " + getLowest());
        System.out.println("Grade: " + calculateGrade());
    }
}
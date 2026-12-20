import exception.DuplicateStudentException;
import exception.StudentNotFoundException;
import model.Student;
import service.StudentManager;

import java.util.List;
import java.util.Scanner;
import java.util.Set;

/**
 * Console-based entry point for the Student Management System.
 * Provides a menu-driven CLI with input validation and exception handling.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final StudentManager manager = new StudentManager();

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("   Codomax Student Management System");
        System.out.println("==========================================");

        boolean running = true;
        try {
            while (running) {
                printMenu();
                int choice = readInt("Enter your choice (1-7): ");

                switch (choice) {
                    case 1:
                        handleAddStudent();
                        break;
                    case 2:
                        handleViewAllStudents();
                        break;
                    case 3:
                        handleSearchStudent();
                        break;
                    case 4:
                        handleUpdateStudent();
                        break;
                    case 5:
                        handleDeleteStudent();
                        break;
                    case 6:
                        handleViewUniqueCourses();
                        break;
                    case 7:
                        manager.saveToFile();
                        System.out.println("Records saved to students.csv. Exiting... Goodbye!");
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice. Please select an option between 1 and 7.");
                }
            }
        } finally {
            scanner.close();
        }
    }

    private static void printMenu() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("1. Add Student");
        System.out.println("2. View All Students");
        System.out.println("3. Search Student (by ID or Name)");
        System.out.println("4. Update Student Record");
        System.out.println("5. Delete Student");
        System.out.println("6. View Unique Courses / Departments");
        System.out.println("7. Save & Exit");
    }

    private static void handleAddStudent() {
        System.out.println("\n--- Add New Student ---");
        int id = readPositiveInt("Enter Student ID: ");
        String name = readNonEmptyString("Enter Full Name: ");
        int age = readIntInRange("Enter Age (15-100): ", 15, 100);
        String course = readNonEmptyString("Enter Course / Department: ");
        String email = readValidEmail("Enter Email: ");
        double gpa = readDoubleInRange("Enter GPA (0.0 - 4.0): ", 0.0, 4.0);

        try {
            manager.addStudent(id, name, age, course, email, gpa);
            System.out.println("Student added successfully!");
        } catch (DuplicateStudentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void handleViewAllStudents() {
        System.out.println("\n--- All Registered Students ---");
        List<Student> students = manager.getAllStudents();
        if (students.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }
        printStudentTable(students);
    }

    private static void handleSearchStudent() {
        System.out.println("\n--- Search Student ---");
        System.out.println("1. Search by ID");
        System.out.println("2. Search by Name");
        int option = readInt("Choose search method (1-2): ");

        try {
            if (option == 1) {
                int id = readPositiveInt("Enter Student ID: ");
                Student student = manager.searchStudent(id);
                printStudentTable(List.of(student));
            } else if (option == 2) {
                String name = readNonEmptyString("Enter Student Name (or part of name): ");
                List<Student> matches = manager.searchStudent(name);
                printStudentTable(matches);
            } else {
                System.out.println("Invalid search option.");
            }
        } catch (StudentNotFoundException e) {
            System.out.println("Not Found: " + e.getMessage());
        }
    }

    private static void handleUpdateStudent() {
        System.out.println("\n--- Update Student Record ---");
        int id = readPositiveInt("Enter Student ID to update: ");

        try {
            Student existing = manager.searchStudent(id);
            System.out.println("Current Record: " + existing);
            System.out.println("(Press Enter to keep the current value)");

            System.out.print("New Name [" + existing.getName() + "]: ");
            String newName = scanner.nextLine().trim();

            System.out.print("New Age [" + existing.getAge() + "]: ");
            String ageInput = scanner.nextLine().trim();
            Integer newAge = null;
            if (!ageInput.isEmpty()) {
                try {
                    int parsedAge = Integer.parseInt(ageInput);
                    if (parsedAge < 15 || parsedAge > 100) {
                        System.out.println("Invalid age (must be 15-100). Keeping existing age.");
                    } else {
                        newAge = parsedAge;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number format for age. Keeping existing age.");
                }
            }

            System.out.print("New Course [" + existing.getCourse() + "]: ");
            String newCourse = scanner.nextLine().trim();

            System.out.print("New Email [" + existing.getEmail() + "]: ");
            String newEmail = scanner.nextLine().trim();
            if (!newEmail.isEmpty() && (!newEmail.contains("@") || !newEmail.contains("."))) {
                System.out.println("Invalid email format. Keeping existing email.");
                newEmail = "";
            }

            System.out.print("New GPA [" + String.format("%.2f", existing.getGpa()) + "]: ");
            String gpaInput = scanner.nextLine().trim();
            Double newGpa = null;
            if (!gpaInput.isEmpty()) {
                try {
                    double parsedGpa = Double.parseDouble(gpaInput);
                    if (parsedGpa < 0.0 || parsedGpa > 4.0) {
                        System.out.println("Invalid GPA (must be 0.0-4.0). Keeping existing GPA.");
                    } else {
                        newGpa = parsedGpa;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number format for GPA. Keeping existing GPA.");
                }
            }

            manager.updateStudent(id, newName, newAge, newCourse, newEmail, newGpa);
            System.out.println("Student record updated successfully!");
        } catch (StudentNotFoundException | DuplicateStudentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void handleDeleteStudent() {
        System.out.println("\n--- Delete Student ---");
        int id = readPositiveInt("Enter Student ID to delete: ");

        try {
            Student removed = manager.deleteStudent(id);
            System.out.println("Deleted student: " + removed.getName() + " (ID: " + removed.getId() + ")");
        } catch (StudentNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void handleViewUniqueCourses() {
        System.out.println("\n--- Unique Courses / Departments ---");
        Set<String> courses = manager.getUniqueCourses();
        if (courses.isEmpty()) {
            System.out.println("No courses registered yet.");
            return;
        }
        int index = 1;
        for (String course : courses) {
            System.out.println(index++ + ". " + course);
        }
    }

    private static void printStudentTable(List<Student> students) {
        String format = "| %-6s | %-20s | %-4s | %-18s | %-25s | %-5s |%n";
        String line = "+--------+----------------------+------+--------------------+---------------------------+-------+";
        System.out.println(line);
        System.out.printf(format, "ID", "Name", "Age", "Course", "Email", "GPA");
        System.out.println(line);
        for (Student s : students) {
            System.out.printf(
                "| %-6d | %-20s | %-4d | %-18s | %-25s | %-5.2f |%n",
                s.getId(),
                truncate(s.getName(), 20),
                s.getAge(),
                truncate(s.getCourse(), 18),
                truncate(s.getEmail(), 25),
                s.getGpa()
            );
        }
        System.out.println(line);
    }

    private static String truncate(String value, int maxLength) {
        if (value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength - 3) + "...";
    }

    // --- Input Helper Methods with Exception Handling ---

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid integer.");
            }
        }
    }

    private static int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Value must be greater than 0.");
        }
    }

    private static int readIntInRange(String prompt, int min, int max) {
        while (true) {
            int value = readInt(prompt);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("Please enter a value between " + min + " and " + max + ".");
        }
    }

    private static double readDoubleInRange(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Please enter a value between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid decimal number.");
            }
        }
    }

    private static String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    private static String readValidEmail(String prompt) {
        while (true) {
            String email = readNonEmptyString(prompt);
            if (email.contains("@") && email.contains(".") && !email.contains(" ")) {
                return email;
            }
            System.out.println("Invalid email format (e.g., student@example.com). Please try again.");
        }
    }
}

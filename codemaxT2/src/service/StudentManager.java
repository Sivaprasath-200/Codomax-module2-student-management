package service;

import exception.DuplicateStudentException;
import exception.StudentNotFoundException;
import model.Student;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Service class that manages student records using Java Collections
 * (ArrayList, HashMap, HashSet) and persists data to a local CSV file.
 */
public class StudentManager {

    private static final String DEFAULT_DATA_FILE = "students.csv";

    // Ordered list of all student records
    private final ArrayList<Student> studentList;

    // Fast O(1) lookup, update, and deletion by Student ID
    private final HashMap<Integer, Student> studentMap;

    // Tracks unique courses/departments
    private final HashSet<String> uniqueCourses;

    // Prevents duplicate student email addresses (stored in lowercase)
    private final HashSet<String> uniqueEmails;

    private final String dataFilePath;

    /**
     * Initializes StudentManager with the default data file ("students.csv")
     * and loads any existing records.
     */
    public StudentManager() {
        this(DEFAULT_DATA_FILE);
    }

    /**
     * Initializes StudentManager with a custom data file path
     * and loads any existing records.
     *
     * @param dataFilePath Path to the CSV persistence file
     */
    public StudentManager(String dataFilePath) {
        this.dataFilePath = dataFilePath;
        this.studentList = new ArrayList<>();
        this.studentMap = new HashMap<>();
        this.uniqueCourses = new HashSet<>();
        this.uniqueEmails = new HashSet<>();
        loadFromFile();
    }

    /**
     * Adds a new student record to all collections.
     *
     * @param student Student object to add
     * @throws DuplicateStudentException if the ID or email already exists
     */
    public void addStudent(Student student) throws DuplicateStudentException {
        if (studentMap.containsKey(student.getId())) {
            throw new DuplicateStudentException(
                "A student with ID " + student.getId() + " already exists."
            );
        }

        String normalizedEmail = student.getEmail().trim().toLowerCase();
        if (uniqueEmails.contains(normalizedEmail)) {
            throw new DuplicateStudentException(
                "A student with email '" + student.getEmail() + "' already exists."
            );
        }

        studentList.add(student);
        studentMap.put(student.getId(), student);
        uniqueCourses.add(student.getCourse().trim());
        uniqueEmails.add(normalizedEmail);
    }

    /**
     * Overloaded addStudent method accepting individual student fields.
     *
     * @param id     Unique student ID
     * @param name   Full name
     * @param age    Age
     * @param course Course or department
     * @param email  Email address
     * @param gpa    Grade Point Average
     * @throws DuplicateStudentException if the ID or email already exists
     */
    public void addStudent(int id, String name, int age, String course, String email, double gpa)
            throws DuplicateStudentException {
        Student student = new Student(id, name, age, course, email, gpa);
        addStudent(student);
    }

    /**
     * Returns an unmodifiable view of all students in insertion order.
     *
     * @return List of all students
     */
    public List<Student> getAllStudents() {
        return Collections.unmodifiableList(studentList);
    }

    /**
     * Searches for a student by their unique ID using HashMap (O(1) lookup).
     *
     * @param id Student ID to search
     * @return Matching Student object
     * @throws StudentNotFoundException if no student has the given ID
     */
    public Student searchStudent(int id) throws StudentNotFoundException {
        Student student = studentMap.get(id);
        if (student == null) {
            throw new StudentNotFoundException(id);
        }
        return student;
    }

    /**
     * Overloaded searchStudent method: searches for students by name
     * (case-insensitive partial match).
     *
     * @param name Full or partial student name
     * @return List of matching Student objects
     * @throws StudentNotFoundException if no students match the given name
     */
    public List<Student> searchStudent(String name) throws StudentNotFoundException {
        List<Student> matches = new ArrayList<>();
        String query = name.trim().toLowerCase();

        for (Student student : studentList) {
            if (student.getName().toLowerCase().contains(query)) {
                matches.add(student);
            }
        }

        if (matches.isEmpty()) {
            throw new StudentNotFoundException("No students found matching name: '" + name + "'.");
        }
        return matches;
    }

    /**
     * Updates an existing student's record.
     *
     * @param id        ID of the student to update
     * @param newName   Updated name (or null/empty to keep existing)
     * @param newAge    Updated age (or null to keep existing)
     * @param newCourse Updated course (or null/empty to keep existing)
     * @param newEmail  Updated email (or null/empty to keep existing)
     * @param newGpa    Updated GPA (or null to keep existing)
     * @throws StudentNotFoundException  if the student ID does not exist
     * @throws DuplicateStudentException if the new email belongs to another student
     */
    public void updateStudent(int id, String newName, Integer newAge, String newCourse,
                              String newEmail, Double newGpa)
            throws StudentNotFoundException, DuplicateStudentException {
        Student student = searchStudent(id);

        if (newEmail != null && !newEmail.trim().isEmpty()) {
            String normalizedNewEmail = newEmail.trim().toLowerCase();
            String currentEmail = student.getEmail().trim().toLowerCase();
            if (!normalizedNewEmail.equals(currentEmail) && uniqueEmails.contains(normalizedNewEmail)) {
                throw new DuplicateStudentException(
                    "Email '" + newEmail + "' is already registered to another student."
                );
            }
            uniqueEmails.remove(currentEmail);
            uniqueEmails.add(normalizedNewEmail);
            student.setEmail(newEmail.trim());
        }

        if (newName != null && !newName.trim().isEmpty()) {
            student.setName(newName.trim());
        }
        if (newAge != null) {
            student.setAge(newAge);
        }
        if (newCourse != null && !newCourse.trim().isEmpty()) {
            student.setCourse(newCourse.trim());
            rebuildUniqueCourses();
        }
        if (newGpa != null) {
            student.setGpa(newGpa);
        }
    }

    /**
     * Deletes a student by ID from ArrayList, HashMap, and HashSet.
     *
     * @param id Student ID to delete
     * @return The removed Student object
     * @throws StudentNotFoundException if no student has the given ID
     */
    public Student deleteStudent(int id) throws StudentNotFoundException {
        Student removed = studentMap.remove(id);
        if (removed == null) {
            throw new StudentNotFoundException(id);
        }

        studentList.remove(removed);
        uniqueEmails.remove(removed.getEmail().trim().toLowerCase());
        rebuildUniqueCourses();
        return removed;
    }

    /**
     * Returns an unmodifiable set of all unique courses/departments.
     *
     * @return Set of unique course names
     */
    public Set<String> getUniqueCourses() {
        return Collections.unmodifiableSet(uniqueCourses);
    }

    /**
     * Rebuilds the uniqueCourses HashSet from the current studentList.
     * Ensures deleted or updated courses are accurately reflected.
     */
    private void rebuildUniqueCourses() {
        uniqueCourses.clear();
        for (Student student : studentList) {
            uniqueCourses.add(student.getCourse().trim());
        }
    }

    /**
     * Loads student records from the CSV file using BufferedReader and FileReader
     * with an explicit try-catch-finally block.
     */
    public final void loadFromFile() {
        File file = new File(dataFilePath);
        if (!file.exists()) {
            return;
        }

        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(file));
            String line;
            boolean isHeader = true;

            while ((line = reader.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    // Skip CSV header row if present
                    if (line.trim().toLowerCase().startsWith("id,")) {
                        continue;
                    }
                }
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    Student student = Student.fromCsvRow(line);
                    addStudent(student);
                } catch (IllegalArgumentException | DuplicateStudentException e) {
                    System.err.println("Warning: Skipping invalid record in file -> " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading from file '" + dataFilePath + "': " + e.getMessage());
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    System.err.println("Error closing file reader: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Saves all student records to the CSV file using BufferedWriter and FileWriter
     * with an explicit try-catch-finally block.
     */
    public void saveToFile() {
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(dataFilePath));
            writer.write("id,name,age,course,email,gpa");
            writer.newLine();

            for (Student student : studentList) {
                writer.write(student.toCsvRow());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing to file '" + dataFilePath + "': " + e.getMessage());
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException e) {
                    System.err.println("Error closing file writer: " + e.getMessage());
                }
            }
        }
    }
}

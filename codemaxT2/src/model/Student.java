package model;

/**
 * Represents a Student entity in the Student Management System.
 * Encapsulates student attributes and provides CSV serialization helpers.
 */
public class Student {
    private int id;
    private String name;
    private int age;
    private String course;
    private String email;
    private double gpa;

    /**
     * Constructs a new Student with all required fields.
     *
     * @param id     Unique student ID
     * @param name   Full name of the student
     * @param age    Age of the student
     * @param course Enrolled course or department
     * @param email  Unique student email address
     * @param gpa    Grade Point Average (0.0 - 4.0 or 0.0 - 10.0)
     */
    public Student(int id, String name, int age, String course, String email, double gpa) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.course = course;
        this.email = email;
        this.gpa = gpa;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public double getGpa() {
        return gpa;
    }

    public void setGpa(double gpa) {
        this.gpa = gpa;
    }

    /**
     * Serializes this Student object into a CSV-formatted line.
     * Replaces any commas in text fields with spaces to preserve CSV structure.
     *
     * @return CSV string representing the student
     */
    public String toCsvRow() {
        String safeName = name.replace(",", " ").trim();
        String safeCourse = course.replace(",", " ").trim();
        String safeEmail = email.replace(",", "").trim();
        return String.format("%d,%s,%d,%s,%s,%.2f", id, safeName, age, safeCourse, safeEmail, gpa);
    }

    /**
     * Deserializes a CSV line into a Student object.
     *
     * @param csvLine A single line from the CSV file
     * @return Parsed Student object
     * @throws IllegalArgumentException if the CSV line is malformed
     */
    public static Student fromCsvRow(String csvLine) {
        if (csvLine == null || csvLine.trim().isEmpty()) {
            throw new IllegalArgumentException("Empty CSV line.");
        }
        String[] parts = csvLine.split(",", -1);
        if (parts.length != 6) {
            throw new IllegalArgumentException("Invalid CSV format: expected 6 fields, found " + parts.length);
        }
        int id = Integer.parseInt(parts[0].trim());
        String name = parts[1].trim();
        int age = Integer.parseInt(parts[2].trim());
        String course = parts[3].trim();
        String email = parts[4].trim();
        double gpa = Double.parseDouble(parts[5].trim());
        return new Student(id, name, age, course, email, gpa);
    }

    @Override
    public String toString() {
        return String.format(
            "Student{id=%d, name='%s', age=%d, course='%s', email='%s', gpa=%.2f}",
            id, name, age, course, email, gpa
        );
    }
}

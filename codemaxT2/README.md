# Student Management System

A clean, console-based **Student Management System** built in **Java 17+** for the **Codomax Digital Solutions Internship (Module 02: Methods, Collections & Exceptions)**.

## Features
- **Add Student:** Register students with ID, Name, Age, Course/Department, Email, and GPA with input validation and duplicate checks.
- **View All Students:** Display all student records in a formatted console table.
- **Search Student:** Search by **Student ID** (O(1) `HashMap` lookup) or by **Name** (case-insensitive partial match) using overloaded `searchStudent` methods.
- **Update Student Record:** Modify Name, Age, Course, Email, or GPA while preserving existing values when left blank.
- **Delete Student:** Remove a student record from `ArrayList`, `HashMap`, and `HashSet`.
- **View Unique Courses:** List all unique courses/departments tracked via `HashSet`.
- **File Persistence:** Automatically loads existing records from `students.csv` on startup and saves on exit using `BufferedReader` and `BufferedWriter`.

## Tech Stack & Concepts Demonstrated
- **Language:** Java 17+ (Pure Java Standard Library, zero external dependencies)
- **Collections Framework:**
  - `ArrayList<Student>` for ordered storage
  - `HashMap<Integer, Student>` for O(1) ID-based lookup, update, and deletion
  - `HashSet<String>` for unique course tracking and duplicate email prevention
- **Methods & OOP:** Modular methods, method overloading (`addStudent`, `searchStudent`), encapsulation
- **Exception Handling:** Custom checked exceptions (`StudentNotFoundException`, `DuplicateStudentException`) and `try-catch-finally` blocks for safe I/O and user input

## Project Structure
```text
codemaxT2/
├── src/
│   ├── model/
│   │   └── Student.java
│   ├── exception/
│   │   ├── DuplicateStudentException.java
│   │   └── StudentNotFoundException.java
│   ├── service/
│   │   └── StudentManager.java
│   └── Main.java
├── .gitignore
└── README.md
```

## How to Compile & Run

1. **Compile all Java files** into the `bin/` directory:
   ```bash
   javac -d bin src/model/Student.java src/exception/DuplicateStudentException.java src/exception/StudentNotFoundException.java src/service/StudentManager.java src/Main.java
   ```

2. **Run the application:**
   ```bash
   java -cp bin Main
   ```

## Sample Console Output
```text
==========================================
   Codomax Student Management System
==========================================

--- Main Menu ---
1. Add Student
2. View All Students
3. Search Student (by ID or Name)
4. Update Student Record
5. Delete Student
6. View Unique Courses / Departments
7. Save & Exit
Enter your choice (1-7): 2

--- All Registered Students ---
+--------+----------------------+------+--------------------+---------------------------+-------+
| ID     | Name                 | Age  | Course             | Email                     | GPA   |
+--------+----------------------+------+--------------------+---------------------------+-------+
| 101    | Alice Johnson        | 20   | Computer Science   | alice@example.com         | 3.85  |
+--------+----------------------+------+--------------------+---------------------------+-------+
```

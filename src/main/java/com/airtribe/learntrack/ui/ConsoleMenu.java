package com.airtribe.learntrack.ui;

import java.io.PrintStream;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import com.airtribe.learntrack.entity.Course;
import com.airtribe.learntrack.entity.Enrollment;
import com.airtribe.learntrack.entity.Person;
import com.airtribe.learntrack.entity.Student;
import com.airtribe.learntrack.exception.EntityNotFoundException;
import com.airtribe.learntrack.exception.InvalidInputException;
import com.airtribe.learntrack.service.CourseService;
import com.airtribe.learntrack.service.EnrollmentService;
import com.airtribe.learntrack.service.StudentService;

final class ConsoleMenu {
    private final Scanner scanner;
    private final PrintStream out;
    private final StudentService students = new StudentService();
    private final CourseService courses = new CourseService();
    private final EnrollmentService enrollments = new EnrollmentService(students, courses);

    ConsoleMenu(Scanner scanner, PrintStream out) {
        this.scanner = scanner;
        this.out = out;
    }

    void run() {
        out.println("Welcome to LearnTrack");
        while (true) {
            showMenu();
            try {
                int option = readInt("Choose an option");
                if (option == 0) {
                    break;
                }
                handleOption(option);
            } catch (InvalidInputException | EntityNotFoundException e) {
                out.println("Error: " + e.getMessage());
            } catch (NoSuchElementException e) {
                out.println();
                break;
            }
        }
        out.println("Goodbye!");
    }

    private void showMenu() {
        out.println("""

                Students
                  1. Add student
                  2. View all students
                  3. Search student by ID
                  4. Update student
                  5. Deactivate student
                Courses
                  6. Add course
                  7. View all courses
                  8. Activate course
                  9. Deactivate course
                Enrollments
                 10. Enroll a student
                 11. View enrollments for a student
                 12. Complete enrollment
                 13. Cancel enrollment
                  0. Exit""");
    }

    private void handleOption(int option) {
        switch (option) {
            case 1 -> addStudent();
            case 2 -> listStudents();
            case 3 -> printStudent(students.findStudentById(readInt("Student ID")));
            case 4 -> updateStudent();
            case 5 -> out.println("Student #" + students.removeStudent(readInt("Student ID")).getId()
                    + " deactivated.");
            case 6 -> addCourse();
            case 7 -> listCourses();
            case 8 -> setCourseActive(true);
            case 9 -> setCourseActive(false);
            case 10 -> enrollStudent();
            case 11 -> listEnrollments();
            case 12 -> printEnrollment(enrollments.completeEnrollment(readInt("Enrollment ID")));
            case 13 -> printEnrollment(enrollments.cancelEnrollment(readInt("Enrollment ID")));
            default -> out.println("Option not found. Choose a number from the menu.");
        }
    }

    private void addStudent() {
        String firstName = readLine("First name");
        String lastName = readLine("Last name");
        String email = readLine("Email (optional)");
        String batch = readLine("Batch");
        Student student = email.isBlank()
                ? students.addStudent(firstName, lastName, batch)
                : students.addStudent(firstName, lastName, email, batch);
        out.println("Added student #" + student.getId() + ".");
    }

    private void updateStudent() {
        int id = readInt("Student ID");
        students.findStudentById(id);
        String firstName = readLine("New first name");
        String lastName = readLine("New last name");
        String email = readLine("New email (blank to clear)");
        String batch = readLine("New batch");
        printStudent(students.updateStudent(id, firstName, lastName, email, batch));
    }

    private void listStudents() {
        List<Student> all = students.listStudents();
        if (all.isEmpty()) {
            out.println("No students recorded.");
        }
        for (Student student : all) {
            printStudent(student);
        }
    }

    private void printStudent(Student student) {
        // The reference type is Person, but Java calls Student.getDisplayName().
        Person person = student;
        out.printf("#%d %s | email: %s | %s%n", person.getId(), person.getDisplayName(),
                person.getEmail().isEmpty() ? "(not provided)" : person.getEmail(),
                statusText(student.isActive()));
    }

    private void addCourse() {
        String name = readLine("Course name");
        String description = readLine("Description");
        int duration = readInt("Duration in weeks");
        Course course = courses.addCourse(name, description, duration);
        out.println("Added course #" + course.getId() + ".");
    }

    private void listCourses() {
        List<Course> all = courses.listCourses();
        if (all.isEmpty()) {
            out.println("No courses recorded.");
        }
        for (Course course : all) {
            out.printf("#%d %s | %d week(s) | %s | %s%n", course.getId(),
                    course.getCourseName(), course.getDurationInWeeks(), statusText(course.isActive()),
                    course.getDescription());
        }
    }

    private void setCourseActive(boolean active) {
        Course course = courses.setCourseActive(readInt("Course ID"), active);
        out.println("Course #" + course.getId() + " is now " + statusText(active) + ".");
    }

    private void enrollStudent() {
        int studentId = readInt("Student ID");
        int courseId = readInt("Course ID");
        printEnrollment(enrollments.enrollStudent(studentId, courseId));
    }

    private void listEnrollments() {
        List<Enrollment> all = enrollments.listEnrollmentsForStudent(readInt("Student ID"));
        if (all.isEmpty()) {
            out.println("No enrollments recorded for this student.");
        }
        for (Enrollment enrollment : all) {
            printEnrollment(enrollment);
        }
    }

    private void printEnrollment(Enrollment enrollment) {
        out.printf("Enrollment #%d | student #%d | course #%d | %s | %s%n",
                enrollment.getId(), enrollment.getStudentId(), enrollment.getCourseId(),
                enrollment.getEnrollmentDate(), enrollment.getStatus());
    }

    private static String statusText(boolean active) {
        return active ? "active" : "inactive";
    }

    private String readLine(String prompt) {
        out.print(prompt + ": ");
        out.flush();
        return scanner.nextLine().strip();
    }

    private int readInt(String prompt) {
        try {
            return Integer.parseInt(readLine(prompt));
        } catch (NumberFormatException e) {
            throw new InvalidInputException(prompt + " must be a whole number.");
        }
    }
}

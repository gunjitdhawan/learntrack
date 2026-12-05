package com.airtribe.learntrack;

import java.time.LocalDate;
import com.airtribe.learntrack.entity.Course;
import com.airtribe.learntrack.entity.Enrollment;
import com.airtribe.learntrack.entity.EnrollmentStatus;
import com.airtribe.learntrack.entity.Person;
import com.airtribe.learntrack.entity.Student;
import com.airtribe.learntrack.exception.EntityNotFoundException;
import com.airtribe.learntrack.exception.InvalidInputException;
import com.airtribe.learntrack.service.CourseService;
import com.airtribe.learntrack.service.EnrollmentService;
import com.airtribe.learntrack.service.StudentService;

public final class ServiceTests {
    private static int checks;

    private ServiceTests() {}

    public static void main(String[] args) {
        testStudents();
        testCourses();
        testEnrollments();
        System.out.println("Service tests passed (" + checks + " checks).");
    }

    private static void testStudents() {
        StudentService students = new StudentService();
        check(students.listStudents().isEmpty(), "Student list is empty initially");
        Student ada = students.addStudent(" Ada ", "Lovelace", "Java-1");
        Student grace = students.addStudent("Grace", "Hopper", "grace@example.org", "Java-1");
        Person person = ada;
        check(person.getDisplayName().equals("Ada Lovelace (batch: Java-1)"), "Polymorphic name");
        check(person.getEmail().isEmpty(), "Optional email");
        check(grace.getId() == ada.getId() + 1, "Unique sequential student IDs");
        check(students.findStudentById(ada.getId()) == ada, "Student lookup");
        students.listStudents().clear();
        check(students.listStudents().size() == 2, "Returned list does not mutate service storage");

        expect(InvalidInputException.class, () ->
                students.updateStudent(ada.getId(), "Changed", "Lovelace", "bad", "Java-2"));
        check(ada.getFirstName().equals("Ada"), "Invalid update does not partially mutate student");
        students.updateStudent(ada.getId(), "Ada", "Byron", "ada@example.org", "Java-2");
        check(ada.getLastName().equals("Byron") && ada.getBatch().equals("Java-2")
                && ada.getEmail().equals("ada@example.org"), "Valid update");
        students.removeStudent(ada.getId());
        check(!ada.isActive() && students.listStudents().size() == 2, "Logical removal");
        expect(EntityNotFoundException.class, () -> students.findStudentById(999));
        expect(InvalidInputException.class, () -> students.findStudentById(0));
        expect(InvalidInputException.class, () -> students.addStudent(" ", "Lovelace", "Java-1"));
    }

    private static void testCourses() {
        CourseService courses = new CourseService();
        check(courses.listCourses().isEmpty(), "Course list is empty initially");
        expect(InvalidInputException.class, () -> courses.addCourse("Java", "", 0));
        expect(InvalidInputException.class, () -> courses.addCourse(" ", "", 1));
        Course java = courses.addCourse(" Core Java ", "Fundamentals", 4);
        check(java.isActive() && java.getCourseName().equals("Core Java")
                && java.getDurationInWeeks() == 4, "Course is stored and active");
        check(courses.findCourseById(java.getId()) == java, "Course lookup");
        courses.setCourseActive(java.getId(), false);
        check(!java.isActive(), "Course deactivation");
        courses.setCourseActive(java.getId(), true);
        check(java.isActive(), "Course reactivation");
        expect(EntityNotFoundException.class, () -> courses.setCourseActive(999, false));
    }

    private static void testEnrollments() {
        StudentService students = new StudentService();
        CourseService courses = new CourseService();
        EnrollmentService enrollments = new EnrollmentService(students, courses);
        int adaId = students.addStudent("Ada", "Lovelace", "Java-2").getId();
        int graceId = students.addStudent("Grace", "Hopper", "Java-2").getId();
        int javaId = courses.addCourse("Java", "", 4).getId();
        check(enrollments.listEnrollmentsForStudent(adaId).isEmpty(), "No initial enrollment");
        expect(EntityNotFoundException.class, () -> enrollments.enrollStudent(999, javaId));
        expect(EntityNotFoundException.class, () -> enrollments.enrollStudent(adaId, 999));
        courses.setCourseActive(javaId, false);
        expect(InvalidInputException.class, () -> enrollments.enrollStudent(adaId, javaId));
        courses.setCourseActive(javaId, true);

        LocalDate startDate = LocalDate.now();
        Enrollment first = enrollments.enrollStudent(adaId, javaId);
        check(first.getStatus() == EnrollmentStatus.ACTIVE
                && !first.getEnrollmentDate().isBefore(startDate)
                && !first.getEnrollmentDate().isAfter(LocalDate.now()), "New enrollment and date");
        expect(InvalidInputException.class, () -> enrollments.enrollStudent(adaId, javaId));
        enrollments.completeEnrollment(first.getId());
        check(first.getStatus() == EnrollmentStatus.COMPLETED, "Completion");
        expect(InvalidInputException.class, () -> enrollments.cancelEnrollment(first.getId()));

        Enrollment second = enrollments.enrollStudent(adaId, javaId);
        enrollments.cancelEnrollment(second.getId());
        check(second.getStatus() == EnrollmentStatus.CANCELLED, "Cancellation");
        enrollments.enrollStudent(graceId, javaId);
        students.removeStudent(adaId);
        expect(InvalidInputException.class, () -> enrollments.enrollStudent(adaId, javaId));
        check(enrollments.listEnrollmentsForStudent(adaId).size() == 2, "History and student filtering");
        check(enrollments.listEnrollmentsForStudent(graceId).size() == 1, "Other student's records");
        expect(EntityNotFoundException.class, () -> enrollments.completeEnrollment(999));
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
        checks++;
    }

    private static void expect(Class<? extends RuntimeException> type, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            check(type.isInstance(e), "Expected " + type.getSimpleName() + " but got " + e);
            return;
        }
        throw new AssertionError("Expected " + type.getSimpleName() + " but nothing was thrown");
    }
}

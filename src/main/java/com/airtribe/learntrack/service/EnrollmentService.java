package com.airtribe.learntrack.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import com.airtribe.learntrack.entity.Course;
import com.airtribe.learntrack.entity.Enrollment;
import com.airtribe.learntrack.entity.EnrollmentStatus;
import com.airtribe.learntrack.entity.Student;
import com.airtribe.learntrack.exception.EntityNotFoundException;
import com.airtribe.learntrack.exception.InvalidInputException;
import com.airtribe.learntrack.util.IdGenerator;
import com.airtribe.learntrack.util.InputValidator;

public class EnrollmentService {
    private final ArrayList<Enrollment> enrollments = new ArrayList<>();
    private final StudentService students;
    private final CourseService courses;

    public EnrollmentService(StudentService students, CourseService courses) {
        this.students = students;
        this.courses = courses;
    }

    public Enrollment enrollStudent(int studentId, int courseId) {
        Student student = students.findStudentById(studentId);
        Course course = courses.findCourseById(courseId);

        if (!student.isActive()) {
            throw new InvalidInputException("Cannot enroll an inactive student.");
        }
        if (!course.isActive()) {
            throw new InvalidInputException("Cannot enroll in an inactive course.");
        }
        for (Enrollment enrollment : enrollments) {
            if (enrollment.getStudentId() == studentId && enrollment.getCourseId() == courseId
                    && enrollment.getStatus() == EnrollmentStatus.ACTIVE) {
                throw new InvalidInputException("This student already has an active enrollment in this course.");
            }
        }

        Enrollment enrollment = new Enrollment(
                IdGenerator.getNextEnrollmentId(), studentId, courseId, LocalDate.now());
        enrollments.add(enrollment);
        return enrollment;
    }

    public List<Enrollment> listEnrollmentsForStudent(int studentId) {
        students.findStudentById(studentId);
        ArrayList<Enrollment> matches = new ArrayList<>();
        for (Enrollment enrollment : enrollments) {
            if (enrollment.getStudentId() == studentId) {
                matches.add(enrollment);
            }
        }
        return matches;
    }

    public Enrollment completeEnrollment(int id) {
        return closeEnrollment(id, EnrollmentStatus.COMPLETED);
    }

    public Enrollment cancelEnrollment(int id) {
        return closeEnrollment(id, EnrollmentStatus.CANCELLED);
    }

    // Package-private to keep the public service API focused on user actions.
    Enrollment findEnrollmentById(int id) {
        InputValidator.positive(id, "Enrollment ID");
        for (Enrollment enrollment : enrollments) {
            if (enrollment.getId() == id) {
                return enrollment;
            }
        }
        throw new EntityNotFoundException("Enrollment #" + id + " was not found.");
    }

    private Enrollment closeEnrollment(int id, EnrollmentStatus status) {
        Enrollment enrollment = findEnrollmentById(id);
        if (enrollment.getStatus() != EnrollmentStatus.ACTIVE) {
            throw new InvalidInputException("Only active enrollments can be completed or cancelled.");
        }
        enrollment.setStatus(status);
        return enrollment;
    }
}

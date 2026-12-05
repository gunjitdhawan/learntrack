package com.airtribe.learntrack.service;

import java.util.ArrayList;
import java.util.List;
import com.airtribe.learntrack.entity.Student;
import com.airtribe.learntrack.exception.EntityNotFoundException;
import com.airtribe.learntrack.util.IdGenerator;
import com.airtribe.learntrack.util.InputValidator;

public class StudentService {
    private final ArrayList<Student> students = new ArrayList<>();

    public Student addStudent(String firstName, String lastName, String batch) {
        return addStudent(firstName, lastName, "", batch);
    }

    public Student addStudent(String firstName, String lastName, String email, String batch) {
        firstName = InputValidator.required(firstName, "First name");
        lastName = InputValidator.required(lastName, "Last name");
        batch = InputValidator.required(batch, "Batch");
        email = InputValidator.optionalEmail(email);

        int id = IdGenerator.getNextStudentId();
        Student student = email.isEmpty()
                ? new Student(id, firstName, lastName, batch)
                : new Student(id, firstName, lastName, email, batch);
        students.add(student);
        return student;
    }

    public Student findStudentById(int id) {
        InputValidator.positive(id, "Student ID");
        for (Student student : students) {
            if (student.getId() == id) {
                return student;
            }
        }
        throw new EntityNotFoundException("Student #" + id + " was not found.");
    }

    public List<Student> listStudents() {
        return new ArrayList<>(students);
    }

    public Student updateStudent(int id, String firstName, String lastName, String email, String batch) {
        Student student = findStudentById(id);
        firstName = InputValidator.required(firstName, "First name");
        lastName = InputValidator.required(lastName, "Last name");
        email = InputValidator.optionalEmail(email);
        batch = InputValidator.required(batch, "Batch");

        student.setFirstName(firstName);
        student.setLastName(lastName);
        student.setEmail(email);
        student.setBatch(batch);
        return student;
    }

    // A logical removal keeps existing enrollment history intact.
    public Student removeStudent(int id) {
        Student student = findStudentById(id);
        student.setActive(false);
        return student;
    }
}

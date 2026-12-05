package com.airtribe.learntrack.service;

import java.util.ArrayList;
import java.util.List;
import com.airtribe.learntrack.entity.Course;
import com.airtribe.learntrack.exception.EntityNotFoundException;
import com.airtribe.learntrack.util.IdGenerator;
import com.airtribe.learntrack.util.InputValidator;

public class CourseService {
    private final ArrayList<Course> courses = new ArrayList<>();

    public Course addCourse(String name, String description, int durationInWeeks) {
        name = InputValidator.required(name, "Course name");
        InputValidator.positive(durationInWeeks, "Duration");
        description = description == null ? "" : description.strip();
        Course course = new Course(IdGenerator.getNextCourseId(), name, description, durationInWeeks);
        courses.add(course);
        return course;
    }

    public Course findCourseById(int id) {
        InputValidator.positive(id, "Course ID");
        for (Course course : courses) {
            if (course.getId() == id) {
                return course;
            }
        }
        throw new EntityNotFoundException("Course #" + id + " was not found.");
    }

    public List<Course> listCourses() {
        return new ArrayList<>(courses);
    }

    public Course setCourseActive(int id, boolean active) {
        Course course = findCourseById(id);
        course.setActive(active);
        return course;
    }
}

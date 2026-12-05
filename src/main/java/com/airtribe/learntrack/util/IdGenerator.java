package com.airtribe.learntrack.util;

public final class IdGenerator {
    private static int studentIdCounter;
    private static int courseIdCounter;
    private static int enrollmentIdCounter;

    private IdGenerator() {}

    public static int getNextStudentId() { return ++studentIdCounter; }
    public static int getNextCourseId() { return ++courseIdCounter; }
    public static int getNextEnrollmentId() { return ++enrollmentIdCounter; }
}

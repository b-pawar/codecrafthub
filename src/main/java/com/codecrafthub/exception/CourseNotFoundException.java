package com.codecrafthub.exception;

/**
 * CourseNotFoundException.java
 *
 * A custom exception thrown when a course with a given ID cannot be found.
 *
 * By extending RuntimeException, Spring can automatically map this to
 * an HTTP 404 response (configured in GlobalExceptionHandler).
 */
public class CourseNotFoundException extends RuntimeException {

    private final Long courseId;

    public CourseNotFoundException(Long id) {
        // Pass a human-readable message to the parent RuntimeException
        super("Course not found with ID: " + id);
        this.courseId = id;
    }

    public Long getCourseId() {
        return courseId;
    }
}

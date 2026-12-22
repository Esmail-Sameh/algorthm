package com.university.registration.util;

import com.university.registration.model.Course;

import java.util.List;
import java.util.Set;

/** Demo data used by the "Load sample data" button: a small CS program and one student's record. */
public final class SampleData {

    /**
     * @param courses         the program catalog
     * @param passed          codes the student has passed
     * @param gpa             cumulative GPA
     * @param currentSemester the student's current semester (courses of later semesters are hidden)
     */
    public record Sample(List<Course> courses, Set<String> passed, double gpa, int currentSemester) {
    }

    private SampleData() {
    }

    public static Sample sample() {
        List<Course> catalog = List.of(
                new Course("CS101", "Programming Fundamentals", 3, List.of(), "Sun 08:00", 1),
                new Course("MA101", "Calculus I", 3, List.of(), "Sun 10:00", 1),
                new Course("EN101", "Technical English", 2, List.of(), "Mon 08:00", 1),
                new Course("CS102", "Object-Oriented Programming", 3, List.of("CS101"), "Mon 10:00", 2),
                new Course("MA102", "Calculus II", 3, List.of("MA101"), "Tue 08:00", 2),
                new Course("CS201", "Data Structures", 3, List.of("CS102"), "Tue 10:00", 3),
                new Course("CS210", "Discrete Mathematics", 3, List.of("MA101"), "Wed 08:00", 3),
                new Course("CS220", "Computer Organization", 3, List.of("CS102"), "Wed 10:00", 4),
                new Course("MA201", "Linear Algebra", 3, List.of("MA102"), "Sun 12:00", 4),
                new Course("EN201", "Technical Writing", 2, List.of("EN101"), "Thu 12:00", 4),
                new Course("CS301", "Algorithms", 3, List.of("CS201", "CS210"), "Mon 12:00", 5),
                new Course("CS320", "Database Systems", 4, List.of("CS201"), "Tue 12:00", 5),
                new Course("CS360", "Software Engineering", 3, List.of("CS201"), "Thu 10:00", 5),
                new Course("CS340", "Operating Systems", 4, List.of("CS201", "CS220"), "Wed 12:00", 6),
                new Course("CS350", "Computer Networks", 3, List.of("CS220"), "Thu 08:00", 6),
                new Course("CS410", "Machine Learning", 3, List.of("CS301", "MA201"), "Sun 14:00", 6));
        Set<String> passed = Set.of("CS101", "MA101", "EN101", "CS102", "MA102", "CS201", "CS210", "CS220");
        return new Sample(catalog, passed, 2.70, 6);
    }
}

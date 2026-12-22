package com.university.registration.service;

import com.university.registration.model.Course;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/** Detects courses that share the same lecture slot. */
public final class ConflictDetector {

    private ConflictDetector() {
    }

    /** @return the first slot used by two or more courses, or empty if there is no conflict. */
    public static Optional<String> firstConflict(List<Course> courses) {
        Set<String> seen = new HashSet<>();
        for (Course course : courses) {
            if (course.hasSlot() && !seen.add(course.slot().toLowerCase(Locale.ROOT))) {
                return Optional.of(course.slot());
            }
        }
        return Optional.empty();
    }
}

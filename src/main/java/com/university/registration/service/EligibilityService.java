package com.university.registration.service;

import com.university.registration.model.Course;
import com.university.registration.model.CourseAvailability;
import com.university.registration.model.CourseAvailability.Status;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Applies the prerequisite rules of the bylaw to a student's record. */
public final class EligibilityService {

    /** PASSED if already completed; LOCKED if some prerequisite is not passed; otherwise ELIGIBLE. */
    public CourseAvailability evaluate(Course course, Set<String> passedCodes) {
        if (passedCodes.contains(course.code())) {
            return new CourseAvailability(Status.PASSED, List.of());
        }
        List<String> missing = course.prerequisites().stream()
                .filter(p -> !passedCodes.contains(p))
                .toList();
        return new CourseAvailability(missing.isEmpty() ? Status.ELIGIBLE : Status.LOCKED, missing);
    }

    /** For each course code: the codes of the courses it unlocks (courses that list it as a prerequisite). */
    public Map<String, List<String>> unlockMap(List<Course> catalog) {
        Map<String, List<String>> unlocks = new HashMap<>();
        for (Course course : catalog) {
            for (String prerequisite : course.prerequisites()) {
                unlocks.computeIfAbsent(prerequisite, k -> new ArrayList<>()).add(course.code());
            }
        }
        return unlocks;
    }

    /** Human-readable data problems: unknown prerequisites and circular prerequisite chains. */
    public List<String> validateCatalog(List<Course> catalog) {
        List<String> warnings = new ArrayList<>();
        Map<String, Course> byCode = new LinkedHashMap<>();
        catalog.forEach(c -> byCode.putIfAbsent(c.code(), c));

        for (Course course : catalog) {
            for (String p : course.prerequisites()) {
                if (!byCode.containsKey(p)) {
                    warnings.add(course.code() + " requires " + p + ", which is not in the catalog "
                            + "(it can never be satisfied).");
                }
            }
        }
        Set<String> done = new HashSet<>();
        Set<String> path = new LinkedHashSet<>();
        Set<String> reported = new HashSet<>();
        for (Course course : catalog) {
            visit(course.code(), byCode, done, path, reported, warnings);
        }
        return warnings;
    }

    private void visit(String code, Map<String, Course> byCode, Set<String> done, Set<String> path,
                       Set<String> reported, List<String> warnings) {
        if (done.contains(code)) {
            return;
        }
        if (!path.add(code)) {
            if (reported.add(code)) {
                warnings.add("Circular prerequisites involving " + code + ".");
            }
            return;
        }
        Course course = byCode.get(code);
        if (course != null) {
            for (String p : course.prerequisites()) {
                visit(p, byCode, done, path, reported, warnings);
            }
        }
        path.remove(code);
        done.add(code);
    }
}

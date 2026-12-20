package com.university.registration.model;

import java.util.List;
import java.util.Locale;

/**
 * An immutable catalog course.
 *
 * @param code          unique course code; spaces are removed and letters upper-cased ("bas 011" -> "BAS011")
 * @param title         course title
 * @param credits       credit hours (ci), must be > 0
 * @param prerequisites codes of the courses that must be passed before registering this one
 * @param slot          optional lecture slot, e.g. "Sun 10:00" (empty if unknown)
 */
public record Course(String code, String title, int credits, List<String> prerequisites, String slot) {

    public Course {
        code = normalizeCode(code);
        title = requireText(title, "Course title");
        if (credits <= 0) {
            throw new IllegalArgumentException("Credit hours must be greater than zero.");
        }
        prerequisites = prerequisites == null ? List.of() : prerequisites.stream()
                .filter(p -> p != null && !p.isBlank())
                .map(Course::normalizeCode)
                .distinct()
                .toList();
        if (prerequisites.contains(code)) {
            throw new IllegalArgumentException("A course cannot be its own prerequisite.");
        }
        slot = slot == null ? "" : slot.trim();
    }

    public boolean hasSlot() {
        return !slot.isEmpty();
    }

    public String prerequisitesText() {
        return String.join(", ", prerequisites);
    }

    /** Removes all whitespace and upper-cases a course code. */
    public static String normalizeCode(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Course code must not be empty.");
        }
        return raw.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
    }

    /** Parses "CS101, MA101" (separators: comma, semicolon, slash, bar). "-" or "none" means no prerequisites. */
    public static List<String> parsePrerequisites(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        String trimmed = text.trim();
        if (trimmed.equals("-") || trimmed.equalsIgnoreCase("none")) {
            return List.of();
        }
        return java.util.Arrays.stream(trimmed.split("[,;\u060C/|]"))
                .filter(s -> !s.isBlank())
                .map(Course::normalizeCode)
                .toList();
    }

    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be empty.");
        }
        return value.trim();
    }
}

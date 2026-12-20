package com.university.registration.io;

import com.university.registration.model.Course;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Reads and writes the catalog in a simple text format (CSV, or tab-separated text pasted from Excel):
 *
 * <pre>
 * code, title, credits, prerequisites, slot, passed
 * CS201, Data Structures, 3, CS101; MA101, Sun 10:00, no
 * </pre>
 *
 * Only the first three columns are required. Prerequisites are separated by ';' (or ',' if the line is
 * tab-separated). "passed" accepts yes/no. Lines starting with '#' and blank lines are ignored, and a header
 * line is detected automatically. Fields may be quoted with double quotes.
 */
public final class CatalogParser {

    /** Result of parsing: valid courses, the codes marked as passed, and one message per bad line. */
    public record ParsedCatalog(List<Course> courses, Set<String> passed, List<String> errors) {
    }

    private CatalogParser() {
    }

    public static ParsedCatalog parse(String text) {
        List<Course> courses = new ArrayList<>();
        Set<String> passed = new LinkedHashSet<>();
        List<String> errors = new ArrayList<>();
        Set<String> seen = new HashSet<>();

        String[] lines = text == null ? new String[0] : text.split("\\R");
        boolean firstRow = true;
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            if (line.isBlank() || line.stripLeading().startsWith("#")) {
                continue;
            }
            List<String> fields = splitLine(line, line.indexOf('\t') >= 0 ? '\t' : ',');
            if (firstRow) {
                firstRow = false;
                if (looksLikeHeader(fields)) {
                    continue;
                }
            }
            try {
                if (fields.size() < 3) {
                    throw new IllegalArgumentException("expected at least code, title and credits.");
                }
                int credits;
                try {
                    credits = Integer.parseInt(fields.get(2));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("credit hours \"" + fields.get(2) + "\" is not a whole number.");
                }
                Course course = new Course(fields.get(0), fields.get(1), credits,
                        Course.parsePrerequisites(field(fields, 3)), field(fields, 4));
                if (!seen.add(course.code())) {
                    throw new IllegalArgumentException("duplicate course code " + course.code() + ".");
                }
                courses.add(course);
                if (isYes(field(fields, 5))) {
                    passed.add(course.code());
                }
            } catch (IllegalArgumentException e) {
                errors.add("Line " + (i + 1) + ": " + e.getMessage());
            }
        }
        return new ParsedCatalog(courses, passed, errors);
    }

    /** Writes the catalog (and the passed flags) in the same format {@link #parse} reads. */
    public static String format(List<Course> courses, Set<String> passed) {
        StringBuilder sb = new StringBuilder("code,title,credits,prerequisites,slot,passed\n");
        for (Course c : courses) {
            sb.append(quote(c.code())).append(',')
                    .append(quote(c.title())).append(',')
                    .append(c.credits()).append(',')
                    .append(quote(String.join(";", c.prerequisites()))).append(',')
                    .append(quote(c.slot())).append(',')
                    .append(passed.contains(c.code()) ? "yes" : "no").append('\n');
        }
        return sb.toString();
    }

    private static boolean looksLikeHeader(List<String> fields) {
        String first = fields.get(0).toLowerCase(Locale.ROOT);
        return first.equals("code") || first.equals("course code");
    }

    private static boolean isYes(String value) {
        return switch (value.toLowerCase(Locale.ROOT)) {
            case "yes", "y", "true", "1", "passed", "x", "\u2713", "\u0646\u0639\u0645" -> true;
            default -> false;
        };
    }

    private static String field(List<String> fields, int index) {
        return index < fields.size() ? fields.get(index) : "";
    }

    static List<String> splitLine(String line, char delimiter) {
        List<String> out = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (quoted) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        quoted = false;
                    }
                } else {
                    current.append(ch);
                }
            } else if (ch == '"') {
                quoted = true;
            } else if (ch == delimiter) {
                out.add(current.toString().trim());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        out.add(current.toString().trim());
        return out;
    }

    private static String quote(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}

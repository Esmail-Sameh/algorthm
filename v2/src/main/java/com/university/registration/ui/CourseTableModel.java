package com.university.registration.ui;

import com.university.registration.model.Course;
import com.university.registration.model.CourseAvailability;
import com.university.registration.model.OptimizationResult;
import com.university.registration.service.EligibilityService;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Table model for the catalog plus the student's record (which courses are passed).
 * Availability (passed / eligible / locked) is recomputed after every change so the table is always current.
 */
public class CourseTableModel extends AbstractTableModel {

    public static final int COL_SEMESTER = 0;
    public static final int COL_CODE = 1;
    public static final int COL_TITLE = 2;
    public static final int COL_CREDITS = 3;
    public static final int COL_PREREQ = 4;
    public static final int COL_PASSED = 5;
    public static final int COL_SLOT = 6;
    public static final int COL_STATUS = 7;

    private static final String[] NAMES = {
            "Sem.", "Code", "Title", "Credits", "Prerequisites", "Passed", "Slot", "Status"};
    private static final Class<?>[] TYPES = {
            Integer.class, String.class, String.class, Integer.class, String.class, Boolean.class,
            String.class, String.class};

    private final EligibilityService eligibility = new EligibilityService();
    private final List<Course> courses = new ArrayList<>();
    private final Set<String> passed = new LinkedHashSet<>();
    private List<CourseAvailability> availability = new ArrayList<>();
    private OptimizationResult result; // null = nothing optimized yet

    // ---------- data operations ----------

    public List<Course> courses() {
        return List.copyOf(courses);
    }

    public Set<String> passedCodes() {
        return Set.copyOf(passed);
    }

    public boolean hasCode(String code) {
        return indexOfCode(code, -1) >= 0;
    }

    /** Replaces the whole catalog and the student's passed courses. */
    public void setData(List<Course> newCourses, Set<String> newPassed) {
        courses.clear();
        courses.addAll(newCourses);
        passed.clear();
        passed.addAll(newPassed);
        dataChanged();
    }

    /** Adds the given courses; a course whose code already exists is updated. */
    public void merge(List<Course> incoming, Set<String> incomingPassed) {
        for (Course course : incoming) {
            int existing = indexOfCode(course.code(), -1);
            if (existing >= 0) {
                courses.set(existing, course);
            } else {
                courses.add(course);
            }
        }
        passed.addAll(incomingPassed);
        dataChanged();
    }

    /** @throws IllegalArgumentException if the code already exists */
    public void addCourse(Course course) {
        if (hasCode(course.code())) {
            throw new IllegalArgumentException("A course with code \"" + course.code() + "\" already exists.");
        }
        courses.add(course);
        dataChanged();
    }

    public void removeRows(int[] modelRows) {
        int[] sorted = modelRows.clone();
        Arrays.sort(sorted);
        for (int i = sorted.length - 1; i >= 0; i--) {
            passed.remove(courses.get(sorted[i]).code());
            courses.remove(sorted[i]);
        }
        dataChanged();
    }

    public void applyResult(OptimizationResult newResult) {
        result = newResult;
        refreshRows();
    }

    /** Forgets the last recommendation (for example when the current semester or the limit changes). */
    public void clearResult() {
        result = null;
        refreshRows();
    }

    public CourseAvailability availabilityAt(int row) {
        return availability.get(row);
    }

    public boolean isSelected(int row) {
        return result != null && result.isSelected(courses.get(row));
    }

    /** Codes of the courses that list this row's course as a prerequisite. */
    public List<String> unlocksOf(int row) {
        return eligibility.unlockMap(courses).getOrDefault(courses.get(row).code(), List.of());
    }

    public Course courseAt(int row) {
        return courses.get(row);
    }

    private void dataChanged() {
        result = null;
        recompute();
        fireTableDataChanged();
    }

    private void recompute() {
        availability = new ArrayList<>();
        for (Course course : courses) {
            availability.add(eligibility.evaluate(course, passed));
        }
    }

    private void refreshRows() {
        if (!courses.isEmpty()) {
            fireTableRowsUpdated(0, courses.size() - 1);
        }
    }

    private String statusOf(int row) {
        CourseAvailability a = availability.get(row);
        return switch (a.status()) {
            case PASSED -> "Passed";
            case LOCKED -> "Locked: needs " + String.join(", ", a.missingPrerequisites());
            case ELIGIBLE -> result == null ? "Available" : isSelected(row) ? "Selected" : "Not chosen";
        };
    }

    private int indexOfCode(String code, int ignoreRow) {
        for (int i = 0; i < courses.size(); i++) {
            if (i != ignoreRow && courses.get(i).code().equalsIgnoreCase(code.replaceAll("\\s+", ""))) {
                return i;
            }
        }
        return -1;
    }

    // ---------- TableModel ----------

    @Override
    public int getRowCount() {
        return courses.size();
    }

    @Override
    public int getColumnCount() {
        return NAMES.length;
    }

    @Override
    public String getColumnName(int column) {
        return NAMES[column];
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return TYPES[column];
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return column != COL_STATUS;
    }

    @Override
    public Object getValueAt(int row, int column) {
        Course c = courses.get(row);
        return switch (column) {
            case COL_SEMESTER -> c.semester();
            case COL_CODE -> c.code();
            case COL_TITLE -> c.title();
            case COL_CREDITS -> c.credits();
            case COL_PREREQ -> c.prerequisitesText();
            case COL_PASSED -> passed.contains(c.code());
            case COL_SLOT -> c.slot();
            default -> statusOf(row);
        };
    }

    @Override
    public void setValueAt(Object value, int row, int column) {
        Course old = courses.get(row);
        if (column == COL_PASSED) {
            if (Boolean.TRUE.equals(value)) {
                passed.add(old.code());
            } else {
                passed.remove(old.code());
            }
            afterEdit();
            return;
        }
        try {
            String text = String.valueOf(value);
            Course updated = switch (column) {
                case COL_SEMESTER -> new Course(old.code(), old.title(), old.credits(), old.prerequisites(),
                        old.slot(), parseNumber(value));
                case COL_CODE -> new Course(text, old.title(), old.credits(), old.prerequisites(), old.slot(), old.semester());
                case COL_TITLE -> new Course(old.code(), text, old.credits(), old.prerequisites(), old.slot(), old.semester());
                case COL_CREDITS -> new Course(old.code(), old.title(), parseNumber(value), old.prerequisites(),
                        old.slot(), old.semester());
                case COL_PREREQ -> new Course(old.code(), old.title(), old.credits(), Course.parsePrerequisites(text),
                        old.slot(), old.semester());
                case COL_SLOT -> new Course(old.code(), old.title(), old.credits(), old.prerequisites(), text, old.semester());
                default -> old;
            };
            if (column == COL_CODE) {
                if (indexOfCode(updated.code(), row) >= 0) {
                    return; // duplicate code: ignore the edit
                }
                if (passed.remove(old.code())) {
                    passed.add(updated.code());
                }
            }
            courses.set(row, updated);
            afterEdit();
        } catch (IllegalArgumentException ignored) {
            // invalid edit (empty text, bad credits, self-prerequisite): keep the old value
        }
    }

    private void afterEdit() {
        result = null;
        recompute();
        refreshRows();
    }

    /** An empty cell means 0 (used for "no semester"); anything else must be a whole number. */
    private static int parseNumber(Object value) {
        if (value instanceof Number n) {
            return n.intValue();
        }
        String text = String.valueOf(value).trim();
        return text.isEmpty() || text.equals("-") ? 0 : Integer.parseInt(text);
    }
}

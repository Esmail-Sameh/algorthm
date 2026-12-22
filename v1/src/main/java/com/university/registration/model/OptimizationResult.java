package com.university.registration.model;

import java.util.List;
import java.util.Optional;

/**
 * The outcome of one optimization run.
 *
 * @param selectedCourses recommended courses (in catalog order)
 * @param maxCredits      the credit-hour limit W used for the run
 * @param eligibleCount   courses that were available and therefore considered
 * @param lockedCount     courses excluded because of unmet prerequisites
 * @param passedCount     courses excluded because the student already passed them
 * @param slotConflict    the first lecture slot used by two selected courses, if any
 */
public record OptimizationResult(List<Course> selectedCourses, int maxCredits, int eligibleCount,
                                 int lockedCount, int passedCount, Optional<String> slotConflict) {

    public OptimizationResult {
        selectedCourses = List.copyOf(selectedCourses);
    }

    public int totalCredits() {
        return selectedCourses.stream().mapToInt(Course::credits).sum();
    }

    public int courseCount() {
        return selectedCourses.size();
    }

    public int unusedCredits() {
        return maxCredits - totalCredits();
    }

    /** Credit utilization = (sum ci / W) x 100. */
    public double utilizationPercent() {
        return maxCredits == 0 ? 0 : totalCredits() * 100.0 / maxCredits;
    }

    public boolean isSelected(Course course) {
        return selectedCourses.stream().anyMatch(c -> c.code().equals(course.code()));
    }
}

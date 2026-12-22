package com.university.registration.service;

import com.university.registration.algorithm.KnapsackOptimizer;
import com.university.registration.model.Course;
import com.university.registration.model.CourseAvailability;
import com.university.registration.model.OptimizationResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Application service. Pipeline:
 * <ol>
 *   <li>keep the courses of the semesters up to the student's current semester,</li>
 *   <li>filter them by the student's record (passed courses and prerequisites),</li>
 *   <li>run the knapsack optimizer on the eligible courses only,</li>
 *   <li>build the result (statistics and conflict warning).</li>
 * </ol>
 */
public final class RegistrationService {

    private final KnapsackOptimizer optimizer;
    private final EligibilityService eligibility;

    public RegistrationService() {
        this(new KnapsackOptimizer(), new EligibilityService());
    }

    public RegistrationService(KnapsackOptimizer optimizer, EligibilityService eligibility) {
        this.optimizer = optimizer;
        this.eligibility = eligibility;
    }

    public OptimizationResult optimize(List<Course> catalog, Set<String> passedCodes, int maxCredits) {
        return optimize(catalog, passedCodes, maxCredits, 0);
    }

    /**
     * @param currentSemester only courses of semesters 1..currentSemester (and courses without a semester)
     *                        are considered; 0 or less means all semesters
     */
    public OptimizationResult optimize(List<Course> fullCatalog, Set<String> passedCodes, int maxCredits,
                                       int currentSemester) {
        if (maxCredits <= 0) {
            throw new IllegalArgumentException("Maximum credit hours (W) must be greater than zero.");
        }
        List<Course> catalog = fullCatalog.stream().filter(c -> c.isUpToSemester(currentSemester)).toList();
        List<Course> eligible = new ArrayList<>();
        int locked = 0;
        int passed = 0;
        for (Course course : catalog) {
            CourseAvailability availability = eligibility.evaluate(course, passedCodes);
            switch (availability.status()) {
                case ELIGIBLE -> eligible.add(course);
                case LOCKED -> locked++;
                case PASSED -> passed++;
            }
        }
        List<Course> selected = optimizer.optimize(eligible, maxCredits);
        return new OptimizationResult(selected, maxCredits, eligible.size(), locked, passed,
                ConflictDetector.firstConflict(selected));
    }
}

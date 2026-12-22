package com.university.registration.model;

import java.util.List;

/**
 * Whether a course can be registered by a given student.
 *
 * @param status               PASSED (already completed), ELIGIBLE, or LOCKED (missing prerequisites)
 * @param missingPrerequisites prerequisites the student has not passed yet (only for LOCKED)
 */
public record CourseAvailability(Status status, List<String> missingPrerequisites) {

    public enum Status { PASSED, ELIGIBLE, LOCKED }

    public CourseAvailability {
        missingPrerequisites = List.copyOf(missingPrerequisites);
    }

    public boolean isEligible() {
        return status == Status.ELIGIBLE;
    }
}

package com.university.registration.model;

import java.util.List;

public record CourseAvailability(Status status, List<String> missingPrerequisites) {

    public enum Status { PASSED, ELIGIBLE, LOCKED }

    public CourseAvailability {
        missingPrerequisites = List.copyOf(missingPrerequisites);
    }

    public boolean isEligible() {
        return status == Status.ELIGIBLE;
    }
}

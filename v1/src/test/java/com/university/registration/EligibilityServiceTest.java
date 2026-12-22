package com.university.registration;

import com.university.registration.model.Course;
import com.university.registration.model.CourseAvailability.Status;
import com.university.registration.service.EligibilityService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EligibilityServiceTest {

    private final EligibilityService service = new EligibilityService();
    private final Course cs101 = new Course("CS101", "Intro", 3, List.of(), "");
    private final Course cs201 = new Course("CS201", "DS", 3, List.of("CS101"), "");
    private final Course cs301 = new Course("CS301", "Algo", 3, List.of("CS201", "MA101"), "");

    @Test
    void statuses() {
        Set<String> passed = Set.of("CS101");
        assertEquals(Status.PASSED, service.evaluate(cs101, passed).status());
        assertEquals(Status.ELIGIBLE, service.evaluate(cs201, passed).status());
        assertEquals(Status.LOCKED, service.evaluate(cs301, passed).status());
        assertEquals(List.of("CS201", "MA101"), service.evaluate(cs301, passed).missingPrerequisites());
    }

    @Test
    void unlockMapIsTheReverseOfPrerequisites() {
        var unlocks = service.unlockMap(List.of(cs101, cs201, cs301));
        assertEquals(List.of("CS201"), unlocks.get("CS101"));
        assertEquals(List.of("CS301"), unlocks.get("CS201"));
    }

    @Test
    void validationReportsUnknownAndCircularPrerequisites() {
        Course a = new Course("A", "A", 3, List.of("B"), "");
        Course b = new Course("B", "B", 3, List.of("A"), "");
        assertTrue(service.validateCatalog(List.of(a, b)).stream().anyMatch(s -> s.contains("Circular")));
        assertTrue(service.validateCatalog(List.of(cs301)).stream().anyMatch(s -> s.contains("MA101")));
    }
}

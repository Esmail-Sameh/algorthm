package com.university.registration;

import com.university.registration.model.Course;
import com.university.registration.model.OptimizationResult;
import com.university.registration.service.RegistrationService;
import com.university.registration.util.SampleData;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegistrationServiceTest {

    private final RegistrationService service = new RegistrationService();
    private final SampleData.Sample sample = SampleData.sample();

    @Test
    void lockedAndPassedCoursesAreNeverSelected() {
        OptimizationResult result = service.optimize(sample.courses(), sample.passed(), 21);
        for (Course c : result.selectedCourses()) {
            assertFalse(sample.passed().contains(c.code()), c.code() + " is already passed");
            assertTrue(sample.passed().containsAll(c.prerequisites()), c.code() + " has unmet prerequisites");
        }
        assertFalse(result.selectedCourses().stream().anyMatch(c -> c.code().equals("CS410")));
    }

    @Test
    void countsEligibleLockedAndPassed() {
        OptimizationResult result = service.optimize(sample.courses(), sample.passed(), 18);
        assertEquals(7, result.eligibleCount());
        assertEquals(1, result.lockedCount());
        assertEquals(8, result.passedCount());
    }

    @Test
    void exactFillAtEighteenHours() {
        OptimizationResult result = service.optimize(sample.courses(), sample.passed(), 18);
        assertEquals(18, result.totalCredits());
        assertEquals(100.0, result.utilizationPercent(), 1e-9);
    }

    @Test
    void passingAPrerequisiteUnlocksTheCourse() {
        List<Course> catalog = List.of(
                new Course("A1", "A", 3, List.of(), ""),
                new Course("B1", "B", 3, List.of("A1"), ""));
        assertEquals(List.of("A1"), codes(service.optimize(catalog, Set.of(), 6)));
        assertEquals(List.of("B1"), codes(service.optimize(catalog, Set.of("A1"), 6)));
    }

    @Test
    void detectsSlotConflictsIgnoringCase() {
        List<Course> catalog = List.of(
                new Course("A1", "A", 3, List.of(), "Sun 08:00"),
                new Course("B1", "B", 3, List.of(), "sun 08:00"));
        assertTrue(service.optimize(catalog, Set.of(), 6).slotConflict().isPresent());
    }

    @Test
    void invalidLimitIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.optimize(sample.courses(), sample.passed(), 0));
    }

    @Test
    void courseValidationAndNormalization() {
        assertThrows(IllegalArgumentException.class, () -> new Course("", "T", 3, List.of(), ""));
        assertThrows(IllegalArgumentException.class, () -> new Course("C", "T", 0, List.of(), ""));
        assertThrows(IllegalArgumentException.class, () -> new Course("C", "T", 3, List.of("c"), ""));
        assertEquals("BAS011", new Course("bas 011", "Math", 3, List.of(), "").code());
    }

    private static List<String> codes(OptimizationResult r) {
        return r.selectedCourses().stream().map(Course::code).toList();
    }

    @Test
    void onlyCoursesUpToTheCurrentSemesterAreConsidered() {
        OptimizationResult r = service.optimize(sample.courses(), sample.passed(), 18, 4);
        assertEquals(2, r.eligibleCount());
        assertEquals(8, r.passedCount());
        assertEquals(0, r.lockedCount());
        assertEquals(5, r.totalCredits());
        assertTrue(r.selectedCourses().stream().allMatch(c -> c.semester() <= 4));
    }

    @Test
    void zeroMeansAllSemestersAndUnassignedCoursesAlwaysCount() {
        assertEquals(7, service.optimize(sample.courses(), sample.passed(), 18, 0).eligibleCount());
        List<Course> catalog = List.of(
                new Course("A1", "A", 3, List.of(), "", 5),
                new Course("B1", "B", 3, List.of(), ""));
        assertEquals(List.of("B1"), codes(service.optimize(catalog, Set.of(), 6, 2)));
        assertEquals(List.of("A1", "B1"), codes(service.optimize(catalog, Set.of(), 6, 5)));
    }

    @Test
    void negativeSemesterIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Course("C", "T", 3, List.of(), "", -1));
    }
}

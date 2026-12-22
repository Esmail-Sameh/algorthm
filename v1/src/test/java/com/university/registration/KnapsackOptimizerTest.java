package com.university.registration;

import com.university.registration.algorithm.KnapsackOptimizer;
import com.university.registration.model.Course;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

class KnapsackOptimizerTest {

    private final KnapsackOptimizer optimizer = new KnapsackOptimizer();

    private static List<Course> courses(int... credits) {
        List<Course> list = new ArrayList<>();
        for (int i = 0; i < credits.length; i++) {
            list.add(new Course("C" + i, "Course " + i, credits[i], List.of(), ""));
        }
        return list;
    }

    private static int total(List<Course> list) {
        return list.stream().mapToInt(Course::credits).sum();
    }

    @Test
    void neverExceedsLimitAndFillsExactlyWhenPossible() {
        List<Course> chosen = optimizer.optimize(courses(3, 3, 3, 4, 4, 3, 2, 2, 3), 18);
        assertEquals(18, total(chosen));
    }

    @Test
    void tieBreakPrefersMoreCourses() {
        // 7 hours: {2,5} and {3,4} use 2 courses, {1,2,4} uses 3 -> must pick the 3-course option
        List<Course> chosen = optimizer.optimize(courses(1, 2, 3, 4, 5), 7);
        assertEquals(7, total(chosen));
        assertEquals(3, chosen.size());
    }

    @Test
    void emptyWhenNothingFits() {
        assertTrue(optimizer.optimize(courses(6, 6), 5).isEmpty());
    }

    @Test
    void emptyCatalogGivesEmptyResult() {
        assertTrue(optimizer.optimize(List.of(), 18).isEmpty());
    }

    @Test
    void negativeLimitIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> optimizer.optimize(courses(3), -1));
    }

    @Test
    void matchesBruteForceOnRandomInputs() {
        Random random = new Random(42);
        for (int round = 0; round < 200; round++) {
            int n = 1 + random.nextInt(10);
            int[] credits = new int[n];
            for (int i = 0; i < n; i++) credits[i] = 1 + random.nextInt(6);
            int w = 1 + random.nextInt(25);

            List<Course> chosen = optimizer.optimize(courses(credits), w);

            int bestHours = -1, bestCount = -1;
            for (int mask = 0; mask < (1 << n); mask++) {
                int hours = 0;
                for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) hours += credits[i];
                int count = Integer.bitCount(mask);
                if (hours <= w && (hours > bestHours || (hours == bestHours && count > bestCount))) {
                    bestHours = hours;
                    bestCount = count;
                }
            }
            assertEquals(bestHours, total(chosen), "hours, round " + round);
            assertEquals(bestCount, chosen.size(), "count, round " + round);
        }
    }
}

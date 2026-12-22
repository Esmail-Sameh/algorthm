package com.university.registration.algorithm;

import com.university.registration.model.Course;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;


public final class KnapsackOptimizer {

    private static final long COUNT_BASE = 1_000_000L;

    public List<Course> optimize(List<Course> candidates, int maxCredits) {
        Objects.requireNonNull(candidates, "candidates");
        if (maxCredits < 0) {
            throw new IllegalArgumentException("Maximum credit hours must not be negative.");
        }
        long[][] dp = buildTable(candidates, maxCredits);
        return reconstruct(candidates, dp, maxCredits);
    }

    /** dp[i][w] = best (hours, count) using the first i courses with capacity w. */
    private long[][] buildTable(List<Course> courses, int maxCredits) {
        int n = courses.size();
        long[][] dp = new long[n + 1][maxCredits + 1];
        for (int i = 1; i <= n; i++) {
            int credits = courses.get(i - 1).credits();
            for (int w = 0; w <= maxCredits; w++) {
                dp[i][w] = dp[i - 1][w];                       // skip course i
                if (credits <= w) {                            // take course i
                    long taken = dp[i - 1][w - credits] + credits * COUNT_BASE + 1;
                    if (taken > dp[i][w]) {
                        dp[i][w] = taken;
                    }
                }
            }
        }
        return dp;
    }

    private List<Course> reconstruct(List<Course> courses, long[][] dp, int maxCredits) {
        List<Course> chosen = new ArrayList<>();
        int w = maxCredits;
        for (int i = courses.size(); i >= 1; i--) {
            if (dp[i][w] != dp[i - 1][w]) {
                Course course = courses.get(i - 1);
                chosen.add(course);
                w -= course.credits();
            }
        }
        Collections.reverse(chosen);
        return chosen;
    }
}

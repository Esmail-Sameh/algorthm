package com.university.registration.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Properties;

/**
 * Maps a cumulative GPA to the maximum number of credit hours a student may register,
 * according to the college bylaw. The tiers are data, not code, so another college
 * can be supported by editing {@code bylaw.properties}.
 */
public final class CreditLimitPolicy {

    public static final double MAX_GPA = 4.0;

    /** Students with GPA >= minGpa (and below the next tier) may register up to maxCredits hours. */
    public record Tier(double minGpa, int maxCredits) {
    }

    private final String name;
    private final List<Tier> tiers; // ascending by minGpa

    public CreditLimitPolicy(String name, List<Tier> tiers) {
        if (tiers == null || tiers.isEmpty()) {
            throw new IllegalArgumentException("A bylaw needs at least one tier.");
        }
        List<Tier> sorted = new ArrayList<>(tiers);
        sorted.sort(Comparator.comparingDouble(Tier::minGpa));
        if (sorted.get(0).minGpa() != 0.0) {
            throw new IllegalArgumentException("The first tier must start at GPA 0.00.");
        }
        this.name = name;
        this.tiers = List.copyOf(sorted);
    }

    /** Badr University in Cairo, Faculty of Engineering - Student Guide, Article (4). */
    public static CreditLimitPolicy badrEngineering() {
        return new CreditLimitPolicy("Badr University in Cairo - Faculty of Engineering (Art. 4)",
                List.of(new Tier(0.0, 14), new Tier(2.0, 18), new Tier(3.0, 21)));
    }

    /** Loads /bylaw.properties from the classpath; falls back to the built-in BUC rules. */
    public static CreditLimitPolicy load() {
        try (InputStream in = CreditLimitPolicy.class.getResourceAsStream("/bylaw.properties")) {
            if (in == null) {
                return badrEngineering();
            }
            Properties props = new Properties();
            props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            return fromProperties(props);
        } catch (IOException | RuntimeException e) {
            return badrEngineering();
        }
    }

    /** Keys: {@code name} and {@code tier.N=minGpa:maxCredits}. */
    public static CreditLimitPolicy fromProperties(Properties props) {
        List<Tier> tiers = new ArrayList<>();
        for (String key : props.stringPropertyNames()) {
            if (key.startsWith("tier.")) {
                String[] parts = props.getProperty(key).trim().split(":");
                tiers.add(new Tier(Double.parseDouble(parts[0].trim()), Integer.parseInt(parts[1].trim())));
            }
        }
        return new CreditLimitPolicy(props.getProperty("name", "Custom bylaw"), tiers);
    }

    public String name() {
        return name;
    }

    /** @throws IllegalArgumentException if the GPA is outside 0.00 - 4.00 */
    public int maxCredits(double gpa) {
        return tiers.get(tierIndex(gpa)).maxCredits();
    }

    /** e.g. "GPA 2.00 to below 3.00: up to 18 credit hours". */
    public String describe(double gpa) {
        int i = tierIndex(gpa);
        Tier tier = tiers.get(i);
        String range;
        if (i + 1 < tiers.size()) {
            double next = tiers.get(i + 1).minGpa();
            range = tier.minGpa() == 0.0 ? String.format("GPA below %.2f", next)
                    : String.format("GPA %.2f to below %.2f", tier.minGpa(), next);
        } else {
            range = String.format("GPA %.2f or above", tier.minGpa());
        }
        return range + ": up to " + tier.maxCredits() + " credit hours";
    }

    private int tierIndex(double gpa) {
        if (Double.isNaN(gpa) || gpa < 0 || gpa > MAX_GPA) {
            throw new IllegalArgumentException("GPA must be between 0.00 and 4.00.");
        }
        double rounded = Math.round(gpa * 100) / 100.0; // avoid 2.9999999 style floating errors
        for (int i = tiers.size() - 1; i >= 0; i--) {
            if (rounded >= tiers.get(i).minGpa()) {
                return i;
            }
        }
        return 0;
    }
}

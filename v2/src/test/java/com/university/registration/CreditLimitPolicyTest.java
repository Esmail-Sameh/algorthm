package com.university.registration;

import com.university.registration.service.CreditLimitPolicy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreditLimitPolicyTest {

    private final CreditLimitPolicy policy = CreditLimitPolicy.badrEngineering();

    @Test
    void tiersFollowTheBylaw() {
        assertEquals(14, policy.maxCredits(0.0));
        assertEquals(14, policy.maxCredits(1.99));
        assertEquals(18, policy.maxCredits(2.0));
        assertEquals(18, policy.maxCredits(2.99));
        assertEquals(21, policy.maxCredits(3.0));
        assertEquals(21, policy.maxCredits(4.0));
    }

    @Test
    void floatingPointNoiseDoesNotChangeTheTier() {
        assertEquals(21, policy.maxCredits(2.9999999999));
        assertEquals(18, policy.maxCredits(1.9999999999));
    }

    @Test
    void gpaOutOfRangeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> policy.maxCredits(-0.1));
        assertThrows(IllegalArgumentException.class, () -> policy.maxCredits(4.01));
    }

    @Test
    void descriptionNamesTheRule() {
        assertTrue(policy.describe(2.5).contains("18"));
        assertTrue(policy.describe(3.5).contains("21"));
    }

    @Test
    void loadsTheBundledBylawFile() {
        assertEquals(18, CreditLimitPolicy.load().maxCredits(2.5));
    }
}

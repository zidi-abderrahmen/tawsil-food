package com.ia.tawsilfood.auth;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class AuthAccessTest {
    @Test
    public void activeProfileWithExpectedRoleIsAllowed() {
        UserProfile profile = new UserProfile("Doe", "Jane", "CLIENT", "ACTIVE");

        assertEquals(
                AuthAccessDecision.ALLOWED,
                AuthAccessKt.determineAuthAccess(profile, "CLIENT")
        );
    }

    @Test
    public void activeProfileWithDifferentRoleIsRejected() {
        UserProfile profile = new UserProfile("Doe", "Jane", "DELIVERY", "ACTIVE");

        assertEquals(
                AuthAccessDecision.WRONG_ROLE,
                AuthAccessKt.determineAuthAccess(profile, "CLIENT")
        );
    }

    @Test
    public void pendingAndSuspendedProfilesAreNotAllowed() {
        UserProfile pending = new UserProfile("Doe", "Jane", "DELIVERY", "PENDING");
        UserProfile suspended = new UserProfile("Doe", "Jane", "DELIVERY", "SUSPENDED");

        assertEquals(
                AuthAccessDecision.PENDING,
                AuthAccessKt.determineAuthAccess(pending, "DELIVERY")
        );
        assertEquals(
                AuthAccessDecision.SUSPENDED,
                AuthAccessKt.determineAuthAccess(suspended, "DELIVERY")
        );
    }

    @Test
    public void unknownStatusIsRejected() {
        UserProfile profile = new UserProfile("Doe", "Jane", "CLIENT", "UNKNOWN");

        assertEquals(
                AuthAccessDecision.UNKNOWN_STATUS,
                AuthAccessKt.determineAuthAccess(profile, "CLIENT")
        );
    }
}

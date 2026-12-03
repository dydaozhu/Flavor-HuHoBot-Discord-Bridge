package com.flavor.huhobot;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UpdateCheckerTest {

    @Test
    void comparesNumericVersionParts() {
        assertTrue(UpdateChecker.isNewer("1.0.7", "1.0.6"));
        assertTrue(UpdateChecker.isNewer("1.0.10", "1.0.9"));
        assertFalse(UpdateChecker.isNewer("1.0.6", "1.0.6"));
    }
}

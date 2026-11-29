package com.flavor.huhobot;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReviewFilterTest {

    @Test
    void replacesEachCharacterWithMask() {
        assertEquals("a *******", ReviewFilter.filter("a badword", List.of("badword"), "*"));
    }

    @Test
    void ignoresCaseAndUsesLongestMatch() {
        assertEquals("*******", ReviewFilter.filter("BADWORD", List.of("bad", "badword"), "*"));
    }

    @Test
    void leavesNormalTextUntouched() {
        assertEquals("hello world", ReviewFilter.filter("hello world", List.of("badword"), "*"));
    }
}

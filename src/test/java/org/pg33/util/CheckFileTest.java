package org.pg33.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CheckFileTest {

    @Test
    void testExists() {
        assertTrue(CheckFile.exists("src/test/resources/test.file"));
    }

    @Test
    void testNotExists() {
        assertFalse(CheckFile.exists("src/test/resources/not-real.file"));
    }
}
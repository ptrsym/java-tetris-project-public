package org.pg33.util;

import org.junit.jupiter.api.Test;
import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

class CheckFileTest {

    @Test
    void testExists() {
        // Use the compiled test-classes path that actually exists
        String filePath = "target" + File.separator + "test-classes" + File.separator + "test.file";
        assertTrue(CheckFile.exists(filePath), "test.file should exist in target/test-classes");
    }

    @Test
    void testNotExists() {
        String filePath = "target" + File.separator + "test-classes" + File.separator + "not-real.file";
        assertFalse(CheckFile.exists(filePath), "not-real.file should not exist");
    }
    
    @Test
    void testExistsWithPomFile() {
        // Test with a file we know exists in the project root
        String filePath = "pom.xml";
        assertTrue(CheckFile.exists(filePath), "pom.xml should exist in project root");
    }
    
    @Test
    void testExistsWithAbsolutePath() {
        // Get the absolute path to test.file
        File testFile = new File("target/test-classes/test.file");
        String absolutePath = testFile.getAbsolutePath();
        assertTrue(CheckFile.exists(absolutePath), "test.file should exist at absolute path");
    }
}
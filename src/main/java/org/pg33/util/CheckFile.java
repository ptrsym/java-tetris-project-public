package org.pg33.util;

import org.pg33.view.SettingsView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;

public class CheckFile {
    /**
     * The Logger for this class.
     * <br><br>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<br><br>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<br><br>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(CheckFile.class);

    public static boolean exists(String filePath) {
        File file = new File(filePath);
        return file.exists();
    }
}

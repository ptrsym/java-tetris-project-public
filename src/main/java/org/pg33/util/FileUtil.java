package org.pg33.util;

import com.google.gson.Gson;
import org.pg33.Tetris;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileWriter;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Objects;

/**
 * This Class is used for file related operations within this application.
 */
public class FileUtil {
    /**
     * The Logger for this class.
     * <br><br>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<br><br>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<br><br>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(FileUtil.class);

    /**
     * This Property is the current directory of the Application.
     */
    static String path = System.getProperty("user.dir");

    /**
     * This Method is used to save the given Object as a JSON file with the given fileName
     *
     * @param object   Object to convert to JSON and write to file
     * @param fileName The File Name to use when writing the file
     */
    public static void saveToJson(Object object, String fileName) {
        Gson gson = new Gson();

        try (FileWriter outFile = new FileWriter(fileName, false)) {
            gson.toJson(object, outFile);
            logger.debug("Saved JSON Data to: {}", path + fileName);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * This Method is used to load the String from a JSON file from the given fileName.
     *
     * @param fileName File to load the JSON from
     * @return String of the loaded JSON
     */
    public static String loadFromJsonFile(String fileName) {

        String filePath = path + "/" + fileName;

        String jsonString;
        if (CheckFile.exists(filePath)) {
            logger.info("{} save file exists", fileName);
            try {
                jsonString = Files.readString(Paths.get(filePath));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            logger.info("{} save file does not exist, falling back to resource file instead.", fileName);
            try {
                jsonString = Files.readString(Paths.get(Objects.requireNonNull(Tetris.class.getClassLoader().getResource(fileName)).toURI()));
            } catch (IOException | URISyntaxException e) {
                throw new RuntimeException(e);
            }
        }
        logger.debug("Loaded JSON Data: {}", jsonString);

        return jsonString;
    }
}

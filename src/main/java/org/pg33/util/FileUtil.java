package org.pg33.util;

import com.google.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.stream.Collectors;

/**
 * This Class is used for file related operations within this application.
 */
public class FileUtil {
    /**
     * The Logger for this class.
     * <p>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<p>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<p>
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
     *
     * @return String of the loaded JSON
     */
    public static String loadFromJsonFile(String fileName) {

        String filePath = path + "/" + fileName;

        String jsonString;
        if (CheckFile.exists(filePath)) {
            logger.info("{} file exists", fileName);
            try {
                jsonString = Files.readString(Paths.get(filePath));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            logger.info("{} save file does not exist, falling back to resource file instead.", fileName);
            InputStream inputStream = FileUtil.class.getClassLoader().getResourceAsStream("Default/" + fileName);
            jsonString = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))
                    .lines()
                    .collect(Collectors.joining("\n"));
        }
        logger.debug("Loaded JSON Data: {}", jsonString);

        return jsonString;
    }

    /**
     * This Method is used to remove a saved json file in the same directory as the .jar
     *
     * @param fileName The File Name to use when writing the file
     */
    public static void removeJsonFile(String fileName) {
        String filePath = path + "/" + fileName;

        if (CheckFile.exists(filePath)) {
            logger.info("{} file exists", fileName);
            File file = new File(filePath);
            if (file.delete()) {
                logger.info("{} successfully removed.", fileName);
            } else {
                logger.info("{} removal failed.", fileName);
            }

        }
    }
}

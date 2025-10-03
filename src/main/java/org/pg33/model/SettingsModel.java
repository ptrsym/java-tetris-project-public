package org.pg33.model;

import com.google.gson.Gson;
import org.pg33.util.CheckFile;
import org.pg33.util.FileUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * This Model Class holds the current game settings, either loaded from default or JSON file in the same directory as the .jar.
 */
public class SettingsModel {
    /**
     * The Logger for this class.
     * <p>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<p>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<p>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(SettingsModel.class);

    private static SettingsModel instance = null;
    private Boolean extendedPlayEnabled;
    private Boolean musicEnabled;
    private Boolean soundFXEnabled;
    private Integer fieldWidth;
    private Integer fieldHeight;
    private Integer level;
    private Integer musicVolume;
    private Integer soundFXVolume;
    private String player1Type;
    private String player2Type;

    //Default constructor if no file provided
    private SettingsModel() {
        extendedPlayEnabled = false;
        musicEnabled = false;
        soundFXEnabled = false;
        fieldWidth = 10;
        fieldHeight = 20;
        level = 1;
        musicVolume = 100;
        soundFXVolume = 100;
        player1Type = "Human";
        player2Type = "Human";
    }

    SettingsModel(String file)
    {
        Gson gson = new Gson();
        String json_string = FileUtil.loadFromJsonFile(file);

        // Deserialize into a temporary object
        SettingsModel loaded = gson.fromJson(json_string, SettingsModel.class);

        // Copy loaded values into THIS instance
        this.extendedPlayEnabled = loaded.extendedPlayEnabled;
        this.musicEnabled = loaded.musicEnabled;
        this.soundFXEnabled = loaded.soundFXEnabled;
        this.fieldWidth = loaded.fieldWidth;
        this.fieldHeight = loaded.fieldHeight;
        this.level = loaded.level;
        this.musicVolume = loaded.musicVolume;
        this.soundFXVolume = loaded.soundFXVolume;
        this.player1Type = loaded.player1Type;
        this.player2Type = loaded.player2Type;

//        System.out.println("SettingsModel loaded from file: " + file);
        logger.info("SettingsModel loaded from file: {}", file);
    }

    public static SettingsModel getInstance() {
        //Lazy initialization of Settings model for argumented construction
        //Lazy because it'll only initialize after something asks for it, not because I'm lazy, which I am.
        if(instance == null)
        {
            if(CheckFile.exists("Tetris-Settings.json")){
                instance = new SettingsModel("Tetris-Settings.json");
            }else {
                instance = new SettingsModel();
            }
        }
        return instance;
    }

    // Member Functions: Getters
    public Boolean getExtendedPlayEnabled() { return extendedPlayEnabled; }
    public Boolean getMusicEnabled() { return musicEnabled; }
    public Boolean getSoundFXEnabled() { return soundFXEnabled; }
    public Integer getFieldWidth() { return fieldWidth; }
    public Integer getFieldHeight() { return fieldHeight; }
    public Integer getLevel() { return level; }
    public Integer getMusicVolume() { return musicVolume; }
    public Integer getSoundFXVolume() { return soundFXVolume; }
    public String getPlayer1Type() { return player1Type; }
    public String getPlayer2Type() { return player2Type; }

    // Member Functions: Setters
    public void setExtendedPlayEnabled(Boolean status) { this.extendedPlayEnabled = status; }
    public void setMusicEnabled(Boolean status) { this.musicEnabled = status; }
    public void setSoundFXEnabled(Boolean status) { this.soundFXEnabled = status; }
    public void setFieldWidth(Integer fieldWidth) { this.fieldWidth = fieldWidth; }
    public void setFieldHeight(Integer fieldHeight) { this.fieldHeight = fieldHeight; }
    public void setLevel(Integer level) { this.level = level; }
    public void setMusicVolume(Integer volume) { this.musicVolume = volume; }
    public void setSoundFXVolume(Integer volume) { this.soundFXVolume = volume; }
    public void setPlayer1Type(String player1Type) { this.player1Type = player1Type; }
    public void setPlayer2Type(String player2Type) { this.player2Type = player2Type; }
}

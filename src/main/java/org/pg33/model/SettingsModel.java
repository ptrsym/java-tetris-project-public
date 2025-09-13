package org.pg33.model;

/**
 * This Model Class holds the current game settings, either loaded from default or JSON file in the same directory as the .jar.
 */
public class SettingsModel {
    private static final SettingsModel instance = new SettingsModel();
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
    private double aspetRatio;

    private SettingsModel() {
    }

    public static SettingsModel getInstance() {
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
    public double getAspetRatio() { return aspetRatio; }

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
    public void setAspetRatio(double aspetRatio) { this.aspetRatio = aspetRatio; }
}

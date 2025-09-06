package org.pg33.model;

public class SettingsModel {
    private static final SettingsModel instance = new SettingsModel();
    private Boolean aiPlayEnabled;
    private Boolean extendedPlayEnabled;
    private Boolean musicEnabled;
    private Boolean soundFXEnabled;
    private Integer fieldWidth;
    private Integer fieldHeight;
    private Integer level;
    private Integer musicVolume;
    private Integer soundFXVolume;

    private SettingsModel() {
    }

    public static SettingsModel getInstance() {
        return instance;
    }

    // Member Functions: Getters
    public Boolean getAiPlayEnabled() { return aiPlayEnabled; }
    public Boolean getExtendedPlayEnabled() { return extendedPlayEnabled; }
    public Boolean getMusicEnabled() { return musicEnabled; }
    public Boolean getSoundFXEnabled() { return soundFXEnabled; }
    public Integer getFieldWidth() { return fieldWidth; }
    public Integer getFieldHeight() { return fieldHeight; }
    public Integer getLevel() { return level; }
    public Integer getMusicVolume() { return musicVolume; }
    public Integer getSoundFXVolume() { return soundFXVolume; }

    // Member Functions: Setters
    public void setAiPlayEnabled(Boolean status) { this.aiPlayEnabled = status; }
    public void setExtendedPlayEnabled(Boolean status) { this.extendedPlayEnabled = status; }
    public void setMusicEnabled(Boolean status) { this.musicEnabled = status; }
    public void setSoundFXEnabled(Boolean status) { this.soundFXEnabled = status; }
    public void setFieldWidth(Integer fieldWidth) { this.fieldWidth = fieldWidth; }
    public void setFieldHeight(Integer fieldHeight) { this.fieldHeight = fieldHeight; }
    public void setLevel(Integer level) { this.level = level; }
    public void setMusicVolume(Integer volume) { this.musicVolume = volume; }
    public void setSoundFXVolume(Integer volume) { this.soundFXVolume = volume; }
}

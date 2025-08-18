package org.pg33.ui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Slider;
import org.pg33.model.Settings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SettingsController {
    static final Logger logger = LoggerFactory.getLogger(SettingsController.class);
    @FXML private Button buttonBackSave;
    @FXML private Button buttonBackReset;
    @FXML private CheckBox settingAIPlayEnabled;
    @FXML private CheckBox settingExtendedPlayEnabled;
    @FXML private CheckBox settingMusicEnabled;
    @FXML private CheckBox settingSoundFXEnabled;
    @FXML private Slider settingFieldWidth;
    @FXML private Slider settingFieldHeight;
    @FXML private Slider settingStartLevel;
    @FXML private Slider settingMusicVolume;
    @FXML private Slider settingSoundFXVolume;

    private final Settings settings = Settings.getInstance();

    private StageController stageController;

    public void injectStageController(StageController stageController) {
        this.stageController = stageController;
        logger.debug("Stage Controller Loaded: {}", this.stageController);
        applySettings();
    }

    public void backToMainMenu() {
        logger.debug("Stage Controller change scene from Settings to: MainMenu");
        stageController.changeSceneTo("MainMenu");
    }

    //Member FXML onAction Functions
    // Resets the FXML elements to the settings value if "Return to Main Menu Button" is clicked
    @FXML
    private void resetSettings(ActionEvent actionEvent) {
        settingAIPlayEnabled.setSelected(settings.getAiPlayEnabled());
        settingExtendedPlayEnabled.setSelected(settings.getExtendedPlayEnabled());
        settingMusicEnabled.setSelected(settings.getMusicEnabled());
        settingSoundFXEnabled.setSelected(settings.getSoundFXEnabled());
        settingFieldWidth.setValue(settings.getFieldWidth());
        settingFieldHeight.setValue(settings.getFieldHeight());
        settingStartLevel.setValue(settings.getLevel());
        settingMusicVolume.setValue(settings.getMusicVolume());
        settingSoundFXVolume.setValue(settings.getSoundFXVolume());
        backToMainMenu();
    }

    // applies the FXML elements values to the settings value if "Save Setting and Return to Main Menu Button" is clicked
    @FXML
    public void saveSettings(ActionEvent actionEvent) {
        applySettings();
        backToMainMenu();
    }

    // applies the FXML elements values to the settings value on game start or saving settings
    private void applySettings() {
        settings.setAiPlayEnabled(settingAIPlayEnabled.isSelected());
        settings.setExtendedPlayEnabled(settingExtendedPlayEnabled.isSelected());
        settings.setMusicEnabled(settingMusicEnabled.isSelected());
        settings.setSoundFXEnabled(settingSoundFXEnabled.isSelected());
        settings.setFieldWidth((int) settingFieldWidth.getValue());
        settings.setFieldHeight((int) settingFieldHeight.getValue());
        settings.setLevel((int) settingStartLevel.getValue());
        settings.setMusicVolume((int) settingMusicVolume.getValue());
        settings.setSoundFXVolume((int) settingSoundFXVolume.getValue());
    }

    // TODO: add getters for each setting or method to change/update that need to be updated by them
}

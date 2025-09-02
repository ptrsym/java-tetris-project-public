package org.pg33.view;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Slider;
import org.pg33.controller.StageController;
import org.pg33.model.SettingsModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SettingsView {
    static final Logger logger = LoggerFactory.getLogger(SettingsView.class);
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

    private final SettingsModel settingsModel = SettingsModel.getInstance();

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
        settingAIPlayEnabled.setSelected(settingsModel.getAiPlayEnabled());
        settingExtendedPlayEnabled.setSelected(settingsModel.getExtendedPlayEnabled());
        settingMusicEnabled.setSelected(settingsModel.getMusicEnabled());
        settingSoundFXEnabled.setSelected(settingsModel.getSoundFXEnabled());
        settingFieldWidth.setValue(settingsModel.getFieldWidth());
        settingFieldHeight.setValue(settingsModel.getFieldHeight());
        settingStartLevel.setValue(settingsModel.getLevel());
        settingMusicVolume.setValue(settingsModel.getMusicVolume());
        settingSoundFXVolume.setValue(settingsModel.getSoundFXVolume());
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
        settingsModel.setAiPlayEnabled(settingAIPlayEnabled.isSelected());
        settingsModel.setExtendedPlayEnabled(settingExtendedPlayEnabled.isSelected());
        settingsModel.setMusicEnabled(settingMusicEnabled.isSelected());
        settingsModel.setSoundFXEnabled(settingSoundFXEnabled.isSelected());
        settingsModel.setFieldWidth((int) settingFieldWidth.getValue());
        settingsModel.setFieldHeight((int) settingFieldHeight.getValue());
        settingsModel.setLevel((int) settingStartLevel.getValue());
        settingsModel.setMusicVolume((int) settingMusicVolume.getValue());
        settingsModel.setSoundFXVolume((int) settingSoundFXVolume.getValue());
    }

    // TODO: add getters for each setting or method to change/update that need to be updated by them
}

package org.pg33.view;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Slider;
import org.pg33.controller.StageController;
import org.pg33.model.SettingsModel;
import org.pg33.util.FileUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Class to control the layout/view of the Settings Screen
 */
public class SettingsView {
    /**
     * The Logger for this class.
     * <br><br>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<br><br>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<br><br>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(SettingsView.class);
    /**
     * The instance of SettingsModel class used to store current game settings.
     */
    private final SettingsModel settingsModel = SettingsModel.getInstance();
    /**
     * FXML Button element for the Back button.
     */
    @FXML
    private Button buttonBack;
    /**
     * FXML Checkbox element for the AI Play Enable setting.
     */
    @FXML
    private CheckBox settingAIPlayEnabled;
    /**
     * FXML Checkbox element for the Extended Play Enable setting.
     */
    @FXML
    private CheckBox settingExtendedPlayEnabled;
    /**
     * FXML Checkbox element for the Music Enable setting.
     */
    @FXML
    private CheckBox settingMusicEnabled;
    /**
     * FXML Checkbox element for the Sound FX Enable settings.
     */
    @FXML
    private CheckBox settingSoundFXEnabled;
    /**
     * FXML Slider element for the Game Grid Field Width setting.
     */
    @FXML
    private Slider settingFieldWidth;
    /**
     * FXML Slider element for the Game Grid Field Height setting.
     */
    @FXML
    private Slider settingFieldHeight;
    /**
     * FXML Slider element for the Start Level setting.
     */
    @FXML
    private Slider settingStartLevel;
    /**
     * FXML Slider element for the Music Volume setting.
     */
    @FXML
    private Slider settingMusicVolume;
    /**
     * FXML Slider element for the Sound FX Volume setting.
     */
    @FXML
    private Slider settingSoundFXVolume;
    /**
     * The instance of the StageController class used to control view classes.
     */
    private StageController stageController;

    /**
     * This method is used to inject the StageController into the instance of this class, allowing it to access it to change screens etc.
     * <br>
     *
     * @param stageController This is the main application StageController
     */
    public void injectStageController(StageController stageController) {
        this.stageController = stageController;
        logger.debug("Stage Controller Loaded: {}", this.stageController);
        //Instead of lazy put constructors eval function here
        SettingsModel.getInstance();
        reapplySettings();
    }

    /**
     * Method to instruct the StageController to change the scene back to the Main Menu
     */
    public void backToMainMenu() {
        stageController.changeSceneTo("MainMenu");
    }

    /**
     * Method to reset the settingsView back to the settingsModel values.
     */
    private void resetSettings() {
        settingAIPlayEnabled.setSelected(settingsModel.getAiPlayEnabled());
        settingExtendedPlayEnabled.setSelected(settingsModel.getExtendedPlayEnabled());
        settingMusicEnabled.setSelected(settingsModel.getMusicEnabled());
        settingSoundFXEnabled.setSelected(settingsModel.getSoundFXEnabled());
        settingFieldWidth.setValue(settingsModel.getFieldWidth());
        settingFieldHeight.setValue(settingsModel.getFieldHeight());
        settingStartLevel.setValue(settingsModel.getLevel());
        settingMusicVolume.setValue(settingsModel.getMusicVolume());
        settingSoundFXVolume.setValue(settingsModel.getSoundFXVolume());
    }

    /**
     * Method to save each property of the settingsView to the corresponding settingsModel values.
     */
    private void reapplySettings() {

        //Set all view elements
        settingAIPlayEnabled.setSelected(settingsModel.getAiPlayEnabled());
        settingExtendedPlayEnabled.setSelected(settingsModel.getExtendedPlayEnabled());
        settingMusicEnabled.setSelected(settingsModel.getMusicEnabled());
        settingSoundFXEnabled.setSelected(settingsModel.getSoundFXEnabled());
        settingFieldWidth.setValue(settingsModel.getFieldWidth());
        settingFieldHeight.setValue(settingsModel.getFieldHeight());
        settingStartLevel.setValue(settingsModel.getLevel());
        settingMusicVolume.setValue(settingsModel.getMusicVolume());
        settingSoundFXVolume.setValue(settingsModel.getSoundFXVolume());
    }
    /**
     * Method to save each property of the settingsView to the corresponding settingsModel values.
     */
    private void applyToModel(){
        //Set model values based on what set in view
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

    /**
     * Method to Return to the Main Menu, and get user to confirm whether to save the settings or not.
     * <br><br>
     * @param actionEvent
     * The actionEvent produced by the FXML Element
     */
    public void backButtonClicked(ActionEvent actionEvent) {
        logger.debug("Return to Main Menu. Save Settings, Yes or No?");
        stageController.saveSettingsConfirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                logger.debug("Return to Main Menu: Yes");
                applyToModel();
                FileUtil.saveToJson(SettingsModel.getInstance(), "Tetris-Settings.json");
            } else {
                logger.debug("Return to Main Menu: No");
                reapplySettings();
            }
            backToMainMenu();
        });
    }
}

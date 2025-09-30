package org.pg33.view;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import org.pg33.controller.SoundController;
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
     * <p>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<p>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<p>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(SettingsView.class);


    /**
     * The instance of SettingsModel class used to store current game settings.
     */
    private final SettingsModel settingsModel = SettingsModel.getInstance();


    /**
     * FXML HBox element which contains the Radio Buttons for Player 1's Type.
     */
    @FXML
    private HBox player1RadioGroup;
    /**
     * FXML HBox element which contains the Radio Buttons for Player 2's Type. Used to Disable Player 2 Type selection.
     */
    @FXML
    private HBox player2RadioGroup;
    /**
     * FXML ToggleGroup element for the Radio Buttons for Player 1's Type selection.
     */
    @FXML
    private ToggleGroup player1ToggleGroup;
    /**
     * FXML ToggleGroup element for the Radio Buttons for Player 2's Type selection.
     */
    @FXML
    private ToggleGroup player2ToggleGroup;
    /**
     * FXML StackPane element as the root element containing the layout for the settings screen.
     */
    @FXML
    private StackPane screenSettings;
    /**
     * FXML Button element for the Back button. Triggers return to main menu
     */
    @FXML
    private Button buttonBack;
    /**
     * FXML Checkbox element for the Extended Play Enable setting. Enable/Disable Player 2, and Player 2 Type Selection.
     */
    @FXML
    private CheckBox settingExtendedPlayEnabled;
    /**
     * FXML Checkbox element to Enable/Disable Music in the Game. If disabled, will disable the Music Volume Slider.
     */
    @FXML
    private CheckBox settingMusicEnabled;
    /**
     * FXML Checkbox element to Enable/Disable Sound FX in the Game. If disabled, will disable the Sound FX Volume Slider
     */
    @FXML
    private CheckBox settingSoundFXEnabled;
    /**
     * FXML Slider element for the Game Grid Field Width setting. Controllers both Player 1 & 2 Game Grid Width (Columns).
     */
    @FXML
    private Slider settingFieldWidth;
    /**
     * FXML Slider element for the Game Grid Field Height setting. Controllers both Player 1 & 2 Game Grid Height (Rows).
     */
    @FXML
    private Slider settingFieldHeight;
    /**
     * FXML Slider element to set the Player Start Level in the Game.
     */
    @FXML
    private Slider settingStartLevel;
    /**
     * FXML Slider element to set the Music Volume.
     */
    @FXML
    private Slider settingMusicVolume;
    /**
     * FXML Slider element to set the Sound FX Volume.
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
        reapplySettings();

        // Music enable/disable live update
        settingMusicEnabled.selectedProperty().addListener((obs, oldVal, newVal) -> {
            musicEnableCheckbox(); // update label and slider state
            settingsModel.setMusicEnabled(newVal); // update model first
            if (newVal) SoundController.getInstance().playMusic(SoundController.Music.THEME);
            else SoundController.getInstance().stopMusic();
        });

        // Music volume slider live update
        settingMusicVolume.valueProperty().addListener((obs, oldVal, newVal) -> {
            settingsModel.setMusicVolume(newVal.intValue());
            // MusicController will read volume from model internally when playing
            SoundController.getInstance().updateMusicVolume();
        });

        // Sound FX volume slider live update with sample effect
        settingSoundFXVolume.valueProperty().addListener((obs, oldVal, newVal) -> {
            settingsModel.setSoundFXVolume(newVal.intValue());
            // Play sample effect using current settings
            if (settingSoundFXEnabled.isSelected()) {
                SoundController.getInstance().playEffect(SoundController.Effect.FEEDBACK);
            }
        });

        // Sound FX enable/disable label update
        settingSoundFXEnabled.selectedProperty().addListener((obs, oldVal, newVal) -> {
            soundFXEnableCheckbox(); // update label and slider state
        });
        
        // Field size change listeners to enable/disable AI option
        settingFieldWidth.valueProperty().addListener((obs, oldVal, newVal) -> {
            updateAIAvailability();
        });
        
        settingFieldHeight.valueProperty().addListener((obs, oldVal, newVal) -> {
            updateAIAvailability();
        });

        if (settingMusicEnabled.isSelected()) {
//            SoundController.getInstance().playMusic(SoundController.Music.THEME);
        } else {
            SoundController.getInstance().stopMusic();
        }

    }

    /**
     * Method to instruct the StageController to change the scene back to the Main Menu
     */
    public void backToMainMenu() {
        stageController.changeScreenTo("MainMenu");
    }

    /**
     * Method to save each property of the settingsView to the corresponding settingsModel values.
     */
    private void reapplySettings() {
        //Set all view elements
        settingExtendedPlayEnabled.setSelected(settingsModel.getExtendedPlayEnabled());
        settingMusicEnabled.setSelected(settingsModel.getMusicEnabled());
        settingSoundFXEnabled.setSelected(settingsModel.getSoundFXEnabled());
        settingFieldWidth.setValue(settingsModel.getFieldWidth());
        settingFieldHeight.setValue(settingsModel.getFieldHeight());
        settingStartLevel.setValue(settingsModel.getLevel());
        settingMusicVolume.setValue(settingsModel.getMusicVolume());
        settingSoundFXVolume.setValue(settingsModel.getSoundFXVolume());

        //Set the Radio Button for each player to the types from the SettingsModel
        player1ToggleGroup.selectToggle(getRadioButtonByText(player1ToggleGroup, settingsModel.getPlayer1Type()));
        player2ToggleGroup.selectToggle(getRadioButtonByText(player2ToggleGroup, settingsModel.getPlayer2Type()));

        //Set the Checkbox Text and TextColour, Enable/Disable shared element to match the Selection State.
        musicEnableCheckbox();
        soundFXEnableCheckbox();
        extendedModeEnableCheckbox();
        
        // Update AI availability based on current field size
        updateAIAvailability();
    }

    /**
     * Method to save each property of the settingsView to the corresponding settingsModel values.
     */
    private void applyToModel(){
        //Set model values based on what set in view
        settingsModel.setExtendedPlayEnabled(settingExtendedPlayEnabled.isSelected());
        settingsModel.setMusicEnabled(settingMusicEnabled.isSelected());
        settingsModel.setMusicVolume((int) settingMusicVolume.getValue());
        settingsModel.setSoundFXEnabled(settingSoundFXEnabled.isSelected());
        settingsModel.setSoundFXVolume((int) settingSoundFXVolume.getValue());
        settingsModel.setExtendedPlayEnabled(settingExtendedPlayEnabled.isSelected());
        settingsModel.setFieldWidth((int) settingFieldWidth.getValue());
        settingsModel.setFieldHeight((int) settingFieldHeight.getValue());
        settingsModel.setLevel((int) settingStartLevel.getValue());

        //Set the Player types from the selected Radio Button for each player
        settingsModel.setPlayer1Type(((RadioButton) player1ToggleGroup.getSelectedToggle()).getText());
        settingsModel.setPlayer2Type(((RadioButton) player2ToggleGroup.getSelectedToggle()).getText());

        //Set the Checkbox Text and TextColour, Enable/Disable shared element to match the Selection State.
        musicEnableCheckbox();
        soundFXEnableCheckbox();
        extendedModeEnableCheckbox();
    }

    /**
     * Method to Return to the Main Menu, and get user to confirm whether to save the settings or not.
     * <p>
     *
     * @param actionEvent The actionEvent produced by the FXML Element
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

    /**
     * Method to update the given Checkbox's text to Enabled/Disabled depending on it's selection state.
     *
     * @param checkBox The CheckBox element to update
     */
    public void setCheckboxLabel(CheckBox checkBox) {
        logger.debug("Checkbox Updated: {}; ", checkBox);
        checkBox.getStyleClass().remove(1);
        if (checkBox.isSelected()) {
            checkBox.getStyleClass().add("text-setting-option-enabled");
            checkBox.setText("Enabled");
        } else {
            checkBox.getStyleClass().add("text-setting-option-disabled");
            checkBox.setText("Disabled");
        }
    }

    /**
     * Method to set the Music Enable Checkbox Text and enable/disable the volume slider.
     */
    public void musicEnableCheckbox() {
        logger.debug("Toggling Music and Music Volume slider.");
        setCheckboxLabel(settingMusicEnabled);
        settingMusicVolume.setDisable(!settingMusicEnabled.isSelected());
    }

    /**
     * Method to set the Sound FX Enable Checkbox Text and enable/disable the volume slider.
     */
    public void soundFXEnableCheckbox() {
        logger.debug("Toggling Sound FX and Sound FX Volume slider.");
        setCheckboxLabel(settingSoundFXEnabled);
        settingSoundFXVolume.setDisable(!settingSoundFXEnabled.isSelected());
    }

    /**
     * Method to set the Extended Play Enable Checkbox Text and enable/disable the Radio group.
     */
    public void extendedModeEnableCheckbox() {
        logger.debug("Toggling Player 2 and Player 2 Type Selection Radio Buttons.");
        setCheckboxLabel(settingExtendedPlayEnabled);
        player2RadioGroup.setDisable(!settingExtendedPlayEnabled.isSelected());
    }

    /**
     * Method triggered by Radio Button to set the Music Enable Checkbox Text and enable/disable the volume slider.
     */
    public void musicEnableCheckbox(ActionEvent actionEvent) {
        musicEnableCheckbox();
    }

    /**
     * Method triggered by Radio Button to set the Sound FX Enable Checkbox Text and enable/disable the volume slider.
     */
    public void soundFXEnableCheckbox(ActionEvent actionEvent) {
        soundFXEnableCheckbox();
    }

    /**
     * Method triggered by Radio Button to set the Extended Play Enable Checkbox Text and enable/disable the Radio group.
     */
    public void extendedModeEnableCheckbox(ActionEvent actionEvent) {
        extendedModeEnableCheckbox();
    }

    /**
     * Method to get the RadioButton in a Toggle Group by its text value.
     *
     * @param toggleGroup The ToggleGroup to look for the RadioButton
     * @param string      The Text String to compare to the RadioButton Text
     * @return The Matching RadioButton or null if not found
     */
    private RadioButton getRadioButtonByText(ToggleGroup toggleGroup, String string) {
        logger.debug("Getting Radio Button in group: {}; for of Type: {}", toggleGroup, string);
        for (Toggle toggle : toggleGroup.getToggles()) {
            RadioButton radioButton = (RadioButton) toggle;
            if (radioButton.getText().equals(string)) {
                return radioButton;
            }
        }
        return null;
    }
    
    /**
     * Method to enable/disable AI radio buttons based on whether field size is standard (10x20).
     * AI is only trained for the standard Tetris field size.
     */
    private void updateAIAvailability() {
        boolean isStandardSize = (settingFieldWidth.getValue() == 10.0 && settingFieldHeight.getValue() == 20.0);
        
        // Get the AI radio buttons for both players
        RadioButton player1AIButton = getRadioButtonByText(player1ToggleGroup, "AI");
        RadioButton player2AIButton = getRadioButtonByText(player2ToggleGroup, "AI");
        
        // Enable/disable AI buttons based on field size
        if (player1AIButton != null) {
            player1AIButton.setDisable(!isStandardSize);
            
            // If AI is currently selected but field size is not standard, switch to Human
            if (!isStandardSize && player1AIButton.isSelected()) {
                RadioButton humanButton = getRadioButtonByText(player1ToggleGroup, "Human");
                if (humanButton != null) {
                    humanButton.setSelected(true);
                }
            }
        }
        
        if (player2AIButton != null) {
            player2AIButton.setDisable(!isStandardSize);
            
            // If AI is currently selected but field size is not standard, switch to Human
            if (!isStandardSize && player2AIButton.isSelected()) {
                RadioButton humanButton = getRadioButtonByText(player2ToggleGroup, "Human");
                if (humanButton != null) {
                    humanButton.setSelected(true);
                }
            }
        }
        
        logger.debug("AI availability updated. Standard size (10x20): {}", isStandardSize);
    }
}

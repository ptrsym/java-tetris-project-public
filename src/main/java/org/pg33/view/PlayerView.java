package org.pg33.view;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.BoxBlur;
import javafx.scene.layout.*;
import javafx.scene.paint.Paint;
import org.pg33.controller.GameController;
import org.pg33.controller.StageController;
import org.pg33.controller.ui.PlayerController;
import org.pg33.model.SettingsModel;
import org.pg33.model.game.TetrisGameState;
import org.pg33.model.grid.GameGrid;
import org.pg33.model.grid.NextBlockGrid;
import org.pg33.model.tetromino.Tetromino;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * Class to control the layout/view of the Game Screen
 */
public class PlayerView {
    /**
     * The Logger for this class.
     * <p>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<p>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<p>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(PlayerView.class);

    /**
     * FXML Button element triggers the start of a game.
     */
    @FXML
    private Button playerStartButton;

    /**
     * FXML StackPane element the Game layout, and Start, Pause, GameOver, and New HighScore GameOver Screens.
     */
    @FXML
    private StackPane screenGamePlayer;
    /**
     * FXML HBox element which contains the Players Game Details Pane and Game Grid.
     */
    @FXML
    private HBox gameScreen;
    /**
     * FXML Label element for updating the Music Staus.
     */
    @FXML
    private Label musicStatusLabel;
    /**
     * FXML Label element for updating the Sound Staus.
     */
    @FXML
    private Label soundStatusLabel;
    /**
     * FXML TextField element for the player to enter their name.
     */
    @FXML
    private TextField enterNameField;

    /**
     * FXML Label element for displaying the player's name in the current game.
     */
    @FXML
    private Label playerGameNameLabel;
    /**
     * FXML Label element for displaying the player type in the current game.
     */
    @FXML
    private Label playerGameTypeLabel;
    /**
     * FXML Label element for displaying the current score in the current game.
     */
    @FXML
    private Label playerGameScoreLabel;
    /**
     * FXML Label element for displaying the level in the current game.
     */
    @FXML
    private Label playerGameLevelLabel;
    /**
     * FXML Label element for displaying the number of lines cleared in the current game.
     */
    @FXML
    private Label playerGameLinesClearedLabel;
    /**
     * FXML Label element for displaying the players name on the HighScore Game Over Screen.
     */
    @FXML
    private Label playerHighScoreNameLabel;
    /**
     * FXML Label element for displaying the players type on the HighScore Game Over Screen.
     */
    @FXML
    private Label playerHighScoreTypeLabel;
    /**
     * FXML Label element for displaying the players score on the HighScore Game Over Screen.
     */
    @FXML
    private Label playerHighScoreScoreLabel;
    /**
     * FXML StackPane element that contains the Current Game Grid.
     */
    @FXML
    private StackPane gameGridFrame; // StackPane that contains the Main Game Grid
    /**
     * FXML GridPane element from the Current GameGrid which contains all blocks as Panes.
     */
    @FXML
    private GridPane gameGridPane;
    /**
     * FXML StackPane element that contains the Next Block Tetromino grid.
     */
    @FXML
    private StackPane nextGridFrame;
    /**
     * FXML GridPane element for the Next Block Tetromino grid.
     */
    @FXML
    private GridPane nextGrid;
    /**
     * Property to store the current GameGrid which contains the gameGridPane.
     */
    @FXML
    private GameGrid gameGrid;

    /**
     * The instance of the StageController class used to control view classes.
     */
    private StageController stageController;

    /**
     * The instance of the GameController class used to control the game.
     */
    private GameController gameController;

    /**
     * The instance of the PlayerController class used to coordinate the Player Class elements.
     */
    private PlayerController playerController;

    /**
     * Local Logger to print the Player Number in logs to distinguish errors between players.
     * <p>
     * The Logger {@code logger}, is still used at the class level.
     */
    private Logger playerLogger;


    /**
     * This method is used to inject the StageController into the instance of this class, allowing it to access it to change screens etc.
     * @param stageController This is the main application StageController
     */
    public void injectStageController(StageController stageController) {
        this.stageController = stageController;
        logger.debug("Player StageController Loaded: {}; in: {}", this.stageController, this);
    }

    /**
     * This method is used to inject the GameController into the instance of this class, allowing it to access it to change screens etc.
     * @param gameController This is the main application GameController
     */
    public void injectGameController(GameController gameController) {
        this.gameController = gameController;
        playerLogger.debug("Player GameController Loaded: {}; in: {}", this.gameController, this);
    }

    /**
     * This method is used to inject the PlayerController into the instance of this class, allowing it to access it.
     * @param playerController This PlayerController to inject into this Object
     */
    public void injectPlayerController(PlayerController playerController) {
        this.playerController = playerController;
        playerLogger = LoggerFactory.getLogger("PlayerView: " + playerController.getPlayerNo());
        playerLogger.debug("Player PlayerController Loaded: {}; in: {}", this.playerController, this);
    }

    /**
     * This Method adds the given Tetromino onto the GameGrid at the top line in the center.
     * @param tetromino The Active Tetromino shape to add to the GameGrid
     */
    public void showTetromino(Tetromino tetromino) {
        // Get the shape and position of the current Tetromino
        Pane[][] shape = tetromino.getShape();
        int x = tetromino.getX();
        int y = tetromino.getY();
        logger.debug("Show Tetormino on Grid: {}", (Object) shape);
        // Render the Tetromino on the grid and add reference to the Pane in the Tetromino.shapePanes Arraylist
        for (int row = 0; row < shape.length; row++) {              // loops each row of the tromino shape
            for (int col = 0; col < shape[row].length; col++) {     // loops each column of the tetromino shape
                if (shape[row][col] != null) {                         // Non-zero indicates a block / check if block exists
                    logger.debug("Adding Block to Grid: Row: {}, Col {}", row, col);
                    Pane block = tetromino.getBlock(col, row);
                    logger.debug("Added Block to Grid: Row: {}, Col {}; {}", row, col, block);
                    gameGridPane.add(block, x + col, y + row);
                }
            }
        }
    }

    /**
     * This Method reconfigures the gameGrid.
     * <p>
     * Removes all children from the gameGridFrame before recreating to not leave orphaned Panes
     * Creates a new gameGrid with the given number of rows/cols
     * @param cols The number of columns for the GameGrid
     * @param rows The number of rows for the GameGrid
     */
    public void reconfigureGameGrid(int cols, int rows) {
        logger.debug("Reconfiguring Players GameGrid");
        gameGridFrame.getChildren().clear();
        gameGrid = new GameGrid(cols, rows); // Create new Game Grid as per the field size settings
        gameGridPane = gameGrid.getGrid();
        gameGridFrame.getChildren().add(gameGridPane); // Add new grid to screen inside the gridFrame StackPane
    }

    /**
     * This Method reconfigures the nextGrid.
     * <p>
     * Removes all children from the nextGridFrame before recreating to not leave orphaned Panes
     * Creates a new nextGrid with the same number of rows/cols as the Next Tetromino shape
     * Centers the Next Tetromino in the center of the nextGrid
     * @param tetromino The {@code Tetromino} to add to the Next Block Grid
     */
    public void reconfigureNextGrid(Tetromino tetromino) {
        logger.debug("Reconfiguring Players NextBlock Grid");
        nextGridFrame.getChildren().clear();
        NextBlockGrid newGrid = new NextBlockGrid(tetromino);
        nextGrid = newGrid.getGrid();
        nextGridFrame.getChildren().add(newGrid.getGrid());
    }

    /**
     * This Method returns the (GameGrid) gameGrid.
     * @return The gameGrid with data for all shown panes
     */
    public GameGrid getGameGrid() {
        return gameGrid;
    }

    /**
     * This Method blurs the Game Screen.
     * <p>
     * Used in setScreenVisibility() when displaying other screens.
     */
    private void blurGameScreen() {
        gameScreen.setEffect(new BoxBlur());
    }

    /**
     * This Method unblurs the Game Screen.
     * <p>
     * Used in setScreenVisibility() when hiding other screens.
     */
    private void unblurGameScreen() {
        gameScreen.setEffect(null);
    }

    /**
     * This Method hides or shows the screen of given name.
     * <p>
     * It will also blur the Game screen when displaying another screen, and unblur the Game Screen when hiding another screen.<p>
     * It uses the {@code fx:id} of the screen stackPane to search
     * E.G. pauseScreen, gameoverScreen, newHighscoreScreen
     *
     * @param screen The name of the screen as a String
     * @param mode   True to show the given screen, False to Hide it
     */
    private void setScreenVisibility(String screen, Boolean mode) {
        logger.trace("Set {} visibility to {}", screen, mode);
        if (mode) {
            blurGameScreen();
        } else {
            unblurGameScreen();
        }
        for (Node child : screenGamePlayer.getChildren()) {
            if (child.getId().equals(screen)) {
                child.setVisible(mode);
            }
        }
    }

    /**
     * This Method triggers showing either the Game Over or New High Score Game Over screens.
     * <p>
     * The game check to see if the current game score is higher than any existing High Score.<p>
     * If so, the score will be added and the New High Score Screen will be shown.<br>
     * If not, Game Over Screen will be shown.
     * @param newHighScore {@code true} or {@code false} if a new High Score was reached
     */
    public void gameOver(boolean newHighScore) {
        if (newHighScore) {
            playerLogger.debug("Game Over! New High Score!");
            setScreenVisibility("newHighscoreScreen", true);
        } else {
            playerLogger.debug("Game Over!");
            setScreenVisibility("gameoverScreen", true);
        }
    }

    /**
     * This Method presents the user with a window to confirm they want to quit and return the main menu.
     * <p>
     * This is triggered when the player clicks the Quit Game button.
     * @param actionEvent The actionEvent produced by the FXML Element
     */
    public void quitToMainMenu(ActionEvent actionEvent) {
        logger.trace("Button Clicked: Quit; {}", actionEvent);
        gameController.quitToMainMenu(this);
    }

    /**
     * This Method shows the Quit Confirmation window and returns the players response.
     * <p>
     * This is triggered when the player tries to Quit Game.
     * @return
     *     {@code true} if Player clicked Yes on the Confirmation window
     *     {@code false} if Player clicked No on the Confirmation window
     */
    public boolean confirmQuitGame() {
        Optional<ButtonType> response = stageController.quitConfirmation.showAndWait();
        return response.orElseThrow() == ButtonType.YES;
    }


    /**
     * Sets the initial labels and visibility of the Players Game Screen for a new game.
     */
    public void initGameUI() {
        playerLogger.debug("Players Game UI Initialised");
        setScreenVisibility("pauseScreen", false);
        setScreenVisibility("newHighscoreScreen", false);
        setScreenVisibility("gameoverScreen", false);
        setScreenVisibility("startScreen", true);
        enterNameField.setText(playerController.getPlayerName());
        playerGameScoreLabel.setText(playerController.getScoreString());
        playerGameLinesClearedLabel.setText(playerController.getLinesClearedString());
        playerGameLevelLabel.setText(playerController.getLevelString());
        playerGameTypeLabel.setText(playerController.getPlayerType());
        if ("External".equalsIgnoreCase(playerController.getPlayerType())) {
            playerGameTypeLabel.setTextFill(Paint.valueOf("red"));
        }
        playerHighScoreNameLabel.setText(playerController.getPlayerName());
        playerHighScoreTypeLabel.setText(playerController.getPlayerType());
    }

    /**
     * This Method confirms if the user wants to exit the game.
     *
     * @param actionEvent The actionEvent produced by the FXML Element
     */
    public void exitGame(ActionEvent actionEvent) {
        playerLogger.debug("Exit Game?; {}", actionEvent);
        stageController.exitConfirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                playerLogger.debug("Exit Game: Yes");
                Platform.exit();
            }
        });
    }

    /**
     * This Method hides the Start Screen and triggers the GameController to start timers and to listen for key press events.
     * <p>
     * This is triggered when the player clicks the Start Game button after entering their name.
     *
     * @param actionEvent The actionEvent produced by the FXML Element
     */
    public void startGame(ActionEvent actionEvent) {
        playerLogger.debug("Start Game; {}", actionEvent);
        setScreenVisibility("startScreen", false);

        playerController.setPlayerName(enterNameField.getText());

        if (playerController.getPlayerNo() == 1) {
            playerController.updateMusicStatusLabel();
            playerController.updateSoundStatusLabel();
        }

        playerGameNameLabel.setText(playerController.getPlayerName());
        playerHighScoreNameLabel.setText(playerController.getPlayerName());

        playerController.setGameState(TetrisGameState.GameStatus.READY);

        gameController.startGame();
    }

    /**
     * This Method hides the Game over screens and triggers initialising a new game.
     * <p>
     * This is triggered when the player clicks the Restart Game button after Game Over.
     *
     * @param actionEvent The actionEvent produced by the FXML Element
     */
    public void restartGame(ActionEvent actionEvent) {
        playerLogger.debug("Restart Game button clicked; {}", actionEvent);
        gameController.restartGame();
    }

    /**
     * This Method Shows the Pause Screen and triggers the game timer to pause.
     * <p>
     * This is triggered when the player clicks the Pause button.
     *
     * @param actionEvent The actionEvent produced by the FXML Element
     */
    public void pauseGame(ActionEvent actionEvent) {
        playerLogger.debug("Game Paused; {}", actionEvent);
        gameController.pauseGame();
    }

    /**
     * This Method Shows the Pause Screen and triggers the game timer to pause.
     * <p>
     * This is triggered when the player presses the "P" key while the game is playing.
     */
    public void pauseGame() {
        playerLogger.debug("Game Paused. P Key pressed.");
        setScreenVisibility("pauseScreen", true);
    }

    /**
     * This Method Hides the Pause Screen and triggers the game timer to resume.
     * <p>
     * This is triggered when the player clicks the Resume Game button.
     *
     * @param actionEvent The actionEvent produced by the FXML Element
     */
    public void resumeGame(ActionEvent actionEvent) {
        playerLogger.debug("Resume Game; {}", actionEvent);
        gameController.resumeGame();
    }

    /**
     * This Method Hides the Pause Screen and triggers the game timer to resume.
     * <p>
     * This is triggered when the player presses the "P" key while the game is paused.
     */
    public void resumeGame() {
        playerLogger.debug("Resume Game. P Key pressed.");
        setScreenVisibility("pauseScreen", false);
    }

    /**
     * This Method pauses the game and show the Quit Confirmation window.
     * <p>
     * This is triggered when the player clicks the Quit Game button while the game is playing. If the player chooses
     * no, the game resumes.
     *
     * @param actionEvent The actionEvent produced by the FXML Element
     */
    public void quitButtonPressed(ActionEvent actionEvent) {
        pauseGame(actionEvent);
        if (!gameController.quitToMainMenu(this)) {
            resumeGame(actionEvent);
        }
    }

    public Button getPlayerStartButton() {
        return playerStartButton;
    }

    public void setPlayerStartButton(Button playerStartButton) {
        this.playerStartButton = playerStartButton;
    }

    public Label getPlayerGameNameLabel() {
        return playerGameNameLabel;
    }

    public void setPlayerGameNameLabel(String label) {
        this.playerGameNameLabel.setText(label);
    }

    public Label getPlayerGameTypeLabel() {
        return playerGameTypeLabel;
    }

    public void setPlayerGameTypeLabel(String label) {
        this.playerGameTypeLabel.setText(label);
    }

    public void setPlayerGameTypeLabelColour(String colour) {
        this.playerGameTypeLabel.setTextFill(Paint.valueOf(colour));
    }

    public Label getPlayerGameScoreLabel() {
        return playerGameScoreLabel;
    }

    public void setPlayerGameScoreLabel(String label) {
        this.playerGameScoreLabel.setText(label);
    }

    public Label getPlayerGameLevelLabel() {
        return playerGameLevelLabel;
    }

    public void setPlayerGameLevelLabel(String label) {
        this.playerGameLevelLabel.setText(label);
    }

    public Label getPlayerGameLinesClearedLabel() {
        return playerGameLinesClearedLabel;
    }

    public void setPlayerGameLinesClearedLabel(String label) {
        this.playerGameLinesClearedLabel.setText(label);
    }

    public Label getPlayerHighScoreNameLabel() {
        return playerHighScoreNameLabel;
    }

    public void setPlayerHighScoreNameLabel(String label) {
        this.playerHighScoreNameLabel.setText(label);
    }

    public Label getPlayerHighScoreTypeLabel() {
        return playerHighScoreTypeLabel;
    }

    public void setPlayerHighScoreTypeLabel(String label) {
        this.playerHighScoreTypeLabel.setText(label);
    }

    public Label getPlayerHighScoreScoreLabel() {
        return playerHighScoreScoreLabel;
    }

    public void setPlayerHighScoreScoreLabel(String label) {
        this.playerHighScoreScoreLabel.setText(label);
    }

    public void setMusicStatusLabel() {
        boolean isOn = SettingsModel.getInstance().getMusicEnabled();
        logger.info("Setting Music Label: {}", isOn);
        if (isOn) {
            this.musicStatusLabel.setText("On");
            this.musicStatusLabel.setTextFill(Paint.valueOf("green"));
        } else {
            this.musicStatusLabel.setText("Off");
            this.musicStatusLabel.setTextFill(Paint.valueOf("red"));
        }
    }

    public void setSoundStatusLabel() {
        boolean isOn = SettingsModel.getInstance().getSoundFXEnabled();
        logger.info("Setting Sound Label: {}", isOn);
        if (isOn) {
            this.soundStatusLabel.setText("On");
            this.soundStatusLabel.setTextFill(Paint.valueOf("green"));
        } else {
            this.soundStatusLabel.setText("Off");
            this.soundStatusLabel.setTextFill(Paint.valueOf("red"));
        }
    }
}

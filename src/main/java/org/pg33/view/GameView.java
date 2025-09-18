package org.pg33.view;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.BoxBlur;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import org.pg33.controller.GameController;
import org.pg33.controller.StageController;
import org.pg33.model.SettingsModel;
import org.pg33.model.grid.GameGrid;
import org.pg33.model.grid.NextBlockGrid;
import org.pg33.model.tetromino.Tetromino;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * Class to control the layout/view of the Game Screen
 */
public class GameView {
    /**
     * The Logger for this class.
     * <br><br>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<br><br>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<br><br>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(GameView.class);


    @FXML
    private StackPane p1gameDetailsPane;
    @FXML
    private StackPane p2gameDetailsPane;

    @FXML
    private StackPane screenGame;
    @FXML
    private HBox gameScreen;

    /**
     * FXML TextField element for the player to enter their name.
     */
    @FXML
    private TextField enterNameField;
    @FXML
    private StackPane gameDetailsPane;


    @FXML
    private Label currentPlayerNameLabel;
    @FXML
    private Label currentPlayerTypeLabel;
    /**
     * FXML Label element for displaying the current game score for the active game.
     */
    @FXML
    private Label currentScoreLabel;
    /**
     * FXML Label element for displaying the current game level.
     */
    @FXML
    private Label currentLevelLabel;
    /**
     * FXML Label element for displaying the number of lines cleared in the current game.
     */
    @FXML
    private Label linesClearedLabel;
    /**
     * FXML Label element for displaying the players score.
     */
    @FXML
    private Label playerScoreLabel;
    /**
     * FXML Label element for displaying the players name.
     */
    @FXML
    private Label playerNameLabel;
    @FXML
    private Label playerNameLabel1;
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
     * This method is used to inject the StageController into the instance of this class, allowing it to access it to change screens etc.
     * <br>
     *
     * @param stageController This is the main application StageController
     */
    public void injectStageController(StageController stageController) {
        this.stageController = stageController;
        logger.debug("Stage Controller Loaded: {}", this.stageController);
    }

    /**
     * This method is used to inject the StageController into the instance of this class, allowing it to access it to change screens etc.
     * <br>
     *
     * @param gameController This is the main application StageController
     */
    public void injectGameController(GameController gameController) {
        this.gameController = gameController;
        logger.debug("Game Controller Loaded: {}", this.gameController);
    }

//    /**
//     * This method is return this PlayerView for other classes to utilise.
//     *
//     * @return This PlayerView
//     */
//    public GameView getGameView() {
//        return this;
//    }
//
//    /**
//     * This Method adds the given Tetromino onto the GameGrid at the top line in the center.
//     * <br><br>
//     *
//     * @param tetromino The Active Tetromino shape to add to the GameGrid
//     */
//    public void showTetromino(Tetromino tetromino) {
//        // Get the shape and position of the current Tetromino
//        int[][] shape = tetromino.getShape();
//        int x = tetromino.getX();
//        int y = tetromino.getY();
//
//        // Render the Tetromino on the grid and add reference to the Pane in the Tetromino.shapePanes Arraylist
//        for (int row = 0; row < shape.length; row++) {              // loops each row of the tromino shape
//            for (int col = 0; col < shape[row].length; col++) {     // loops each column of the tetromino shape
//                if (shape[row][col] != 0) {                         // Non-zero indicates a block / check if block exists
//                    Pane block = tetromino.getBlock();
//                    gameGridPane.add(block, x + col, y + row);
//                    tetromino.addShapePane(block);
//                }
//            }
//        }
////        stageController.layout();
//        logger.debug("test");
//    }
//
//    /**
//     * This Method reconfigures the gameGrid.
//     * <br><br>
//     * Removes all children from the gameGridFrame before recreating to not leave orphaned Panes
//     * Creates a new gameGrid with the given number of rows/cols
//     */
//    public void reconfigureGameGrid(int cols, int rows, Tetromino tetromino) {
//        gameGridFrame.getChildren().clear();
//        gameGrid = new GameGrid(cols, rows); // Create new Game Grid as per the field size settings
//        gameGridPane = gameGrid.getGrid();
//        gameGridFrame.getChildren().add(gameGridPane); // Add new grid to screen inside the gridFrame StackPane
//        showTetromino(tetromino);
//
////        stageController.layout();
//    }

//    /**
//     * This Method reconfigures the gameGrid.
//     * <br><br>
//     * Removes all children from the gameGridFrame before recreating to not leave orphaned Panes
//     * Creates a new gameGrid with the given number of rows/cols
//     */
//    public void reconfigureGameGrid(int cols, int rows) {
//        gameGridFrame.getChildren().clear();
//        gameGrid = new GameGrid(cols, rows); // Create new Game Grid as per the field size settings
//        gameGridPane = gameGrid.getGrid();
//        gameGridFrame.getChildren().add(gameGridPane); // Add new grid to screen inside the gridFrame StackPane
//    }
//
//    /**
//     * This Method reconfigures the nextGrid.
//     * <br><br>
//     * Removes all children from the nextGridFrame before recreating to not leave orphaned Panes
//     * Creates a new nextGrid with the same number of rows/cols as the Next Tetromino shape
//     * Centers the Next Tetromino in the center of the nextGrid
//     */
//    public void reconfigureNextGrid(Tetromino tetromino) {
//        nextGridFrame.getChildren().clear();
//        NextBlockGrid newGrid = new NextBlockGrid(tetromino);
//        nextGrid = newGrid.getGrid();
//        nextGridFrame.getChildren().add(newGrid.getGrid());
////        stageController.layout();
////        gameGrid.getGrid().layout();
//    }

//    /**
//     * This Method returns the (GameGrid) gameGrid.
//     *
//     * @return The gameGrid with data for all shown panes
//     */
//    public GameGrid getGameGrid() {
//        return gameGrid;
//    }
//
//    /**
//     * This Method makes sure the gameGrid has focus after events to make sure keypresses are captured.
//     */
//    public void getFocusGameGrid() {
//        gameGridPane.requestFocus();
//    }
//
//    /**
//     * This Method blurs the Game Screen.
//     * <br><br>
//     * Used in setScreenVisibility() when displaying other screens.
//     */
//    private void blurGameScreen() {
//        stageController.getScene().lookup("#gameScreen").setEffect(new BoxBlur());
//    }

//    /**
//     * This Method unblurs the Game Screen.
//     * <br><br>
//     * Used in setScreenVisibility() when hiding other screens.
//     */
//    private void unblurGameScreen() {
////        logger.debug("Unblur Game Screen.");
//        stageController.getScene().lookup("#gameScreen").setEffect(null);
//    }

//    /**
//     * This Method hides or shows the screen of given name.
//     * <br><br>
//     * It will also blur the Game screen when displaying another screen, and unblur the Game Screen when hiding another screen.<br>
//     * It uses the {@code fx:id} of the screen stackPane to search
//     * E.G. pauseScreen, gameoverScreen, newHighscoreScreen
//     *
//     * @param screen The name of the screen as a String
//     * @param mode   True to show the given screen, False to Hide it
//     */
//    private void setScreenVisibility(String screen, Boolean mode) {
////        logger.debug("{} visibility: {}", screen, mode);
//        if (mode) {
//            blurGameScreen();
//        } else {
//            unblurGameScreen();
//        }
//        stageController.lookupScreen(screen).setVisible(mode);
////        logger.debug("{} visibility: {}", screen, mode);
//    }

//    /**
//     * This Method triggers showing either the Game Over or New High Score Game Over screens.
//     * <br><br>
//     * The game check to see if the current game score is higher than any existing High Score.<br>
//     * If so, the score will be added and the New High Score Screen will be shown.<br>
//     * If not, Game Over Screen will be shown.
//     */
//    public void gameOver(boolean newHighScore) {
//        if (newHighScore) {
//            logger.debug("Game Over! New High Score!");
//            setScreenVisibility("newHighscoreScreen", true);
//        } else {
//            logger.debug("Game Over!");
//            setScreenVisibility("gameoverScreen", true);
//        }
//    }

//    /**
//     * This Method presents the user with a window to confirm they want to quit and return the main menu.
//     * <br><br>
//     * This is triggered when the player clicks the Quit Game button.
//     *
//     * @param actionEvent The actionEvent produced by the FXML Element
//     */
//    public void quitToMainMenu(ActionEvent actionEvent) {
//        if (confirmQuitGame()) {
//            gameController.quitToMainMenu();
//        }
//    }

//    /**
//     * This Method shows the Quit Confirmation window and returns the players response.
//     * <br><br>
//     * This is triggered when the player tries to Quit Game.
//     */
//    private boolean confirmQuitGame() {
//        Optional<ButtonType> response = stageController.quitConfirmation.showAndWait();
//        return response.orElseThrow() == ButtonType.YES;
//    }


    /**
     * This Method setups up the initial setup of the Game Screen for a new game.
     */
    public void initGame() {
        gameController = stageController.gameController.getGameController();

//        setScreenVisibility("pauseScreen", false);
//        setScreenVisibility("newHighscoreScreen", false);
//        setScreenVisibility("gameoverScreen", false);
//        setScreenVisibility("startScreen", true);
//        enterNameField.setText(null);
//        playerScoreLabel.setText(String.valueOf(0));
//        linesClearedLabel.setText(String.valueOf(player.getLinesCleared()));
//        currentLevelLabel.setText(String.valueOf(SettingsModel.getInstance().getLevel()));
        // Listener to adjust height from width changes
//        gameDetailsPane.widthProperty().addListener((observable, oldWidth, newWidth) -> {
//            double newHeight = newWidth.doubleValue() / 3;
//            gameDetailsPane.setPrefHeight(newHeight);
//        });
//        // Listener to adjust width from height changes
//        gameDetailsPane.heightProperty().addListener((observable, oldHeight, newHeight) -> {
//            double newWidth = newHeight.doubleValue() * 3;
//            gameDetailsPane.setPrefWidth(newWidth);
//        });
//        gameGridFrame.layout();
//        stageController.layout();
//        stageController.getScene();
//        double minHeight = gameDetailsPane.getMinHeight();
//        double minWidth = gameDetailsPane.getMinWidth();

//        Region gameScreenParent = stageController.getRoot();
//        gameScreenParent.layout();
//        gameScreenParent.computeAreaInScreen();
//        logger.debug("Game Screen Area: {}", gameScreenParent.computeAreaInScreen());
//        gameDetailsParent.layout();
//        gameDetailsPane
//        gameDetailsPane.prefHeightProperty().bind((gameDetailsPane.widthProperty().getValue());
//        gameDetailsPane.maxHeightProperty().bind(gameDetailsPane.widthProperty());



//        Pane pane = new Pane();

//        pane.prefWidthProperty().bind(pane.heightProperty());
//        pane.getChildren().add(image);
//        image.fitHeightProperty().bind(pane.heightProperty());
//        image.fitWidthProperty().bind(pane.widthProperty());

        // Maintain aspect Ratio
        // Listener to adjust height from width changes
//        primaryStage.widthProperty().addListener((observable, oldWidth, newWidth) -> {
//            double newHeight = newWidth.doubleValue() / ASPECT_RATIO;
//            primaryStage.setHeight(newHeight);
//        });
        // Listener to adjust width from height changes
//        primaryStage.heightProperty().addListener((observable, oldHeight, newHeight) -> {
//            double newWidth = newHeight.doubleValue() * ASPECT_RATIO;
//            primaryStage.setWidth(newWidth);
//        });
    }

//    private void setGameScreenSize(DoubleProperty width, DoubleProperty height) {
//        double aspectRatio = width.doubleValue() / height.doubleValue();
//        // Maintain aspect Ratio
//        // Listener to adjust height from width changes
//        screenGame.widthProperty().addListener((observable, oldWidth, newWidth) -> {
//            double newHeight = newWidth.doubleValue() / aspectRatio;
//            gameScreen.setHeight(newHeight);
//        });
//        // Listener to adjust width from height changes
//        stackPane.heightProperty().addListener((observable, oldHeight, newHeight) -> {
//            double newWidth = newHeight.doubleValue() * aspectRatio;
//            stackPane.setWidth(newWidth);
//        });
//        stackPane.minHeightProperty().bind(height);
//        stackPane.minWidthProperty().bind(width);
//    }

//    /**
//     * This Method confirms if the user wants to exit the game.
//     *
//     * @param actionEvent The actionEvent produced by the FXML Element
//     */
//    public void exitGame(ActionEvent actionEvent) {
//        logger.debug("Exit Game?");
//        stageController.exitConfirmation.showAndWait().ifPresent(response -> {
//            if (response == ButtonType.YES) {
//                logger.debug("Exit Game: Yes");
//                Platform.exit();
//            }
//        });
//    }


//    /**
//     * This Method hides the Start Screen and triggers the GameController to start timers and to listen for key press events.
//     * <br><br>
//     * This is triggered when the player clicks the Start Game button after entering their name.
//     *
//     * @param actionEvent The actionEvent produced by the FXML Element
//     */
//    public void startGame(ActionEvent actionEvent) {
//        setScreenVisibility("startScreen", false);
//        playerNameLabel.setText(enterNameField.getText());
//        gameController.startGame();
//    }

//    /**
//     * This Method hides the Game over screens and triggers initialising a new game.
//     * <br><br>
//     * This is triggered when the player clicks the Restart Game button after Game Over.
//     *
//     * @param actionEvent The actionEvent produced by the FXML Element
//     */
//    public void restartGame(ActionEvent actionEvent) {
//        logger.debug("Restart Game.");
//        setScreenVisibility("newHighscoreScreen", false);
//        setScreenVisibility("gameoverScreen", false);
//        setScreenVisibility("startScreen", true);
//        gameController.restartGame();
//    }

//    /**
//     * This Method Shows the Pause Screen and triggers the game timer to pause.
//     * <br><br>
//     * This is triggered when the player clicks the Pause button.
//     *
//     * @param actionEvent The actionEvent produced by the FXML Element
//     */
//    public void pauseGame(ActionEvent actionEvent) {
//        logger.debug("Game Paused.");
//        setScreenVisibility("pauseScreen", true);
//        gameController.pauseGame();
//    }
//
//    /**
//     * This Method Shows the Pause Screen and triggers the game timer to pause.
//     * <br><br>
//     * This is triggered when the player presses the "P" key while the game is playing.
//     */
//    public void pauseGame() {
//        logger.debug("Game Paused. P Key pressed.");
//        setScreenVisibility("pauseScreen", true);
//    }
//
//    /**
//     * This Method Hides the Pause Screen and triggers the game timer to resume.
//     * <br><br>
//     * This is triggered when the player clicks the Resume Game button.
//     *
//     * @param actionEvent The actionEvent produced by the FXML Element
//     */
//    public void resumeGame(ActionEvent actionEvent) {
//        logger.debug("Resume Game.");
//        setScreenVisibility("pauseScreen", false);
//        gameController.resumeGame();
//    }
//
//    /**
//     * This Method Hides the Pause Screen and triggers the game timer to resume.
//     * <br><br>
//     * This is triggered when the player presses the "P" key while the game is paused.
//     */
//    public void resumeGame() {
//        logger.debug("Resume Game. P Key pressed.");
//        setScreenVisibility("pauseScreen", false);
//    }

//    /**
//     * This Method pauses the game and show the Quit Confirmation window.
//     * <br><br>
//     * This is triggered when the player clicks the Quit Game button while the game is playing. If the player chooses
//     * no, the game resumes.
//     *
//     * @param actionEvent The actionEvent produced by the FXML Element
//     */
//    public void quitButtonPressed(ActionEvent actionEvent) {
//        pauseGame(actionEvent);
//        if (confirmQuitGame()) {
//            gameController.quitToMainMenu();
//        } else {
//            resumeGame(actionEvent);
//        }
//    }

//
//    public String getCurrentScoreLabel() {
//        return currentScoreLabel.getText();
//    }
//
//    public void setCurrentScoreLabel(String label) {
//        this.currentScoreLabel.setText(label);
//    }
//
//    public String getCurrentLevelLabel() {
//        return currentLevelLabel.getText();
//    }
//
//    public void setCurrentLevelLabel(String label) {
//        this.currentLevelLabel.setText(label);
//    }
//
//    public String getLinesClearedLabel() {
//        return linesClearedLabel.getText();
//    }
//
//    public void setLinesClearedLabel(String label) {
//        this.linesClearedLabel.setText(label);
//    }
//
//    public String getPlayerScoreLabel() {
//        return playerScoreLabel.getText();
//    }
//
//    public void setPlayerScoreLabel(String label) {
//        this.playerScoreLabel.setText(label);
//    }
//
//    public String getPlayerNameLabel() {
//        return playerNameLabel.getText();
//    }
//
//    public void setPlayerNameLabel(String label) {
//        this.playerNameLabel.setText(label);
//    }
//
//
//    public Label getCurrentPlayerNameLabel() {
//        return currentPlayerNameLabel;
//    }
//
//    public void setCurrentPlayerNameLabel(Label currentPlayerNameLabel) {
//        this.currentPlayerNameLabel = currentPlayerNameLabel;
//    }
//
//    public Label getCurrentPlayerTypeLabel() {
//        return currentPlayerTypeLabel;
//    }
//
//    public void setCurrentPlayerTypeLabel(Label currentPlayerTypeLabel) {
//        this.currentPlayerTypeLabel = currentPlayerTypeLabel;
//    }

}

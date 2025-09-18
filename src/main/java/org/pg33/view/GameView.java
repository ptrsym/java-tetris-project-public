package org.pg33.view;

import org.pg33.controller.GameController;
import org.pg33.controller.StageController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
//TODO: GameView can possibly be removed as it seems to not do anything anymore.
/**
 * Class to control the layout/view of the Game Screen
 */
public class GameView {
    /**
     * The Logger for this class.
     * <p>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<p>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<p>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(GameView.class);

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
     * @param stageController This is the main application StageController
     */
    public void injectStageController(StageController stageController) {
        this.stageController = stageController;
        logger.debug("Stage Controller Loaded: {}", this.stageController);
    }

    /**
     * This method is used to inject the StageController into the instance of this class, allowing it to access it to change screens etc.
     * @param gameController This is the main application StageController
     */
    public void injectGameController(GameController gameController) {
        this.gameController = gameController;
        logger.debug("Game Controller Loaded: {}", this.gameController);
    }

    /**
     * This Method setups up the initial setup of the Game Screen for a new game.
     */
    public void initGame() {
        gameController = stageController.gameController.getGameController();
    }
}

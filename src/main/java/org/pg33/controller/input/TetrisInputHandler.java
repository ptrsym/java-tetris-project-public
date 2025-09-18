package org.pg33.controller.input;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.pg33.controller.GameController;
import org.pg33.model.SettingsModel;
import org.pg33.model.game.TetrisGameState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Controller responsible for handling keyboard input and translating it into game actions.
 * Processes movement commands, rotation, pause/resume, and drop actions.
 */
public class TetrisInputHandler {
    private static final Logger logger = LoggerFactory.getLogger(TetrisInputHandler.class);

    /**
     * Interface for handling input commands
     */
    public interface InputCommandHandler {
        void moveLeft(KeyCode keyCode);
        void moveRight(KeyCode keyCode);
        void moveDown(KeyCode keyCode);
        void rotate(KeyCode keyCode);
        void drop(KeyCode keyCode);
        void togglePause();
        void toggleMusic();
        void toggleSoundFX();
    }
    
    private InputCommandHandler commandHandler;
    
    public TetrisInputHandler(InputCommandHandler commandHandler) {
        this.commandHandler = commandHandler;
    }
    
    /**
     * Process a key press event and execute the appropriate command
     */
    public void handleKeyPress(KeyEvent event) {
        if (commandHandler == null) {
            logger.error("No command handler set for input processing");
            return;
        }
        
        KeyCode keyCode = event.getCode();
        logger.trace("Processing key press: {}", keyCode);
        
        switch (keyCode) {
            case LEFT, COMMA -> {
                logger.trace("Left key pressed - moving piece left");
                commandHandler.moveLeft(keyCode);
            }
            case RIGHT, PERIOD -> {
                logger.trace("Right key pressed - moving piece right");
                commandHandler.moveRight(keyCode);
            }
            case DOWN, SPACE -> {
                logger.trace("Down key pressed - moving piece down");
                commandHandler.moveDown(keyCode);
            }
            case UP, L -> {
                logger.trace("Up key pressed - rotating piece");
                commandHandler.rotate(keyCode);
            }
            case CONTROL, SHIFT -> {
                logger.trace("Space key pressed - dropping piece");
                commandHandler.drop(keyCode);
            }
            case P -> {
                logger.trace("P key pressed - toggling pause");
                commandHandler.togglePause();
            }
            case S -> {
                logger.trace("S key pressed - toggling Sound Effects");

            }
            case M -> {
                logger.trace("M key pressed - toggling Music");
            }
            case M -> {
                logger.debug("Music key pressed - toggling music");
                commandHandler.toggleMusic();
            }
            case S -> {
                logger.debug("Sound key pressed - toggling soundfx");
                commandHandler.toggleSoundFX();
            }
            default -> {
                logger.trace("Unhandled key press: {}", keyCode);
            }
        }
    }
    
    /**
     * Set the command handler for input processing
     */
    public void setCommandHandler(InputCommandHandler commandHandler) {
        this.commandHandler = commandHandler;
    }
    
    /**
     * Get the current command handler
     */
    public InputCommandHandler getCommandHandler() {
        return commandHandler;
    }
    
    /**
     * Check if a specific key code represents a movement command
     */
    public static boolean isMovementKey(KeyCode keyCode) {
        return keyCode == KeyCode.LEFT ||
               keyCode == KeyCode.RIGHT ||
               keyCode == KeyCode.DOWN ||
               keyCode == KeyCode.UP ||
               keyCode == KeyCode.COMMA ||
               keyCode == KeyCode.PERIOD ||
               keyCode == KeyCode.SPACE ||
               keyCode == KeyCode.L;
    }
    
    /**
     * Check if a specific key code represents a game control command
     */
    public static boolean isGameControlKey(KeyCode keyCode) {
        return keyCode == KeyCode.P || keyCode == KeyCode.S || keyCode == KeyCode.M || keyCode == KeyCode.CONTROL || keyCode == KeyCode.SHIFT;
    }
    
    /**
     * Check if a key code is handled by this input handler
     */
    public static boolean isHandledKey(KeyCode keyCode) {
        return isMovementKey(keyCode) || isGameControlKey(keyCode);
    }
}
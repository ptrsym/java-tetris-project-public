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
        void moveLeft();
        void moveRight();
        void moveDown();
        void rotate();
        void drop();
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
            logger.warn("No command handler set for input processing");
            return;
        }
        
        KeyCode keyCode = event.getCode();
        logger.debug("Processing key press: {}", keyCode);
        
        switch (keyCode) {
            case LEFT -> {
                logger.debug("Left key pressed - moving piece left");
                commandHandler.moveLeft();
            }
            case RIGHT -> {
                logger.debug("Right key pressed - moving piece right");
                commandHandler.moveRight();
            }
            case DOWN -> {
                logger.debug("Down key pressed - moving piece down");
                commandHandler.moveDown();
            }
            case UP -> {
                logger.debug("Up key pressed - rotating piece");
                commandHandler.rotate();
            }
            case P -> {
                logger.debug("P key pressed - toggling pause");
                commandHandler.togglePause();
            }
            case SPACE -> {
                logger.debug("Space key pressed - dropping piece");
                commandHandler.drop();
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
                logger.debug("Unhandled key press: {}", keyCode);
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
               keyCode == KeyCode.UP;
    }
    
    /**
     * Check if a specific key code represents a game control command
     */
    public static boolean isGameControlKey(KeyCode keyCode) {
        return keyCode == KeyCode.P || keyCode == KeyCode.SPACE;
    }
    
    /**
     * Check if a key code is handled by this input handler
     */
    public static boolean isHandledKey(KeyCode keyCode) {
        return isMovementKey(keyCode) || isGameControlKey(keyCode);
    }
}
package org.pg33.ai;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.util.Duration;
import org.pg33.controller.GameController;
import org.pg33.controller.ui.PlayerController;
import org.pg33.model.game.TetrisGameState;
import org.pg33.model.grid.GameGrid;
import org.pg33.model.tetromino.Tetromino;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Coordinates AI control for one or more players.
 * Creates a dedicated controller per player so simultaneous AI matches do not interfere.
 */
public class AIManager {
    private static final Logger logger = LoggerFactory.getLogger(AIManager.class);
    private static final int STEP_DELAY_MS = 70;

    private final GameController gameController;
    private final Map<Integer, PlayerAI> playersByNumber = new HashMap<>();
    private final Map<PlayerController, PlayerAI> playersByController = new HashMap<>();

    public AIManager(GameController controller) {
        this.gameController = controller;
    }

    /**
     * Registers or updates an AI controller for a specific player.
     * If the player already has an AI, it updates the controller and enabled state.
     * @param controller The player controller to associate with AI
     * @param playerNumber The player number (1 or 2)
     * @param enabled Whether AI should be enabled for this player
     */
    public void registerPlayer(PlayerController controller, int playerNumber, boolean enabled) {
        if (controller == null) {
            logger.warn("Attempted to register null player controller for AI (player {}).", playerNumber);
            return;
        }

        PlayerAI playerAI = playersByNumber.get(playerNumber);
        if (playerAI == null) {
            playerAI = new PlayerAI(playerNumber, controller, enabled);
            playersByNumber.put(playerNumber, playerAI);
        } else {
            playersByController.remove(playerAI.getController());
            playerAI.updateController(controller);
            playerAI.setEnabled(enabled);
            playerAI.cancelActiveTimeline();
        }

        playersByController.put(controller, playerAI);
        logger.debug("Registered AI handler for player {} (enabled={}).", playerNumber, enabled);

        if (enabled) {
            playerAI.queueMoveIfReady();
        }
    }

    /**
     * Notifies all registered AIs that the game has started.
     * This triggers immediate AI move evaluation for enabled players.
     */
    public void onGameStarted() {
        playersByNumber.values().forEach(PlayerAI::queueMoveIfReady);
    }

    /**
     * Notifies the AI for a specific player that a new piece has been spawned.
     * The AI will evaluate and queue moves if enabled and game is active.
     * @param controller The player controller that received the new piece
     */
    public void onNewPiece(PlayerController controller) {
        PlayerAI playerAI = playersByController.get(controller);
        if (playerAI != null) {
            playerAI.queueMoveIfReady();
        }
    }

    /**
     * Cancels any ongoing AI move executions for all players.
     * Used when the game is paused or stopped.
     */
    public void cancelOngoing() {
        playersByNumber.values().forEach(PlayerAI::cancelActiveTimeline);
    }

    /**
     * Shuts down all AI instances and clears all registrations.
     * Should be called when the game is closing.
     */
    public void shutdown() {
        playersByNumber.values().forEach(PlayerAI::shutdown);
        playersByNumber.clear();
        playersByController.clear();
    }

    /**
     * Enables or disables AI for a specific player.
     * @param playerNumber The player number (1 or 2)
     * @param enabled Whether to enable or disable AI
     */
    public void setEnabled(int playerNumber, boolean enabled) {
        PlayerAI playerAI = playersByNumber.get(playerNumber);
        if (playerAI == null) {
            logger.warn("Attempted to {} AI for unknown player {}.", enabled ? "enable" : "disable", playerNumber);
            return;
        }

        playerAI.setEnabled(enabled);
        if (enabled) {
            playerAI.queueMoveIfReady();
        }
        logger.info("AI for player {} {}", playerNumber, enabled ? "enabled" : "disabled");
    }

    /**
     * Checks if AI is enabled for a specific player.
     * @param playerNumber The player number (1 or 2)
     * @return true if AI is enabled for the player, false otherwise
     */
    public boolean isEnabled(int playerNumber) {
        PlayerAI playerAI = playersByNumber.get(playerNumber);
        return playerAI != null && playerAI.isEnabled();
    }

    /**
     * Converts a piece type string to an integer representation for AI processing.
     * @param type The piece type string (e.g., "O", "T", "S", etc.)
     * @return Integer representation (0=O, 1=T, 2=S, 3=Z, 4=I, 5=J, 6=L)
     */
    private static int convertPieceType(String type) {
        return switch (type.toUpperCase()) {
            case "O" -> 0;
            case "T" -> 1;
            case "S" -> 2;
            case "Z" -> 3;
            case "I" -> 4;
            case "J" -> 5;
            case "L" -> 6;
            default -> 0;
        };
    }

    /**
     * Inner class representing AI control for a single player.
     * Manages move evaluation, execution timing, and game state monitoring.
     */
    private final class PlayerAI {
        private final int playerNumber;
        private final TetrisAI ai;
        private PlayerController controller;
        private Timeline activeTimeline;
        private boolean enabled;

        /**
         * Creates a new AI instance for a player.
         * @param playerNumber The player number this AI controls
         * @param controller The player controller to manipulate
         * @param enabled Whether AI should be initially enabled
         */
        private PlayerAI(int playerNumber, PlayerController controller, boolean enabled) {
            this.playerNumber = playerNumber;
            this.controller = controller;
            this.enabled = enabled;
            this.ai = new TetrisAI();
        }

        private PlayerController getController() {
            return controller;
        }

        private void updateController(PlayerController controller) {
            this.controller = controller;
        }

        private void setEnabled(boolean enabled) {
            if (!enabled) {
                cancelActiveTimeline();
            }
            this.enabled = enabled;
        }

        private boolean isEnabled() {
            return enabled;
        }

        /**
         * Evaluates the current game state and queues AI moves if conditions are met.
         * Checks if AI is enabled, game is not paused, and a piece is active.
         */
        private void queueMoveIfReady() {
            if (!enabled || controller == null) {
                return;
            }
            if (gameController.isPaused()) {
                logger.trace("Skipping AI move for player {} - game paused.", playerNumber);
                return;
            }
            if (controller.getGameStatus() != TetrisGameState.GameStatus.PLAYING) {
                return;
            }

            Tetromino active = controller.getActiveTetromino();
            if (active == null) {
                return;
            }

            GameGrid gameGrid = controller.getGameGrid();
            if (gameGrid == null) {
                logger.trace("Player {} game grid not ready for AI evaluation.", playerNumber);
                return;
            }

            int[][] board = BoardStateExtractor.extract(gameGrid, active);
            String pieceName = active.getShapeName();
            if (pieceName == null || pieceName.isEmpty()) {
                return;
            }
            String type = pieceName.contains("-") ? pieceName.substring(0, pieceName.indexOf('-')) : pieceName;
            type = type.substring(0, 1);

            AIMove move = ai.getBestMove(board, convertPieceType(type));
            if (move == null || move.targetX() < 0) {
                return;
            }

            int startingX = active.getX();
            int horizontalStepsCap = Math.abs(startingX - move.targetX()) + 10;
            logger.debug("Player {} AI move: targetX={} rotations={} action={}", playerNumber, move.targetX(), move.rotations(), move.action());

            Platform.runLater(() -> executeMove(move, horizontalStepsCap));
        }

        /**
         * Executes a sequence of moves (rotations, horizontal movement, drop) using a Timeline.
         * @param move The AI move containing target position and rotations
         * @param maxHorizontalSteps Maximum steps to attempt horizontal movement
         */
        private void executeMove(AIMove move, int maxHorizontalSteps) {
            if (!enabled || controller == null) {
                return;
            }
            if (gameController.isPaused()) {
                logger.trace("AI skipping move execution for player {} - game paused.", playerNumber);
                return;
            }

            Tetromino active = controller.getActiveTetromino();
            if (active == null) {
                return;
            }

            cancelActiveTimeline();

            final int targetX = move.targetX();
            final int rotations = move.rotations();

            activeTimeline = new Timeline();
            int frameIndex = 0;

            for (int i = 0; i < rotations; i++) {
                int scheduledFrame = frameIndex++;
                activeTimeline.getKeyFrames().add(new KeyFrame(Duration.millis((long) scheduledFrame * STEP_DELAY_MS), event -> {
                    if (!gameController.isPaused() && enabled) {
                        controller.rotate();
                    }
                }));
            }

            for (int i = 0; i < maxHorizontalSteps; i++) {
                int scheduledFrame = frameIndex++;
                activeTimeline.getKeyFrames().add(new KeyFrame(Duration.millis((long) scheduledFrame * STEP_DELAY_MS), event -> {
                    if (gameController.isPaused() || !enabled) {
                        return;
                    }
                    Tetromino current = controller.getActiveTetromino();
                    if (current == null) {
                        cancelActiveTimeline();
                        return;
                    }
                    if (current.getX() > targetX) {
                        controller.moveLeft();
                    } else if (current.getX() < targetX) {
                        controller.moveRight();
                    }
                }));
            }

            int finalFrame = frameIndex;
            activeTimeline.getKeyFrames().add(new KeyFrame(Duration.millis((long) finalFrame * STEP_DELAY_MS + STEP_DELAY_MS), event -> {
                if (!gameController.isPaused() && enabled) {
                    controller.drop();
                }
            }));
            activeTimeline.setOnFinished(event -> activeTimeline = null);
            activeTimeline.play();
        }

        /**
         * Cancels any currently active move execution timeline.
         */
        private void cancelActiveTimeline() {
            if (activeTimeline != null) {
                activeTimeline.stop();
                activeTimeline = null;
            }
        }

        /**
         * Shuts down this AI instance, cancelling any active timelines.
         */
        private void shutdown() {
            cancelActiveTimeline();
        }
    }
}

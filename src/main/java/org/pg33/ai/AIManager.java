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

    public void onGameStarted() {
        playersByNumber.values().forEach(PlayerAI::queueMoveIfReady);
    }

    public void onNewPiece(PlayerController controller) {
        PlayerAI playerAI = playersByController.get(controller);
        if (playerAI != null) {
            playerAI.queueMoveIfReady();
        }
    }

    public void cancelOngoing() {
        playersByNumber.values().forEach(PlayerAI::cancelActiveTimeline);
    }

    public void shutdown() {
        playersByNumber.values().forEach(PlayerAI::shutdown);
        playersByNumber.clear();
        playersByController.clear();
    }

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

    public boolean isEnabled(int playerNumber) {
        PlayerAI playerAI = playersByNumber.get(playerNumber);
        return playerAI != null && playerAI.isEnabled();
    }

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

    private final class PlayerAI {
        private final int playerNumber;
        private final TetrisAI ai;
        private PlayerController controller;
        private Timeline activeTimeline;
        private boolean enabled;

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

        private void cancelActiveTimeline() {
            if (activeTimeline != null) {
                activeTimeline.stop();
                activeTimeline = null;
            }
        }

        private void shutdown() {
            cancelActiveTimeline();
        }
    }
}

package org.pg33.ai;

import javafx.application.Platform;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import org.pg33.controller.GameController;
import org.pg33.controller.ui.PlayerController;
import org.pg33.model.tetromino.Tetromino;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;

/**
 * Orchestrates when to ask the AI for a move and executes it.
 * Now uses native Java AI with ONNX Runtime - no Python dependencies.
 * Adapted to work with the current GameController architecture.
 */
public class AIManager {
    private static final Logger logger = LoggerFactory.getLogger(AIManager.class);
    private final GameController gameController;
    private final TetrisAI ai;
    private boolean enabled;
    private Timeline activeTimeline;
    private static final int STEP_DELAY_MS = 70; // tweakable animation speed
    
    // Cache player1 reference for direct access
    private PlayerController player1;

    public AIManager(GameController controller) {
        this.gameController = controller;
        this.enabled = false; // TODO: Add AI settings to SettingsModel
        ai = new TetrisAI();
        
        // Get player1 reference using reflection since it's private
        try {
            Field player1Field = GameController.class.getDeclaredField("player1");
            player1Field.setAccessible(true);
            this.player1 = (PlayerController) player1Field.get(gameController);
            logger.debug("Successfully obtained player1 reference for AI control");
        } catch (Exception e) {
            logger.error("Failed to obtain player1 reference: {}", e.getMessage());
            this.enabled = false; // Disable AI if we can't access player1
        }
    }

    public void startIfEnabled() {
        // No-op for Java AI
    }

    public void onNewPiece() {
        if (!enabled || player1 == null) return;
        
        // Don't make moves if game is paused
        if (gameController.isPaused()) {
            logger.debug("AI skipping move - game is paused");
            return;
        }
        
        // Get active tetromino from player1
        Tetromino active = player1.getActiveTetromino();
        if (active == null) return;
        
        // Extract board state using reflection to access player1's game grid
        int[][] board;
        try {
            Field gameStateField = PlayerController.class.getDeclaredField("gameState");
            gameStateField.setAccessible(true);
            Object gameState = gameStateField.get(player1);
            
            Field gameGridField = gameState.getClass().getDeclaredField("gameGrid");
            gameGridField.setAccessible(true);
            Object gameGrid = gameGridField.get(gameState);
            
            board = BoardStateExtractor.extract((org.pg33.model.grid.GameGrid) gameGrid, active);
        } catch (Exception e) {
            logger.error("Failed to extract board state: {}", e.getMessage());
            return;
        }
        
        // Convert piece name to piece type index
        String pieceName = active.getShapeName(); // Use getShapeName() from Block class
        String type = pieceName.contains("-") ? pieceName.substring(0, pieceName.indexOf('-')) : pieceName;
        type = type.substring(0, 1); // single letter (I,T,S,Z,L,J,O)
        int pieceType = convertPieceType(type);
        
        AIMove move = ai.getBestMove(board, pieceType);
        if (move == null || move.targetX() < 0) return; // none
        logger.debug("Received AI move: targetX={} rotations={} action={}", move.targetX(), move.rotations(), move.action());
        Platform.runLater(() -> executeMove(move));
    }
    
    private int convertPieceType(String type) {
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

    private void executeMove(AIMove move) {
        if (player1 == null) return;
        
        // Don't execute moves if game is paused
        if (gameController.isPaused()) {
            logger.debug("AI cancelling move execution - game is paused");
            return;
        }
        
        Tetromino active = player1.getActiveTetromino();
        if (active == null) return;
        cancelActiveTimeline();
        int targetX = move.targetX();
        int rotations = move.rotations();
        logger.debug("Executing AI move (animated): currentX={} targetX={} rotations={}", active.getX(), targetX, rotations);

        activeTimeline = new Timeline();
        int frameIndex = 0;
        // Rotation steps - call player1.rotate() directly
        for (int i = 0; i < rotations; i++) {
            int fi = frameIndex++;
            activeTimeline.getKeyFrames().add(new KeyFrame(Duration.millis(fi * STEP_DELAY_MS), e -> {
                if (!gameController.isPaused()) player1.rotate();
            }));
        }
        // Horizontal steps
        // Because active reference will update coords, we read direction each frame
        int maxSteps = Math.abs(active.getX() - targetX) + 10; // safety cap
        for (int i = 0; i < maxSteps; i++) {
            int fi = frameIndex++;
            activeTimeline.getKeyFrames().add(new KeyFrame(Duration.millis(fi * STEP_DELAY_MS), e -> {
                if (gameController.isPaused()) return; // Skip if paused
                Tetromino cur = player1.getActiveTetromino();
                if (cur != null) {
                    if (cur.getX() > targetX) {
                        player1.moveLeft();
                    } else if (cur.getX() < targetX) {
                        player1.moveRight();
                    }
                }
            }));
        }
        // Final drop - call player1.drop() directly
        activeTimeline.getKeyFrames().add(new KeyFrame(Duration.millis(frameIndex * STEP_DELAY_MS + STEP_DELAY_MS), e -> {
            if (!gameController.isPaused()) player1.drop();
        }));
        activeTimeline.setOnFinished(e -> activeTimeline = null);
        activeTimeline.play();
    }

    private void cancelActiveTimeline() {
        if (activeTimeline != null) {
            activeTimeline.stop();
            activeTimeline = null;
        }
    }

    public void cancelOngoing() { cancelActiveTimeline(); }

    public void shutdown() { 
        // No-op for Java AI - no resources to clean up
    }
    
    /**
     * Enable or disable the AI
     * @param enabled true to enable AI, false to disable
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) {
            cancelOngoing();
        }
        logger.info("AI {} {}", enabled ? "enabled" : "disabled", this.enabled ? "(active)" : "(inactive)");
    }
    
    /**
     * Check if AI is currently enabled
     * @return true if AI is enabled
     */
    public boolean isEnabled() {
        return enabled && player1 != null;
    }
}

package org.pg33.ai;

import javafx.application.Platform;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import org.pg33.controller.GameController;
import org.pg33.model.SettingsModel;
import org.pg33.model.tetromino.Tetromino;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Orchestrates when to ask the AI for a move and executes it.
 * Now uses native Java AI with ONNX Runtime - no Python dependencies.
 */
public class AIManager {
    private static final Logger logger = LoggerFactory.getLogger(AIManager.class);
    private final GameController gameController;
    private final TetrisAI ai;
    private final SettingsModel settings = SettingsModel.getInstance();
    private boolean enabled;
    private Timeline activeTimeline;
    private static final int STEP_DELAY_MS = 70; // tweakable animation speed

    public AIManager(GameController controller) {
        this.gameController = controller;
        this.enabled = Boolean.TRUE.equals(settings.getAiPlayEnabled());
        ai = new TetrisAI();
    }

    public void startIfEnabled() {
        // No-op for Java AI
    }

    public void onNewPiece() {
        if (!enabled) return;
        Tetromino active = gameController.getActiveTetromino();
        int[][] board = BoardStateExtractor.extract(gameController.getGameState().getGameGrid(), active);
        
        // Convert piece name to piece type index
        String pieceName = active.getShapeNamePublic();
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
        Tetromino active = gameController.getActiveTetromino();
        if (active == null) return;
        cancelActiveTimeline();
        int targetX = move.targetX();
        int rotations = move.rotations();
        logger.debug("Executing AI move (animated): currentX={} targetX={} rotations={}", active.getX(), targetX, rotations);

        activeTimeline = new Timeline();
        int frameIndex = 0;
        // Rotation steps
        for (int i = 0; i < rotations; i++) {
            int fi = frameIndex++;
            activeTimeline.getKeyFrames().add(new KeyFrame(Duration.millis(fi * STEP_DELAY_MS), e -> gameController.rotate()));
        }
        // Horizontal steps
        // Because active reference will update coords, we read direction each frame
        int maxSteps = Math.abs(active.getX() - targetX) + 10; // safety cap
        for (int i = 0; i < maxSteps; i++) {
            int fi = frameIndex++;
            activeTimeline.getKeyFrames().add(new KeyFrame(Duration.millis(fi * STEP_DELAY_MS), e -> {
                Tetromino cur = gameController.getActiveTetromino();
                if (cur.getX() > targetX) {
                    gameController.moveLeft();
                } else if (cur.getX() < targetX) {
                    gameController.moveRight();
                }
            }));
        }
        // Final drop
        activeTimeline.getKeyFrames().add(new KeyFrame(Duration.millis(frameIndex * STEP_DELAY_MS + STEP_DELAY_MS), e -> gameController.drop()));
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
}

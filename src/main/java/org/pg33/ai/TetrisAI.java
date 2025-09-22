package org.pg33.ai;

/**
 * TetrisAI implements a neural network-based Tetris AI agent using ONNX Runtime.
 * The AI evaluates all possible moves for the current piece and selects the best one
 * based on a trained deep Q-network model.
 * 
 * Features evaluated: lines cleared, holes, bumpiness, and total height.
 * No Python dependencies - runs natively in Java.
 */
import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtSession;
import java.util.Map;

public class TetrisAI {
    private OrtEnvironment env;
    private OrtSession session;

    /**
     * Creates a new TetrisAI instance and loads the ONNX model.
     * The model file "tetris_ai.onnx" must be available in the classpath resources.
     * @throws RuntimeException if the model file cannot be loaded
     */
    public TetrisAI() {
        try {
            env = OrtEnvironment.getEnvironment();
            // Load ONNX model from resources using InputStream
            var modelStream = getClass().getClassLoader().getResourceAsStream("tetris_ai.onnx");
            if (modelStream == null) {
                throw new RuntimeException("tetris_ai.onnx not found in resources");
            }
            byte[] modelBytes = modelStream.readAllBytes();
            session = env.createSession(modelBytes, new OrtSession.SessionOptions());
            modelStream.close();
        } catch (Exception e) {
            e.printStackTrace();
            session = null;
        }
    }

    /**
     * Runs ONNX inference on board state features to get a Q-value score.
     * @param state The state features as [linesCleared, holes, bumpiness, height]
     * @return The Q-value score for this state, or 0.0f if inference fails
     */
    private float runInference(float[] state) {
        if (session == null) return 0.0f;
        try {
            // ONNX expects input as a 2D float array [batch, features]
            float[][] input = new float[1][state.length];
            System.arraycopy(state, 0, input[0], 0, state.length);
            OnnxTensor tensor = OnnxTensor.createTensor(env, input);
            OrtSession.Result result = session.run(Map.of("input", tensor));
            float[][] output = (float[][]) result.get(0).getValue();
            tensor.close();
            result.close();
            // Return the Q-value
            return output[0][0];
        } catch (Exception e) {
            e.printStackTrace();
            return 0.0f;
        }
    }

    // --- State evaluation and move generation stubs ---

    /**
     * Evaluates the board and returns [linesCleared, holes, bumpiness, height].
     * @param board The current board state
     * @return float[] features
     */
    public float[] evaluateState(int[][] board) {
        int linesCleared = countClearedLines(board);
        int holes = countHoles(board);
        int[] heightAndBumpiness = getHeightAndBumpiness(board);
        int totalHeight = heightAndBumpiness[0];
        int bumpiness = heightAndBumpiness[1];
        
        return new float[] {linesCleared, holes, bumpiness, totalHeight};
    }

    /**
     * Generates the best move by evaluating all possible positions and rotations.
     * @param board The current board state
     * @param pieceType The piece type (0=O, 1=T, 2=S, 3=Z, 4=I, 5=J, 6=L)
     * @return AIMove with best position and rotation
     */
    public AIMove getBestMove(int[][] board, int pieceType) {
        if (session == null) return new AIMove(5, 0, "DROP");
        
        int[][][] pieces = getPieces();
        int[][] piece = pieces[pieceType];
        
        // Determine number of rotations for this piece type
        int numRotations = getNumRotations(pieceType);
        
        float bestScore = Float.NEGATIVE_INFINITY;
        int bestX = 5, bestRotations = 0;
        
        try {
            // Try all rotations
            int[][] currentPiece = piece;
            for (int rotation = 0; rotation < numRotations; rotation++) {
                // Try all valid X positions for this rotation
                int maxX = 10 - currentPiece[0].length; // board width - piece width
                for (int x = 0; x <= maxX; x++) {
                    // Simulate dropping the piece at this position
                    int[][] resultBoard = simulateDrop(board, currentPiece, x);
                    if (resultBoard != null) {
                        // Evaluate this resulting state
                        float[] features = evaluateState(resultBoard);
                        float score = runInference(features);
                        
                        if (score > bestScore) {
                            bestScore = score;
                            bestX = x;
                            bestRotations = rotation;
                        }
                    }
                }
                // Rotate piece for next iteration
                currentPiece = rotatePiece(currentPiece);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return new AIMove(bestX, bestRotations, "DROP");
    }

    // Helper methods implementing the Python Tetris logic
    
    /**
     * Returns the shape definitions for all Tetris pieces.
     * @return 3D array where [pieceType][row][col] defines each piece shape
     */
    private int[][][] getPieces() {
        return new int[][][] {
            {{1, 1}, {1, 1}}, // O piece
            {{0, 2, 0}, {2, 2, 2}}, // T piece
            {{0, 3, 3}, {3, 3, 0}}, // S piece
            {{4, 4, 0}, {0, 4, 4}}, // Z piece
            {{5, 5, 5, 5}}, // I piece
            {{0, 0, 6}, {6, 6, 6}}, // J piece
            {{7, 0, 0}, {7, 7, 7}} // L piece
        };
    }
    
    /**
     * Returns the number of distinct rotations for a given piece type.
     * @param pieceType The piece type (0=O, 1=T, 2=S, 3=Z, 4=I, 5=J, 6=L)
     * @return Number of rotations (1 for O, 2 for S/Z/I, 4 for others)
     */
    private int getNumRotations(int pieceType) {
        if (pieceType == 0) return 1; // O piece
        if (pieceType == 2 || pieceType == 3 || pieceType == 4) return 2; // S, Z, I
        return 4; // T, J, L
    }
    
    /**
     * Counts the number of full lines (rows) in the board.
     * @param board The current board state
     * @return Number of completed lines
     */
    private int countClearedLines(int[][] board) {
        int cleared = 0;
        for (int[] row : board) {
            boolean full = true;
            for (int cell : row) {
                if (cell == 0) {
                    full = false;
                    break;
                }
            }
            if (full) cleared++;
        }
        return cleared;
    }
    
    /**
     * Counts the number of holes (empty cells below filled cells) in the board.
     * @param board The current board state
     * @return Number of holes
     */
    private int countHoles(int[][] board) {
        int holes = 0;
        int height = board.length;
        int width = board[0].length;
        
        for (int col = 0; col < width; col++) {
            int row = 0;
            // Find first non-empty cell in this column
            while (row < height && board[row][col] == 0) {
                row++;
            }
            // Count holes below this point
            for (int r = row + 1; r < height; r++) {
                if (board[r][col] == 0) {
                    holes++;
                }
            }
        }
        return holes;
    }
    
    /**
     * Calculates the total height of all columns and the bumpiness (height differences between adjacent columns).
     * @param board The current board state
     * @return int[] where [0] = total height, [1] = bumpiness
     */
    private int[] getHeightAndBumpiness(int[][] board) {
        int height = board.length;
        int width = board[0].length;
        int[] heights = new int[width];
        
        // Calculate height of each column
        for (int col = 0; col < width; col++) {
            for (int row = 0; row < height; row++) {
                if (board[row][col] != 0) {
                    heights[col] = height - row;
                    break;
                }
            }
        }
        
        // Calculate total height and bumpiness
        int totalHeight = 0;
        int bumpiness = 0;
        for (int i = 0; i < width; i++) {
            totalHeight += heights[i];
            if (i > 0) {
                bumpiness += Math.abs(heights[i] - heights[i-1]);
            }
        }
        
        return new int[] {totalHeight, bumpiness};
    }
    
    /**
     * Rotates a piece 90 degrees clockwise.
     * @param piece The piece shape to rotate
     * @return The rotated piece shape
     */
    private int[][] rotatePiece(int[][] piece) {
        int rows = piece.length;
        int cols = piece[0].length;
        int[][] rotated = new int[cols][rows];
        
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                rotated[j][rows - 1 - i] = piece[i][j];
            }
        }
        return rotated;
    }
    
    /**
     * Simulates dropping a piece at a specific x position and returns the resulting board state.
     * @param board The current board state
     * @param piece The piece shape to drop
     * @param x The x position to drop the piece
     * @return The board state after dropping and clearing lines, or null if invalid position
     */
    private int[][] simulateDrop(int[][] board, int[][] piece, int x) {
        int height = board.length;
        int width = board[0].length;
        
        // Find the lowest valid Y position
        int y = 0;
        while (y < height && !checkCollision(board, piece, x, y + 1)) {
            y++;
        }
        
        // Check if piece fits at this position
        if (checkCollision(board, piece, x, y)) {
            return null; // Invalid position
        }
        
        // Create new board with piece placed
        int[][] newBoard = new int[height][width];
        for (int i = 0; i < height; i++) {
            System.arraycopy(board[i], 0, newBoard[i], 0, width);
        }
        
        // Place piece on board
        for (int py = 0; py < piece.length; py++) {
            for (int px = 0; px < piece[py].length; px++) {
                if (piece[py][px] != 0 && y + py < height && x + px < width) {
                    newBoard[y + py][x + px] = piece[py][px];
                }
            }
        }
        
        // Clear full lines
        return clearLines(newBoard);
    }
    
    /**
     * Checks if a piece would collide with the board or boundaries at the given position.
     * @param board The current board state
     * @param piece The piece shape
     * @param x The x position
     * @param y The y position
     * @return true if collision detected, false otherwise
     */
    private boolean checkCollision(int[][] board, int[][] piece, int x, int y) {
        int height = board.length;
        int width = board[0].length;
        
        for (int py = 0; py < piece.length; py++) {
            for (int px = 0; px < piece[py].length; px++) {
                if (piece[py][px] != 0) {
                    int boardX = x + px;
                    int boardY = y + py;
                    
                    // Check bounds
                    if (boardX < 0 || boardX >= width || boardY >= height) {
                        return true;
                    }
                    
                    // Check collision with existing blocks
                    if (boardY >= 0 && board[boardY][boardX] != 0) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    /**
     * Removes all full lines from the board and shifts remaining lines down.
     * @param board The board state with potential full lines
     * @return The board state with full lines cleared
     */
    private int[][] clearLines(int[][] board) {
        int height = board.length;
        int width = board[0].length;
        int[][] newBoard = new int[height][width];
        int newRow = height - 1;
        
        // Copy non-full rows from bottom to top
        for (int row = height - 1; row >= 0; row--) {
            boolean full = true;
            for (int col = 0; col < width; col++) {
                if (board[row][col] == 0) {
                    full = false;
                    break;
                }
            }
            
            if (!full) {
                System.arraycopy(board[row], 0, newBoard[newRow], 0, width);
                newRow--;
            }
        }
        
        return newBoard;
    }

    // Add more helper methods as needed for rotation, collision, etc.
}

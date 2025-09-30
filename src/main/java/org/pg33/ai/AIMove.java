package org.pg33.ai;

/**
 * Simple immutable data carrier for an AI suggested move.
 */
public record AIMove(int targetX, int rotations, String action) {
    /**
     * Returns a default AIMove indicating no valid move was found.
     * @return AIMove with targetX=-1, rotations=0, action="NONE"
     */
    public static AIMove none() { return new AIMove(-1, 0, "NONE"); }
}

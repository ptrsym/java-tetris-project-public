package org.pg33.ai;

/**
 * Simple immutable data carrier for an AI suggested move.
 */
public record AIMove(int targetX, int rotations, String action) {
    public static AIMove none() { return new AIMove(-1, 0, "NONE"); }
}

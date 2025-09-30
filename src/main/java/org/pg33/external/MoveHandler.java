package org.pg33.external;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MoveHandler {
    private static final Logger logger = LoggerFactory.getLogger(MoveHandler.class);

    public void applyMove(OpMove move) {
        if (move == null) {
            logger.warn("No move received. Skipping external control.");
            return;
        }

        if (move.opX() == 0) {
            logger.info("Place tetromino at left-most position.");
        } else {
            logger.info("Move tetromino to X={}", move.opX());
        }

        if (move.opRotate() == 0) {
            logger.info("No rotation needed.");
        } else {
            logger.info("Rotate tetromino {} times.", move.opRotate());
        }

        // TODO: Add line to send move to player grid
    }
}

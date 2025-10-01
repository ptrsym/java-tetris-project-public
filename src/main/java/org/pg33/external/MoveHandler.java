package org.pg33.external;

import org.pg33.controller.ui.PlayerController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MoveHandler {
    private static final Logger logger = LoggerFactory.getLogger(MoveHandler.class);
    private final PlayerController playerController;

    public MoveHandler(PlayerController playerController) {
        this.playerController = playerController;
    }

    public void applyMove(OpMove move) {
        if (move == null) {
            logger.warn("Received null move. Skipping application.");
            return;
        }
        playerController.applyOpMove(move);
    }
}

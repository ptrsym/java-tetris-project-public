package org.pg33;

/**
 * Launcher class for the Tetris application.
 * This class serves as a workaround for creating an executable JAR with JavaFX.
 * It doesn't extend Application, which allows the JAR to run without module path issues.
 */
public class Launcher {
    public static void main(String[] args) {
        Tetris.main(args);
    }
}

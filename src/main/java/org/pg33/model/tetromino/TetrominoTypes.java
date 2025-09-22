package org.pg33.model.tetromino;

import javafx.scene.image.Image;
import org.pg33.Tetris;
import org.pg33.view.PlayerView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

public class TetrominoTypes {
    /**
     * The Logger for this class.
     * <p>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<p>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<p>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(TetrominoTypes.class);

    public enum TetrominoType {
        I, T, S, Z, L, J, O
    }

    public enum TetrominoImage {
        I(new Image(Objects.requireNonNull(Tetris.class.getClassLoader().getResourceAsStream("images/I-block.png")))),
        T(new Image(Objects.requireNonNull(Tetris.class.getClassLoader().getResourceAsStream("images/T-block.png")))),
        S(new Image(Objects.requireNonNull(Tetris.class.getClassLoader().getResourceAsStream("images/S-block.png")))),
        Z(new Image(Objects.requireNonNull(Tetris.class.getClassLoader().getResourceAsStream("images/Z-block.png")))),
        L(new Image(Objects.requireNonNull(Tetris.class.getClassLoader().getResourceAsStream("images/L-block.png")))),
        J(new Image(Objects.requireNonNull(Tetris.class.getClassLoader().getResourceAsStream("images/J-block.png")))),
        O(new Image(Objects.requireNonNull(Tetris.class.getClassLoader().getResourceAsStream("images/O-block.png"))));

        private Image image;

        TetrominoImage(Image image) {
            this.image = image;
            logger.debug("Tetromino Image Loaded: {}", this.image);
        }

        public Image getImage() {
            return image;
        }
    }

}

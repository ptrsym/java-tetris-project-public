package org.pg33.model.pane;

import javafx.scene.Group;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ScreenPane extends Group {
    /**
     * The Logger for this class.
     * <br><br>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<br><br>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<br><br>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(ScreenPane.class);

    private double minWidthValue;
    private double minHeightValue;
    private double prefWidthValue;
    private double prefHeightValue;

    public StackPane getStackPane() {
        return stackPane;
    }

    private StackPane stackPane;

    public ScreenPane(StackPane node) {
        super(node);
        this.stackPane = node;
        String id = stackPane.getId() + "Pane";
        this.setId(id);
        updateSize();
    }

    public void updateSize() {
        this.setMinWidthValue(computeMinWidth(0));
        this.setMinHeightValue(computeMinHeight(0));
        this.setPrefWidthValue(computeMinWidth(0));
        this.setPrefHeightValue(computeMinHeight(0));
        minWidth(minWidthValue);
        minHeight(minHeightValue);
        prefWidth(prefWidthValue);
        prefHeight(prefHeightValue);
    }

    public double getMinWidthValue() {
        return minWidthValue;
    }

    public void setMinWidthValue(double minWidthValue) {
        this.minWidthValue = minWidthValue;
    }

    public double getMinHeightValue() {
        return minHeightValue;
    }

    public void setMinHeightValue(double minHeightValue) {
        this.minHeightValue = minHeightValue;
    }

    public double getPrefWidthValue() {
        return prefWidthValue;
    }

    public void setPrefWidthValue(double prefWidthValue) {
        this.prefWidthValue = prefWidthValue;
    }

    public double getPrefHeightValue() {
        return prefHeightValue;
    }

    public void setPrefHeightValue(double prefHeightValue) {
        this.prefHeightValue = prefHeightValue;
    }


}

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

//    private double maxWidth;
//    private double maxHeight;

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

        //        this.minWidth = this.computeMinWidth(0);
//        this.minHeight = this.computeMinHeight(0);
//        this.prefWidth = this.computePrefWidth(0);
//        this.prefHeight = this.computePrefHeight(0);
//        setMinWidth(Region.USE_COMPUTED_SIZE);
//        setMinHeight(stackPane.getMinHeight());
//        setPrefWidth(stackPane.getWidth());
//        setPrefHeight(stackPane.getHeight());


//        setMinWidth(Region.USE_COMPUTED_SIZE);
//        setMinHeight(stackPane.getMinHeight());
//        setPrefWidth(stackPane.getMinWidth());
//        stackPane.setPrefHeight(Region.USE_COMPUTED_SIZE);
//        stackPane.setPrefWidth(Region.USE_COMPUTED_SIZE);
    }

//    public void setScreenSize() {
//        StackPane child = (StackPane) getChildren().getFirst();
//        setMinWidth(child.getMinWidth());
//        setMinHeight(child.getMinHeight());
////        double minWidth = this.computeMinWidth(this.getMinHeight());
////        double minHeight = this.computeMinHeight(this.getMinWidth());
////        this.maxHeightProperty().bind(this.getScene().getWindow().heightProperty());
//        setScreenAspectRatio();
//        logger.debug("Min Width: {}; Min Height: {}", getMinWidth(), minHeightProperty().doubleValue());
//        logger.debug("Children Min Width: {}; Min Height: {}", getChildren().getFirst(), child);
//    }

//    private void setScreenAspectRatio() {
//        double aspectRatio = minWidthProperty().doubleValue() / minHeightProperty().doubleValue();
//        // Maintain aspect Ratio
//        // Listener to adjust height from width changes
//        this.widthProperty().addListener((observable, oldWidth, newWidth) -> {
//            double newHeight = newWidth.doubleValue() / aspectRatio;
//            this.setHeight(newHeight);
//        });
//        // Listener to adjust width from height changes
//        this.heightProperty().addListener((observable, oldHeight, newHeight) -> {
//            double newWidth = newHeight.doubleValue() * aspectRatio;
//            this.setWidth(newWidth);
//        });
//    }

    public void updateSize() {
//        this.layoutChildren();
//        this.layout();
//        HBox box = (HBox) stackPane.getChildren().getFirst();
//        logger.debug(String.valueOf(box));
//        logger.debug("Box W: {}; H: {}",box.getHeight(), box.getWidth());
//        setMinWidth(stackPane.getMinWidth());
//        setMinHeight(stackPane.getMinHeight());
//        setPrefWidth(stackPane.getWidth());
//        setPrefHeight(stackPane.getHeight());
//        this.minWidth = computeMinWidth(0);
//        this.minHeight = computeMinHeight(0);
//        this.prefWidth = computePrefWidth(0);
//        this.prefHeight = computePrefHeight(0);
//        this.maxWidth = this.prefWidth;
//        this.maxHeight = this.prefHeight;
//        minWidth(computeMinWidth(0));
//        minHeight(computeMinHeight(0));
//        prefWidth(computePrefWidth(0));
//        prefHeight(computeMinHeight(0));
        this.setMinWidthValue(computeMinWidth(0));
        this.setMinHeightValue(computeMinHeight(0));
//        this.setPrefWidthValue(computePrefWidth(0));
//        this.setPrefHeightValue(computePrefHeight(0));
        this.setPrefWidthValue(computeMinWidth(0));
        this.setPrefHeightValue(computeMinHeight(0));
        minWidth(minWidthValue);
        minHeight(minHeightValue);
        prefWidth(prefWidthValue);
        prefHeight(prefHeightValue);
        logger.debug("ScreenPane computed this sizes: mW:{},mH:{},pW{},PH{}", this.computeMinWidth(0), this.computeMinHeight(0), this.computePrefWidth(0), this.computePrefHeight(0) );
        logger.debug("ScreenPane saved sizes: mW:{},mH:{},pW{},PH{}", minWidthValue, minHeightValue, prefWidthValue, prefHeightValue);
        logger.debug("ScreenPane StackPane sizes: mW:{},mH:{},pW{},PH{}", stackPane.getMinWidth(), stackPane.getMinHeight(), stackPane.getMinWidth(), stackPane.getPrefHeight() );
        logger.debug("ScreenPane StackPane Created: {}, {}", stackPane.getWidth(), stackPane.getHeight());
    }
//
//    public double getMinWidth() {
//        return minWidth;
//    }
//
//    public void setMinWidth(double minWidth) {
//        this.minWidth = minWidth;
//    }
//
//    public double getMinHeight() {
//        return minHeight;
//    }
//
//    public void setMinHeight(double minHeight) {
//        this.minHeight = minHeight;
//    }
//
//    public double getPrefWidth() {
//        return prefWidth;
//    }
//
//    public void setPrefWidth(double prefWidth) {
//        this.prefWidth = prefWidth;
//    }
//
//    public double getPrefHeight() {
//        return prefHeight;
//    }
//
//    public void setPrefHeight(double prefHeight) {
//        this.prefHeight = prefHeight;
//    }
//
//
//    public double getMaxWidth() {
//        return maxWidth;
//    }
//
//    public void setMaxWidth(double maxWidth) {
//        this.maxWidth = maxWidth;
//    }
//
//    public double getMaxHeight() {
//        return maxHeight;
//    }
//
//    public void setMaxHeight(double maxHeight) {
//        this.maxHeight = maxHeight;
//    }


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

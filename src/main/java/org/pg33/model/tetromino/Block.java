package org.pg33.model.tetromino;

import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

abstract class Block {
    private String shapeName;

    public Block(String shapeName) {
        setShapeName(shapeName);
    }

    public void setShapeName(String shapeName) {
        this.shapeName = shapeName;
    }

    public String getShapeName() { return shapeName; }

    private ImageView loadImageView() {
        // Load the corresponding image for the shapeName provided
        String file = "images/" + shapeName + ".png";
        return new ImageView(file);
    }
    public Pane getBlock() {
        // Create a Pane and the loaded image bound to the panes dimensions
        ImageView image = loadImageView();
        Pane pane = new Pane();
        pane.prefWidthProperty().bind(pane.heightProperty());
        pane.getChildren().add(image);
        image.fitHeightProperty().bind(pane.heightProperty());
        image.fitWidthProperty().bind(pane.widthProperty());
        return pane;
    }
}

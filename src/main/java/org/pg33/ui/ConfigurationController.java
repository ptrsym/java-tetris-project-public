package org.pg33.ui;

import javafx.scene.Scene;

public class ConfigurationController {
    //Constructor
    ConfigurationController() { width = 10 ; height = 20; }    //FIXME: Other attributes will need to be added into the constructor as they pop up. e.g. game-difficulty

    //Member Variables //TODO: Add other config options
    private Scene sceneConfig;
    private int width;
    private int height;

    //Member Functions: Getters
    public int getWidth() { return width; }
    public int getHeight() { return height; }

    //Member Functions: Setters
    public void setHeight(int height) { this.height = height; }
    public void setWidth(int width) { this.width = width; }
}

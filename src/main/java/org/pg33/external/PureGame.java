package org.pg33.external;

public class PureGame {
    private int width;
    private int height;
    private int[][] cells;
    private int[][] currentShape;
    private int[][] nextShape;


    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int[][] getCells() {
        return cells;
    }

    public int[][] getCurrentShape() {
        return currentShape;
    }

    public int[][] getNextShape() {
        return nextShape;
    }

    public void setWidth(int width) {
        this.width = width;
    }
    public void setHeight(int height) {
        this.height = height;
    }
    public void setCells(int[][] cells) {
        this.cells = cells;
    }
    public void setCurrentShape(int[][] currentShape) {
        this.currentShape = currentShape;
    }
    public void setNextShape(int[][] nextShape) {
        this.nextShape = nextShape;
    }
}


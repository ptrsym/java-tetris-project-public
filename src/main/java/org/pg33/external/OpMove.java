package org.pg33.external;

public record OpMove(int opX, int opRotate) {

    public int getOpRotate() {
        return opRotate;
    }

    public int getOpX() {
        return opX;
    }
}


package org.pg33.audio;

/**
 * Represents any playable audio asset in the game.
 */
public interface AudioAsset {
    /**
     * Plays the audio asset, applying volume from SettingsModel.
     */
    void play();
}
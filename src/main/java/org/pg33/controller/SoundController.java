package org.pg33.controller;

import org.pg33.audio.Music;
import org.pg33.audio.Effect;
import org.pg33.model.SettingsModel;
import javafx.scene.media.MediaPlayer;

/**
 * SoundController manages all audio playback for the game.
 * It delegates short effects and music tracks to AudioAsset enums.
 */

public class SoundController {

    private MediaPlayer currentMusic;

    /**
     * Plays a sound effect using the Effect enum.
     *
     * @param effect The sound effect to play
     */
    public void playEffect(Effect effect) {
        if (SettingsModel.getInstance().getSoundFXEnabled()) {
            effect.play();
        }
    }
    /**
     * Plays a music track using the Music enum.
     *
     * @param track The music track to play
     */
    public void playMusic(Music track) {
        track.play();
        currentMusic = track.getPlayer();
    }

    /**
     * Stops and disposes of the current music track.
     */
    public void stopMusic() {
        if (currentMusic != null) {
            currentMusic.stop();
            currentMusic.dispose();
            currentMusic = null;
        }
    }

    /**
     * Mutes all audio output.
     */
    public void muteAll() {
        if (currentMusic != null) {
            currentMusic.pause();
        }
    }

    /**
     * Unmutes and resumes music if enabled.
     */
    public void unmuteAll() {
        if (currentMusic != null && SettingsModel.getInstance().getMusicEnabled()) {
            currentMusic.play();
        }
    }

    public void updateMusicVolume() {
        if (currentMusic != null) {
            currentMusic.setVolume(SettingsModel.getInstance().getMusicVolume() / 100.0);
        }
    }

}

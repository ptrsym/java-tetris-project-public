package org.pg33.controller;

import org.pg33.model.SettingsModel;
import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import org.pg33.model.game.TetrisGameState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * SoundController manages all audio playback for the game.
 */

public class SoundController {
    /**
     * The Logger for this class.
     * <br><br>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<br><br>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<br><br>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    private static final Logger logger = LoggerFactory.getLogger(SoundController.class);

    private static SoundController instance;

    public static SoundController getInstance() {
        logger.debug("Getting SoundController Instance.");
        if (instance == null) instance = new SoundController();
        return instance;
    }

    private MediaPlayer currentMusic;

    public enum Effect {
        FEEDBACK,
        CLICK
    }

    private static final Map<Effect, String> PATHS = Map.of (
      Effect.CLICK, "/sounds/click.wav",
      Effect.FEEDBACK, "/sounds/feedback.wav"
    );

    private final Map<Effect, AudioClip> cache = new EnumMap<>(Effect.class);

    /**
     * Plays a short sound effect.
     */
    public void playEffect (Effect effect) {
        logger.debug("Playing Effect: {}", effect);
        if (!SettingsModel.getInstance().getSoundFXEnabled()) return;

        AudioClip clip = cache.computeIfAbsent(effect, this::load);
        if (clip != null) {
            clip.setVolume(SettingsModel.getInstance().getSoundFXVolume() / 100.0);
            clip.play();
        }
    }

    /**
     * Loads an AudioClip for the given effect safely.
     */
    private AudioClip load(Effect effect) {
        logger.debug("Loading Effect: {}", effect);
        String path = PATHS.get(effect);
        if (path == null) return null;

        URL url = Objects.requireNonNull(
                getClass().getResource(path),
                "SFX resource not found: " + path
        );
        logger.debug("Loaded Effect: {}", effect);
        return new AudioClip(url.toExternalForm());
    }

    public enum Music { THEME }

    private static final Map<Music, String> MUSIC_PATHS = Map.of (
            Music.THEME, "/sounds/theme.mp3"
    );

    /**
     * Plays a music track.
     */
    public void playMusic(Music track) {
        logger.debug("Playing Music Track: {}", track);
        SettingsModel model = SettingsModel.getInstance();

        if (!model.getMusicEnabled()) {
            // Initialize MediaPlayer anyway, but don’t play yet
            if (currentMusic == null) initMediaPlayer(track);
            return;
        }

        stopMusic();
        initMediaPlayer(track);
        currentMusic.play();
    }


//    public void playMusic(Music track) {
//        if (!SettingsModel.getInstance().getMusicEnabled()) return;
//
//        stopMusic(); // stop current track
//
//        String path = MUSIC_PATHS.get(track);
//        if (path == null) return;
//
//        Media media = new Media(Objects.requireNonNull(getClass().getResource(path),
//                "Music resource not found: " + path).toExternalForm());
//
//        currentMusic = new MediaPlayer(media);
//        currentMusic.setCycleCount(MediaPlayer.INDEFINITE);
//        currentMusic.setVolume(SettingsModel.getInstance().getMusicVolume()/100.0);
//        currentMusic.play();
//
//    }

    private void initMediaPlayer(Music track) {
        logger.debug("Initialising Media Player Music Track: {}", track);
        String path = MUSIC_PATHS.get(track);
        if (path == null) return;

        Media media = new Media(Objects.requireNonNull(getClass().getResource(path),
                "Music resource not found: " + path).toExternalForm());
        currentMusic = new MediaPlayer(media);
        currentMusic.setCycleCount(MediaPlayer.INDEFINITE);
        currentMusic.setVolume(SettingsModel.getInstance().getMusicVolume()/100.0);
    }



    /**
     * Stops and disposes of the current music track.
     */
    public void stopMusic() {
        logger.debug("Stopping Music.");
        if (currentMusic != null) {
            currentMusic.stop();
            currentMusic.dispose();
            currentMusic = null;
        }
    }
    /**
     * Pauses music audio output.
     */
    public void pauseMusic() {
        logger.debug("Pausing Music.");
        if (currentMusic != null) {
            currentMusic.pause();
        }
    }

    /**
     * resumes music if enabled.
     */
    public void unpauseMusic() {
        logger.debug("Unpausing Music.");
        if (currentMusic != null && SettingsModel.getInstance().getMusicEnabled()) {
            currentMusic.play();
        }
    }

    /**
     * updates the currently playing track with new volume settings.
     */
    public void updateMusicVolume() {
        logger.debug("Updating Music Volume.");
        if (currentMusic != null) {
            currentMusic.setVolume(SettingsModel.getInstance().getMusicVolume() / 100.0);
        }
    }
}

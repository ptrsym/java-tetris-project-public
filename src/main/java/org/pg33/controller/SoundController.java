package org.pg33.controller;

import org.pg33.model.SettingsModel;
import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.net.URL;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * SoundController manages all audio playback for the game.
 */

public class SoundController {
    /**
     * The Logger for this class.
     * <p>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<p>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<p>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    private static final Logger logger = LoggerFactory.getLogger(SoundController.class);

    private static volatile SoundController instance;

    /**
     * Returns the singleton instance of SoundController.
     *
     * @return the shared SoundController instance
     */
    public static SoundController getInstance() {
        logger.debug("Getting SoundController Instance.");
        if (instance == null) {
            synchronized (SoundController.class) {
                if (instance == null) {
                    instance = new SoundController();
                }
            }
        }
        return instance;
    }

    private MediaPlayer currentMusic;

    public enum Effect {
        FEEDBACK,
        CLICK,
        DROP,
        ROTATE
    }

    private static final Map<Effect, String> PATHS = Map.of (
      Effect.CLICK, "/sounds/click.wav",
      Effect.FEEDBACK, "/sounds/feedback.wav",
      Effect.DROP, "/sounds/drop.wav",
      Effect.ROTATE, "/sounds/spin.wav"
    );

    private final Map<Effect, AudioClip> cache = new ConcurrentHashMap<>();
    /**
     * Plays a short sound effect if sound FX are enabled.
     * Caches the AudioClip after first load.
     *
     * @param effect the Effect enum representing the sound to play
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
     * Returns null if the effect has no associated path.
     *
     * @param effect the Effect enum to load
     * @return the loaded AudioClip, or null if not found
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
     * Plays the selected music track if music is enabled.
     * Initializes MediaPlayer if needed.
     *
     * @param track the Music enum representing the track to play
     */

    public synchronized void playMusic(Music track) {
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

    /**
     * Initializes the MediaPlayer for the given music track.
     * Sets looping and volume based on current settings.
     *
     * @param track the Music enum representing the track to initialize
     */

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
     * Clears the MediaPlayer reference.
     */
    public synchronized void stopMusic() {
        logger.debug("Stopping Music.");
        if (currentMusic != null) {
            currentMusic.stop();
            currentMusic.dispose();
            currentMusic = null;
        }
    }
    /**
     * Pauses the currently playing music track.
     */
    public synchronized void pauseMusic() {
        logger.debug("Pausing Music.");
        if (currentMusic != null) {
            currentMusic.pause();
        }
    }

    /**
     * Resumes music playback if music is enabled.
     */
    public synchronized void unpauseMusic() {
        logger.debug("Unpausing Music.");
        if (currentMusic != null && SettingsModel.getInstance().getMusicEnabled()) {
            currentMusic.play();
        }
    }

    /**
     * Updates the volume of the currently playing music track.
     * Uses the latest value from SettingsModel.
     */
    public synchronized void updateMusicVolume() {
        logger.debug("Updating Music Volume.");
        if (currentMusic != null) {
            currentMusic.setVolume(SettingsModel.getInstance().getMusicVolume() / 100.0);
        }
    }
}

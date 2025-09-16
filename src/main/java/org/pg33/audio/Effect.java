package org.pg33.audio;

import javafx.scene.media.AudioClip;
import org.pg33.model.SettingsModel;
import java.util.EnumMap;
import java.util.Map;

public enum Effect implements AudioAsset {

    FEEDBACK("/sounds/feedback.wav"),
   // DROP("/sounds/drop.wav"),
   // CLEAR("/sounds/clear.wav"),
   // GAME_OVER("/sounds/gameover.wav"),
    CLICK("/sounds/clear.wav");

    private static final Map<Effect, AudioClip> cache = new EnumMap<>(Effect.class);
    private final String path;

    Effect(String path) {
        this.path = path;
    }

    @Override
    public void play() {
        SettingsModel settings = SettingsModel.getInstance();
        if (!settings.getSoundFXEnabled()) return;

        AudioClip clip = cache.computeIfAbsent(this, effect ->
                new AudioClip(Effect.class.getResource(effect.path).toExternalForm())
        );

        double volume = settings.getSoundFXVolume() / 100.0;
        clip.setVolume(volume);
        clip.play();
    }

}

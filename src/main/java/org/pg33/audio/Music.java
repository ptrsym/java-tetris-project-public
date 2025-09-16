package org.pg33.audio;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import org.pg33.model.SettingsModel;

public enum Music implements AudioAsset{
    THEME("/sounds/theme.mp3");

    private final String path;
    private MediaPlayer player;

    Music(String path) {
        this.path = path;
    }

    @Override
    public void play() {
        SettingsModel settings = SettingsModel.getInstance();
        if (!settings.getMusicEnabled()) return;

        if (player == null) {
            Media media = new Media(getClass().getResource(path).toExternalForm());
            player = new MediaPlayer(media);
            player.setCycleCount(MediaPlayer.INDEFINITE);
        } else {
            player.stop();
        }

        player.setVolume(settings.getMusicVolume() / 100.0);
        player.play();
    }


    public MediaPlayer getPlayer() {
        return player;
    }
}

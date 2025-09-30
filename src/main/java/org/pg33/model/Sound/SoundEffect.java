package org.pg33.model.Sound;

import javafx.scene.media.AudioClip;
import org.pg33.Tetris;
import org.pg33.model.SettingsModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.IntStream;

public class SoundEffect {
    /**
     * The Logger for this class.
     * <p>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<p>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<p>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(SoundEffect.class);

    public enum EffectType {
        FIRST_LINE_CLEARED(new String[]{"firstblood", "firstblood2", "firstblood3", "firstblood4"}, new Integer[]{1, 1, 1, 1}),
        ONE_LINE_CLEARED(new String[]{"headhunter", "headhunter2", "headshot", "headshot2", "headshot3", "headshot4", "bullseye", "eagleeye", "eagleeye2", "assassin"}, new Integer[]{3, 3, 3, 3, 3, 3, 3, 3, 3, 3}),
        TWO_LINES_CLEARED(new String[]{"doublekill", "doublekill2", "doublekill3"}, new Integer[]{4, 4, 4}),
        THREE_LINES_CLEARED(new String[]{"triplekill", "hattrick", "hattrick2"}, new Integer[]{5, 5, 5}),
        FOUR_LINES_CLEARED(new String[]{"quadrakill", "ludicrouskill", "monsterkill", "ultrakill", "ultrakill2"}, new Integer[]{5, 5, 5, 5, 5}),
        ONE_TO_FOUR_LINES_CLEARED(new String[]{"killingmachine", "killingspree2", "unstoppable2", "pancake", "whickedsick"}, new Integer[]{2, 2, 2, 1, 2}),
        TWO_TO_FOUR_LINES_CLEARED(new String[]{"comboking","multikill", "dominating2", "vengeance", "rampage", "rampage2", "ownage", "unreal", "maniac", "unstoppable"}, new Integer[]{3, 3, 3, 3, 3, 3, 3, 3, 3, 3}),
        THREE_TOFOUR_LINES_CLEARED(new String[]{"megakill", "monsterkill2", "multikill2", "unstoppable2", "dominating", "killingspree", "massacre"}, new Integer[]{4, 4, 4, 4, 4, 4, 4}),
        GAME_OVER(new String[]{"laughs", "laughs2", "laughs3", "laughs4", "humiliating", "humiliatingdefeat", "humiliation", "shutdown"}, new Integer[]{1,1,1,1,1,1,1,1}),
        GAME_OVER_HIGH_SCORE(new String[]{"flawlessvictory", "godlike", "godlike2", "impressive", "excellent", "outstanding"}, new Integer[]{1,1,1,1,1,1});

        private final String[] effectNames;
        private final Integer[] effectWeights;

        EffectType(String[] strings, Integer[] ints) {
            logger.debug("EffectType Loaded: {}", this);
            this.effectNames = strings;
            this.effectWeights = ints;

        }
        public String[] getEffectNames() {
            return effectNames;
        }
        public Integer[] getEffectWeights() {
            return effectWeights;
        }
    }

    public enum EffectSound {
        FIRST_LINE_CLEARED(EffectType.FIRST_LINE_CLEARED),
        ONE_LINE_CLEARED(EffectType.ONE_LINE_CLEARED, EffectType.ONE_TO_FOUR_LINES_CLEARED),
        TWO_LINES_CLEARED(EffectType.TWO_LINES_CLEARED, EffectType.ONE_TO_FOUR_LINES_CLEARED, EffectType.TWO_TO_FOUR_LINES_CLEARED),
        THREE_LINES_CLEARED(EffectType.THREE_LINES_CLEARED, EffectType.ONE_TO_FOUR_LINES_CLEARED, EffectType.TWO_TO_FOUR_LINES_CLEARED, EffectType.THREE_TOFOUR_LINES_CLEARED),
        FOUR_LINES_CLEARED(EffectType.FOUR_LINES_CLEARED, EffectType.ONE_TO_FOUR_LINES_CLEARED, EffectType.TWO_TO_FOUR_LINES_CLEARED, EffectType.THREE_TOFOUR_LINES_CLEARED),
        GAME_OVER(EffectType.GAME_OVER),
        GAME_OVER_HIGH_SCORE(EffectType.GAME_OVER_HIGH_SCORE);


        private ArrayList<AudioClip> effectSounds = new ArrayList<>();
        private final ArrayList<String> effectNames = new ArrayList<>();
        private final ArrayList<Integer> effectWeights = new ArrayList<>();

        EffectSound(EffectType... effectTypes) {
            logger.debug("Sound EffectSound Loading: {}", (Object) effectTypes);
            for (EffectType effectType : effectTypes) {
                logger.debug("Sound EffectSound Loading: {}", (Object) effectType);
                this.effectNames.addAll(Arrays.asList(effectType.getEffectNames()));
                this.effectWeights.addAll(List.of(effectType.getEffectWeights()));
            }
            this.effectSounds = loadAudioClips(this.effectNames);
            logger.debug("Sound EffectSound Loaded: {}", this);
        }

        private ArrayList<AudioClip> loadAudioClips(ArrayList<String> names) {
            logger.debug("Loading AudioClips: {}", names);
            ArrayList<AudioClip> clips = new ArrayList<>();
            for (String name : names) {
                logger.debug("Loading AudioClip: {}", name);
                AudioClip clip = new AudioClip(Objects.requireNonNull(Tetris.class.getClassLoader().getResource("sounds/quake/" + name + ".wav")).toString());
                clips.add(clip);
                logger.debug("Sound Effect Loaded: {}", clip);
            }
            return clips;
        }

        /**
         * Plays a random sound effect from the list based on their weights.
         * If sound effects are disabled in settings, this method does nothing.
         */
        public void play() {
            if (!SettingsModel.getInstance().getSoundFXEnabled()) {
                logger.debug("Sound Effects are disabled in settings. Not playing sound.");
                return;
            }
            int totalWeight = effectWeights.stream().mapToInt(Integer::intValue).sum(); // Sum of all weights
            int randomWeight = (int) (Math.random() * totalWeight); // Random number between 0 and totalWeight
            int cumulativeWeight = 0; // Cumulative weight to compare against randomWeight
            ArrayList<Integer> indices = new ArrayList<>(IntStream.range(0, effectSounds.size())
                    .boxed()
                    .toList()); // List of effectSounds indices to shuffle
            logger.debug("Indices: {}", indices);
            Collections.shuffle(indices); // Shuffle the indices to add randomness
            logger.debug("Shuffled Indices: {}", indices);
            // Iterate through the effects and play the one where the randomWeight falls within its weight range using the value from the shuffled indices to select the sound
            for (int i = 0; i < indices.size(); i++) {
                cumulativeWeight += effectWeights.get((int) indices.get(i));
                if (randomWeight < cumulativeWeight) {
                    AudioClip clip = effectSounds.get(i);
                    clip.setVolume(0.5);
                    clip.play();
                    logger.debug("Playing Chosen Index: {}; Sound Effect: {}; {}", i, effectNames.get(i), clip);
                    break;
                }
            }
        }
    }
}
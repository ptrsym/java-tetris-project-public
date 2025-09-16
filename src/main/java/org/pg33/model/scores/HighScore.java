package org.pg33.model.scores;

/**
 * This Record is used to hold the name and score of a players High Score.
 *
 * @param name  The Name of the player who achieved this High Score
 * @param score The Score the player achieved
 * @param type The type of player
 */
public record HighScore(String name, Integer score, String type) implements Comparable<HighScore> {

    @Override
    public String toString() {
        return String.format("%1s:%2$,d", this.name(), this.score());
    }

    /**
     * This Method is used to compare this HighScore's score value to another's.
     *
     * @param other
     * The object to be compared.
     * @return
     * the value 0 {@code if x == y}; a value less than 0 if {@code x < y}; and a value greater than 0 {@code if x > y}
     */
    @Override
    public int compareTo(HighScore other) {
        return Integer.compare(this.score(), other.score());
    }
}

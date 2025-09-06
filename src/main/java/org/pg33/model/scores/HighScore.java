/*
package org.pg33.model;

public class HighScore implements Comparable<org.pg33.model.highscore.HighScore> {
    private String name;
    private Integer score;

    public HighScore(String name, Integer score) {
        this.name = name;
        this.score = score;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    @Override
    public String toString() {
        return String.format("%1s:%2$,d", this.getName(), this.getScore());
    }

    @Override
    public int compareTo(HighScore o) {
        return Integer.compare(this.score, o.score);
    }
}*/

/*
    Record version of highscore needs to be checked please
    Uses java record to get high score name and score with new high score constructor.
*/
package org.pg33.model.scores;

public record HighScore(String name, Integer score) implements Comparable<HighScore> {

    @Override
    public String toString() {
        return String.format("%1s:%2$,d", this.name(), this.score());
    }

    @Override
    public int compareTo(HighScore other) {
        return Integer.compare(this.score(), other.score());
    }
}

package org.pg33.model;

public class HighScore implements Comparable<org.pg33.model.HighScore> {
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
}

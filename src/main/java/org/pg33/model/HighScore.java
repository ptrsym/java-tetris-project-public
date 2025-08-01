package org.pg33.model;

public class HighScore implements Comparable<org.pg33.model.HighScore> {
    private String name;
    private Long score;

    public HighScore(String name, long score) {
        this.name = name;
        this.score = score;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getScore() {
        return score;
    }

    public void setScore(Long score) {
        this.score = score;
    }

    @Override
    public String toString() {
        return String.format("%1s:%2$,d", this.getName(), this.getScore());
    }

//    @Override
//    public int compareTo(org.pg33.HighScore other) {
//        return Long.compare(this.score, other.score);
//    }

    @Override
    public int compareTo(HighScore o) {
        return Long.compare(this.score, o.score);
    }
}

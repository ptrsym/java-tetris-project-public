package org.pg33.util;
import org.pg33.model.Settings;

public class GameScore
{
    //Constructors
    public GameScore() { this.score = 0; this.settings = Settings.getInstance(); }
    public GameScore(int gscore, Settings gsettings) { this.score = gscore; this.settings = gsettings; }

    //Variables: Local
    private int score;

    //Variables: Object
    private Settings settings;

    //Methods: Setters
    public void setScore(int score) { this.score = score; }

    //Methods: Getters
    public int getScore()   { return score; }

    //Methods: Logic
    //This function can handle all scoring throughout the game. It gets passed what settings the game is working with and uses that for the game difficulty
    //Here is a dumb little way to calculate a score based on the level of the game and what multiplier you're up to and how many points the action was worth
    public void processScore(int points,int multiplier)
    {
        int current_score = this.getScore();
        for(int i = 0; i < multiplier; i++)
        {
            current_score += points * settings.getLevel();
        }
        this.setScore(current_score);
    }
}

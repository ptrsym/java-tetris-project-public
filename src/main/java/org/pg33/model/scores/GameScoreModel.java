package org.pg33.model.scores;

import org.pg33.model.SettingsModel;

public class GameScoreModel
{
    //Constructors
    public GameScoreModel() { this.score = 0; this.settingsModel = SettingsModel.getInstance(); }
    public GameScoreModel(int gscore, SettingsModel gsettings) { this.score = gscore; this.settingsModel = gsettings; }

    //Variables: Local
    private int score;

    //Variables: Object
    //TODO: Can settingsModel be removed from GameScore Model, it doesn't seem to be used.
    private SettingsModel settingsModel;

    //Methods: Setters
    public void setScore(int score) { this.score = score; }

    //Methods: Getters
    public int getScore()   { return score; }
    public String getScoreString()   { return String.valueOf(score); }

    //Methods: Logic
    //This function can handle all scoring throughout the game. It gets passed what settings the game is working with and uses that for the game difficulty
    //Here is a dumb little way to calculate a score based on the level of the game and what multiplier you're up to and how many points the action was worth
    public void processScore(int points,int multiplier)
    {
        int current_score = this.getScore();
        for(int i = 0; i < multiplier; i++)
        {
            current_score += points;
        }
        this.setScore(current_score);
    }
}

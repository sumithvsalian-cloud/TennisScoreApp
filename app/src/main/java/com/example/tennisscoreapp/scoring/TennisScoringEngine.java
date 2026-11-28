package com.example.tennisscoreapp.scoring;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class TennisScoringEngine {

    // A simple class to hold all the numbers for the current score.
    // We use this so we can easily copy it for the "Undo" feature.
    public static class ScoreData {
        public boolean isBestOf5;
        public int team1Sets;
        public int team2Sets;
        public List<Integer> team1GamesPerSet;
        public List<Integer> team2GamesPerSet;
        public int currentSetIndex;

        public int team1Points; // 0=0, 1=15, 2=30, 3=40, 4=Advantage
        public int team2Points;

        public boolean isTiebreakMode;
        public int team1TiebreakPoints;
        public int team2TiebreakPoints;

        public int servingTeam; // 1 or 2
        public boolean isMatchFinished;
        public int winningTeam; // 1 or 2
        
        public int currentFaults; // Track faults (1 = fault, 2 = double fault)

        public ScoreData() {
            team1GamesPerSet = new ArrayList<>();
            team2GamesPerSet = new ArrayList<>();
            currentFaults = 0;
        }

        // Makes a duplicate copy of the score.
        public ScoreData makeCopy() {
            ScoreData copy = new ScoreData();
            copy.isBestOf5 = this.isBestOf5;
            copy.team1Sets = this.team1Sets;
            copy.team2Sets = this.team2Sets;
            copy.team1GamesPerSet.addAll(this.team1GamesPerSet);
            copy.team2GamesPerSet.addAll(this.team2GamesPerSet);
            copy.currentSetIndex = this.currentSetIndex;
            copy.team1Points = this.team1Points;
            copy.team2Points = this.team2Points;
            copy.isTiebreakMode = this.isTiebreakMode;
            copy.team1TiebreakPoints = this.team1TiebreakPoints;
            copy.team2TiebreakPoints = this.team2TiebreakPoints;
            copy.servingTeam = this.servingTeam;
            copy.isMatchFinished = this.isMatchFinished;
            copy.winningTeam = this.winningTeam;
            copy.currentFaults = this.currentFaults;
            return copy;
        }
    }

    private ScoreData currentScore;
    
    // This list acts like a Stack. Every time a point is scored, we add a copy of the score here.
    private List<ScoreData> undoStack; 

    // Constructor to start a new match
    public TennisScoringEngine(boolean bestOf5, int startingServer) {
        currentScore = new ScoreData();
        currentScore.isBestOf5 = bestOf5;
        currentScore.servingTeam = startingServer;
        currentScore.team1GamesPerSet.add(0); // Start first set with 0 games
        currentScore.team2GamesPerSet.add(0);
        
        undoStack = new ArrayList<>();
    }

    // This is called when a team wins a point
    public void scorePoint(int team) {
        if (currentScore.isMatchFinished) {
            return; // Don't do anything if match is over
        }

        // Save a copy of the score BEFORE changing it. This allows us to Undo later.
        ScoreData backupCopy = currentScore.makeCopy();
        undoStack.add(backupCopy);

        // Reset faults whenever a point is scored
        currentScore.currentFaults = 0;

        if (currentScore.isTiebreakMode) {
            processTiebreakPoint(team);
        } else {
            processNormalPoint(team);
        }
    }
    
    // Records a fault for the serving team
    public void recordFault() {
        if (currentScore.isMatchFinished) return;
        
        // Save state for undo
        undoStack.add(currentScore.makeCopy());
        
        currentScore.currentFaults++;
        
        // Double fault! The receiving team gets a point.
        if (currentScore.currentFaults >= 2) {
            int receivingTeam = 2;
            if (currentScore.servingTeam == 2) {
                receivingTeam = 1;
            }
            // Remove the undo state we just added because scorePoint adds its own
            undoStack.remove(undoStack.size() - 1);
            scorePoint(receivingTeam); // Award point to the other team
        }
    }

    private void processTiebreakPoint(int team) {
        if (team == 1) {
            currentScore.team1TiebreakPoints++;
        } else {
            currentScore.team2TiebreakPoints++;
        }

        // Check if someone won the tiebreak (must reach 7 points and lead by 2)
        boolean team1WinsTiebreak = false;
        boolean team2WinsTiebreak = false;

        if (currentScore.team1TiebreakPoints >= 7 && (currentScore.team1TiebreakPoints - currentScore.team2TiebreakPoints >= 2)) {
            team1WinsTiebreak = true;
        }
        
        if (currentScore.team2TiebreakPoints >= 7 && (currentScore.team2TiebreakPoints - currentScore.team1TiebreakPoints >= 2)) {
            team2WinsTiebreak = true;
        }

        if (team1WinsTiebreak) {
            winGame(1);
        } else if (team2WinsTiebreak) {
            winGame(2);
        } else {
            // In a tiebreak, server changes after the 1st point, then every 2 points.
            int totalPoints = currentScore.team1TiebreakPoints + currentScore.team2TiebreakPoints;
            if (totalPoints % 2 != 0) {
                if (currentScore.servingTeam == 1) {
                    currentScore.servingTeam = 2;
                } else {
                    currentScore.servingTeam = 1;
                }
            }
        }
    }

    private void processNormalPoint(int team) {
        if (team == 1) {
            if (currentScore.team1Points == 3 && currentScore.team2Points == 3) {
                currentScore.team1Points = 4; // Deuce -> Advantage Team 1
            } else if (currentScore.team1Points == 3 && currentScore.team2Points == 4) {
                currentScore.team2Points = 3; // Team 2 loses Advantage -> Back to Deuce
            } else if (currentScore.team1Points == 3 || currentScore.team1Points == 4) {
                winGame(1); // Team 1 wins the game
            } else {
                currentScore.team1Points++; // Normal point (0 -> 15 -> 30 -> 40)
            }
        } else {
            if (currentScore.team2Points == 3 && currentScore.team1Points == 3) {
                currentScore.team2Points = 4; // Deuce -> Advantage Team 2
            } else if (currentScore.team2Points == 3 && currentScore.team1Points == 4) {
                currentScore.team1Points = 3; // Team 1 loses Advantage -> Back to Deuce
            } else if (currentScore.team2Points == 3 || currentScore.team2Points == 4) {
                winGame(2); // Team 2 wins the game
            } else {
                currentScore.team2Points++; // Normal point
            }
        }
    }

    private void winGame(int team) {
        // Reset points to zero for the next game
        currentScore.team1Points = 0;
        currentScore.team2Points = 0;
        currentScore.isTiebreakMode = false;
        currentScore.team1TiebreakPoints = 0;
        currentScore.team2TiebreakPoints = 0;

        // Give a game to the winning team in the current set
        if (team == 1) {
            int currentGames = currentScore.team1GamesPerSet.get(currentScore.currentSetIndex);
            currentScore.team1GamesPerSet.set(currentScore.currentSetIndex, currentGames + 1);
        } else {
            int currentGames = currentScore.team2GamesPerSet.get(currentScore.currentSetIndex);
            currentScore.team2GamesPerSet.set(currentScore.currentSetIndex, currentGames + 1);
        }

        // Change the server for the next game
        if (currentScore.servingTeam == 1) {
            currentScore.servingTeam = 2;
        } else {
            currentScore.servingTeam = 1;
        }

        // Check if the set is over
        int team1Games = currentScore.team1GamesPerSet.get(currentScore.currentSetIndex);
        int team2Games = currentScore.team2GamesPerSet.get(currentScore.currentSetIndex);

        if (team1Games == 6 && team2Games == 6) {
            // FIX: If match is best of 5, do NOT play a tiebreak in the 5th set!
            // Wait, standard tennis rules often use a tiebreak in the 5th set now,
            // but for simplicity/tradition in many tournaments, let's keep tiebreak unless 
            // you specifically want "win by 2 games in final set".
            // Standard is tiebreak at 6-6 in all sets.
            currentScore.isTiebreakMode = true; // Enter tiebreak at 6-6
        } else if ((team1Games == 6 && team2Games <= 4) || team1Games == 7) {
            winSet(1); // Team 1 wins set
        } else if ((team2Games == 6 && team1Games <= 4) || team2Games == 7) {
            winSet(2); // Team 2 wins set
        }
    }

    private void winSet(int team) {
        if (team == 1) {
            currentScore.team1Sets++;
        } else {
            currentScore.team2Sets++;
        }

        // Determine how many sets are needed to win the match
        int setsNeededToWin = 2;
        if (currentScore.isBestOf5) {
            setsNeededToWin = 3;
        }

        if (currentScore.team1Sets == setsNeededToWin) {
            currentScore.isMatchFinished = true;
            currentScore.winningTeam = 1;
        } else if (currentScore.team2Sets == setsNeededToWin) {
            currentScore.isMatchFinished = true;
            currentScore.winningTeam = 2;
        } else {
            // Match is not over, prepare for the next set
            currentScore.currentSetIndex++;
            currentScore.team1GamesPerSet.add(0);
            currentScore.team2GamesPerSet.add(0);
        }
    }

    // Deletes the current point and loads the previous one from the list
    public boolean undoLastPoint() {
        if (undoStack.isEmpty()) {
            return false; // Nothing to undo
        }
        
        // Remove the last item from the list and make it the current score
        int lastIndex = undoStack.size() - 1;
        currentScore = undoStack.remove(lastIndex);
        return true;
    }
    
    public ScoreData getState() {
        return currentScore;
    }

    // Converts our simple numbers into proper Tennis point text
    public String getPointText(int points) {
        if (points == 0) return "0";
        if (points == 1) return "15";
        if (points == 2) return "30";
        if (points == 3) return "40";
        if (points == 4) return "AD";
        return "0";
    }

    // Creates a readable summary of the score, like "6-4, 4-6"
    public String getScoreSummary() {
        String summary = "";
        
        for (int i = 0; i <= currentScore.currentSetIndex; i++) {
            
            // Stop if we go out of bounds
            if (i >= currentScore.team1GamesPerSet.size() || i >= currentScore.team2GamesPerSet.size()) {
                break;
            }
            
            int gamesTeam1 = currentScore.team1GamesPerSet.get(i);
            int gamesTeam2 = currentScore.team2GamesPerSet.get(i);
            
            // Add a comma if it's not the first set
            if (i > 0) {
                 summary = summary + ", ";
            }
            
            summary = summary + gamesTeam1 + "-" + gamesTeam2;
        }
        
        return summary;
    }

    // --- Database Helper Functions ---
    
    // We convert the ScoreData into a text string (JSON) so we can easily save it in SQLite in one column
    public String toJson() {
        try {
            JSONObject obj = new JSONObject();
            obj.put("isBestOf5", currentScore.isBestOf5);
            obj.put("team1Sets", currentScore.team1Sets);
            obj.put("team2Sets", currentScore.team2Sets);
            obj.put("currentSetIndex", currentScore.currentSetIndex);
            obj.put("team1Points", currentScore.team1Points);
            obj.put("team2Points", currentScore.team2Points);
            obj.put("isTiebreakMode", currentScore.isTiebreakMode);
            obj.put("team1TiebreakPoints", currentScore.team1TiebreakPoints);
            obj.put("team2TiebreakPoints", currentScore.team2TiebreakPoints);
            obj.put("servingTeam", currentScore.servingTeam);
            obj.put("isMatchFinished", currentScore.isMatchFinished);
            obj.put("winningTeam", currentScore.winningTeam);
            obj.put("currentFaults", currentScore.currentFaults); // Added fault saving

            JSONArray t1Games = new JSONArray(currentScore.team1GamesPerSet);
            JSONArray t2Games = new JSONArray(currentScore.team2GamesPerSet);
            obj.put("team1GamesPerSet", t1Games);
            obj.put("team2GamesPerSet", t2Games);

            return obj.toString();
        } catch (Exception e) {
            return "{}"; // Return empty object on error
        }
    }

    // Reads the text string (JSON) from SQLite and builds the scoring engine back up
    public static TennisScoringEngine fromJson(String jsonString) {
        TennisScoringEngine engine = new TennisScoringEngine(false, 1);
        try {
            JSONObject obj = new JSONObject(jsonString);
            engine.currentScore.isBestOf5 = obj.getBoolean("isBestOf5");
            engine.currentScore.team1Sets = obj.getInt("team1Sets");
            engine.currentScore.team2Sets = obj.getInt("team2Sets");
            engine.currentScore.currentSetIndex = obj.getInt("currentSetIndex");
            engine.currentScore.team1Points = obj.getInt("team1Points");
            engine.currentScore.team2Points = obj.getInt("team2Points");
            engine.currentScore.isTiebreakMode = obj.getBoolean("isTiebreakMode");
            engine.currentScore.team1TiebreakPoints = obj.getInt("team1TiebreakPoints");
            engine.currentScore.team2TiebreakPoints = obj.getInt("team2TiebreakPoints");
            engine.currentScore.servingTeam = obj.getInt("servingTeam");
            engine.currentScore.isMatchFinished = obj.getBoolean("isMatchFinished");
            engine.currentScore.winningTeam = obj.getInt("winningTeam");
            
            if (obj.has("currentFaults")) {
                engine.currentScore.currentFaults = obj.getInt("currentFaults");
            } else {
                engine.currentScore.currentFaults = 0;
            }

            JSONArray t1Games = obj.getJSONArray("team1GamesPerSet");
            JSONArray t2Games = obj.getJSONArray("team2GamesPerSet");
            
            engine.currentScore.team1GamesPerSet.clear();
            engine.currentScore.team2GamesPerSet.clear();
            
            for (int i = 0; i < t1Games.length(); i++) {
                engine.currentScore.team1GamesPerSet.add(t1Games.getInt(i));
            }
            
            for (int i = 0; i < t2Games.length(); i++) {
                engine.currentScore.team2GamesPerSet.add(t2Games.getInt(i));
            }
        } catch (Exception e) {
            // Ignore error
        }
        return engine;
    }
}

package com.example.tennisscoreapp.models;

/**
 * Represents a Tennis Match.
 * This class stores the overall match metadata. 
 */
public class Match {
    private int id;
    private int accountId; // The ID of the User who recorded the match
    private String matchType; // "Singles" or "Doubles"
    private int bestOfSets; // 3 or 5
    private String status; // "In Progress" or "Completed"
    private long dateMillis;
    private long durationSeconds;
    private int winnerTeam; // 1 or 2 (0 if not completed)
    private String scoreSummary; // E.g., "6-4, 4-6, 7-5"
    private String currentStateJson; // JSON representation of the live scoring engine state (for resume and undo)

    public Match() {
    }

    public Match(int id, int accountId, String matchType, int bestOfSets, String status, 
                 long dateMillis, long durationSeconds, int winnerTeam, 
                 String scoreSummary, String currentStateJson) {
        this.id = id;
        this.accountId = accountId;
        this.matchType = matchType;
        this.bestOfSets = bestOfSets;
        this.status = status;
        this.dateMillis = dateMillis;
        this.durationSeconds = durationSeconds;
        this.winnerTeam = winnerTeam;
        this.scoreSummary = scoreSummary;
        this.currentStateJson = currentStateJson;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getAccountId() { return accountId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }

    public String getMatchType() { return matchType; }
    public void setMatchType(String matchType) { this.matchType = matchType; }

    public int getBestOfSets() { return bestOfSets; }
    public void setBestOfSets(int bestOfSets) { this.bestOfSets = bestOfSets; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getDateMillis() { return dateMillis; }
    public void setDateMillis(long dateMillis) { this.dateMillis = dateMillis; }

    public long getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(long durationSeconds) { this.durationSeconds = durationSeconds; }

    public int getWinnerTeam() { return winnerTeam; }
    public void setWinnerTeam(int winnerTeam) { this.winnerTeam = winnerTeam; }

    public String getScoreSummary() { return scoreSummary; }
    public void setScoreSummary(String scoreSummary) { this.scoreSummary = scoreSummary; }

    public String getCurrentStateJson() { return currentStateJson; }
    public void setCurrentStateJson(String currentStateJson) { this.currentStateJson = currentStateJson; }
}

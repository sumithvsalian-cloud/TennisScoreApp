package com.example.tennisscoreapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.widget.Button;
import android.widget.Chronometer;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.tennisscoreapp.database.DatabaseHelper;
import com.example.tennisscoreapp.models.Match;
import com.example.tennisscoreapp.models.Player;
import com.example.tennisscoreapp.scoring.TennisScoringEngine;

import java.util.List;

public class LiveScoringActivity extends AppCompatActivity {

    private TextView textTeam1Name, textTeam1Sets, textTeam1Points, textServerIcon1;
    private TextView textTeam2Name, textTeam2Sets, textTeam2Points, textServerIcon2;
    private TextView textMatchStatus;
    private TextView textFaultCount;
    private Chronometer chronoMatchTime;
    private Button buttonScoreTeam1, buttonScoreTeam2, buttonUndo, buttonFault;
    private ImageButton buttonEndMatch;

    private DatabaseHelper databaseHelper;
    private Match matchData;
    private TennisScoringEngine scoringEngine;
    private int databaseMatchId;
    
    private String nameOfTeam1, nameOfTeam2;
    private long timerStartMillis;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_live_scoring);

        databaseMatchId = getIntent().getIntExtra("MATCH_ID", -1);
        if (databaseMatchId == -1) {
            Toast.makeText(this, "Error loading match", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        databaseHelper = new DatabaseHelper(this);
        matchData = databaseHelper.getMatchById(databaseMatchId);
        
        if (matchData == null) {
             Toast.makeText(this, "Match not found in DB", Toast.LENGTH_SHORT).show();
             finish();
             return;
        }

        // We stored the score as a JSON string so we could safely put it in the database.
        // Here we read that string to rebuild our scoring calculator.
        scoringEngine = TennisScoringEngine.fromJson(matchData.getCurrentStateJson());
        timerStartMillis = System.currentTimeMillis();

        linkViewsToXml();
        displayTeamNames();
        setupButtons();
        
        // Start the visual timer clock, restoring previous elapsed time
        long previousDurationMillis = matchData.getDurationSeconds() * 1000;
        chronoMatchTime.setBase(SystemClock.elapsedRealtime() - previousDurationMillis);
        if (!scoringEngine.getState().isMatchFinished) {
            chronoMatchTime.start();
        }
        
        refreshScreenScores();
    }

    private void linkViewsToXml() {
        textTeam1Name = findViewById(R.id.tvTeam1Name);
        textTeam1Sets = findViewById(R.id.tvTeam1Sets);
        textTeam1Points = findViewById(R.id.tvTeam1Points);
        textServerIcon1 = findViewById(R.id.tvServerIndicator1);

        textTeam2Name = findViewById(R.id.tvTeam2Name);
        textTeam2Sets = findViewById(R.id.tvTeam2Sets);
        textTeam2Points = findViewById(R.id.tvTeam2Points);
        textServerIcon2 = findViewById(R.id.tvServerIndicator2);

        textMatchStatus = findViewById(R.id.tvMatchStatus);
        textFaultCount = findViewById(R.id.tvFaultCount);
        chronoMatchTime = findViewById(R.id.chronoMatchTime);

        buttonScoreTeam1 = findViewById(R.id.btnScoreTeam1);
        buttonScoreTeam2 = findViewById(R.id.btnScoreTeam2);
        buttonUndo = findViewById(R.id.btnUndo);
        buttonEndMatch = findViewById(R.id.btnEndMatch);
        buttonFault = findViewById(R.id.btnFault); // Fault button
    }

    private void displayTeamNames() {
        List<Player> team1Players = databaseHelper.getPlayersForMatchTeam(databaseMatchId, 1);
        List<Player> team2Players = databaseHelper.getPlayersForMatchTeam(databaseMatchId, 2);

        // Fallback just in case the database failed to load players (prevents app crash!)
        if (team1Players.isEmpty()) team1Players.add(new Player(0, 0, "Player 1", false));
        if (team2Players.isEmpty()) team2Players.add(new Player(0, 0, "Player 2", false));
        
        if (matchData.getMatchType().equals("Doubles")) {
            if (team1Players.size() < 2) team1Players.add(new Player(0, 0, "Player 3", false));
            if (team2Players.size() < 2) team2Players.add(new Player(0, 0, "Player 4", false));
            
            nameOfTeam1 = team1Players.get(0).getName() + " / " + team1Players.get(1).getName();
            nameOfTeam2 = team2Players.get(0).getName() + " / " + team2Players.get(1).getName();
        } else {
            nameOfTeam1 = team1Players.get(0).getName();
            nameOfTeam2 = team2Players.get(0).getName();
        }

        textTeam1Name.setText(nameOfTeam1);
        textTeam2Name.setText(nameOfTeam2);
        
        buttonScoreTeam1.setText(getString(R.string.score_team_button, nameOfTeam1));
        buttonScoreTeam2.setText(getString(R.string.score_team_button, nameOfTeam2));
    }

    private void setupButtons() {
        buttonScoreTeam1.setOnClickListener(v -> handlePointScored(1));
        buttonScoreTeam2.setOnClickListener(v -> handlePointScored(2));
        
        // Handles when the server serves a fault
        buttonFault.setOnClickListener(v -> handleFault());
        
        buttonUndo.setOnClickListener(v -> {
            boolean didUndo = scoringEngine.undoLastPoint();
            if (didUndo) {
                saveDataToDatabase();
                refreshScreenScores();
            } else {
                Toast.makeText(this, "Nothing to undo!", Toast.LENGTH_SHORT).show();
            }
        });
        
        buttonEndMatch.setOnClickListener(v -> showEndMatchPopup());
    }

    // This is triggered whenever someone taps a big green button
    private void handlePointScored(int teamThatScored) {
        // Tell the math engine who scored
        scoringEngine.scorePoint(teamThatScored);
        
        // Save to SQLite
        saveDataToDatabase();
        
        // Change the text on the screen to match the new score
        refreshScreenScores();

        // Check if the match is completely over
        if (scoringEngine.getState().isMatchFinished) {
            showMatchCompletePopup();
        }
    }
    
    // This is triggered when the "Record Fault" button is clicked
    private void handleFault() {
        scoringEngine.recordFault();
        saveDataToDatabase();
        refreshScreenScores();
        
        if (scoringEngine.getState().currentFaults == 0 && !scoringEngine.getState().isMatchFinished) {
            Toast.makeText(this, "Double Fault! Point awarded to receiving team.", Toast.LENGTH_SHORT).show();
        }
        
        if (scoringEngine.getState().isMatchFinished) {
            showMatchCompletePopup();
        }
    }

    // Automatically saves progress to the database so we never lose data
    private void saveDataToDatabase() {
        long secondsElapsed = (System.currentTimeMillis() - timerStartMillis) / 1000;
        long oldDuration = matchData.getDurationSeconds();
        matchData.setDurationSeconds(oldDuration + secondsElapsed);
        
        // Reset the timer for the next point
        timerStartMillis = System.currentTimeMillis();

        // Update the JSON text representing the score
        matchData.setCurrentStateJson(scoringEngine.toJson());
        matchData.setScoreSummary(scoringEngine.getScoreSummary());
        
        if (scoringEngine.getState().isMatchFinished) {
             matchData.setStatus("Completed");
             matchData.setWinnerTeam(scoringEngine.getState().winningTeam);
        }
        
        databaseHelper.updateMatch(matchData);
    }

    // Reads the engine's numbers and updates the text views
    private void refreshScreenScores() {
        TennisScoringEngine.ScoreData currentScore = scoringEngine.getState();

        // Show the tennis ball next to whoever is serving
        if (currentScore.servingTeam == 1) {
            textServerIcon1.setVisibility(View.VISIBLE);
            textServerIcon2.setVisibility(View.INVISIBLE);
        } else {
            textServerIcon1.setVisibility(View.INVISIBLE);
            textServerIcon2.setVisibility(View.VISIBLE);
        }

        // Display the games won in each set like "6  4  0"
        String setsTeam1Text = "";
        String setsTeam2Text = "";
        
        for (int i = 0; i <= currentScore.currentSetIndex; i++) {
            if (i >= currentScore.team1GamesPerSet.size()) break;
            
            setsTeam1Text = setsTeam1Text + currentScore.team1GamesPerSet.get(i) + "   ";
            setsTeam2Text = setsTeam2Text + currentScore.team2GamesPerSet.get(i) + "   ";
        }
        
        textTeam1Sets.setText(setsTeam1Text.trim());
        textTeam2Sets.setText(setsTeam2Text.trim());

        // Update the big score boxes
        if (currentScore.isTiebreakMode) {
            textTeam1Points.setText(String.valueOf(currentScore.team1TiebreakPoints));
            textTeam2Points.setText(String.valueOf(currentScore.team2TiebreakPoints));
            textMatchStatus.setText(R.string.status_tiebreak);
            textMatchStatus.setTextColor(ContextCompat.getColor(this, R.color.error_red));
        } else {
            textTeam1Points.setText(scoringEngine.getPointText(currentScore.team1Points));
            textTeam2Points.setText(scoringEngine.getPointText(currentScore.team2Points));
            textMatchStatus.setText(R.string.status_in_progress);
            textMatchStatus.setTextColor(ContextCompat.getColor(this, R.color.text_main));
        }
        
        // Update the Fault counter
        textFaultCount.setText(String.valueOf(currentScore.currentFaults));
    }

    private void showMatchCompletePopup() {
        buttonScoreTeam1.setEnabled(false);
        buttonScoreTeam2.setEnabled(false);
        buttonFault.setEnabled(false);
        chronoMatchTime.stop();
        
        String winningName = nameOfTeam2;
        if (scoringEngine.getState().winningTeam == 1) {
            winningName = nameOfTeam1;
        }
        
        AlertDialog.Builder popup = new AlertDialog.Builder(this);
        popup.setTitle("Match Complete!");
        popup.setMessage(winningName + " wins the match!\n" + scoringEngine.getScoreSummary());
        popup.setCancelable(false); // Force them to press the button
        
        popup.setPositiveButton("View Summary", (dialog, which) -> {
            Intent goToSummary = new Intent(LiveScoringActivity.this, MatchSummaryActivity.class);
            goToSummary.putExtra("MATCH_ID", databaseMatchId);
            startActivity(goToSummary);
            finish();
        });
        popup.show();
    }
    
    private void showEndMatchPopup() {
        new AlertDialog.Builder(this)
            .setTitle("End Match Early?")
            .setMessage("Are you sure you want to abandon this match? It will not count towards your stats.")
            .setPositiveButton("End Match", (dialog, which) -> {
                matchData.setStatus("Incomplete");
                databaseHelper.updateMatch(matchData);
                finish();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        if (!scoringEngine.getState().isMatchFinished) {
             chronoMatchTime.stop();
             long secondsElapsed = (System.currentTimeMillis() - timerStartMillis) / 1000;
             matchData.setDurationSeconds(matchData.getDurationSeconds() + secondsElapsed);
             databaseHelper.updateMatch(matchData);
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        if (scoringEngine != null && !scoringEngine.getState().isMatchFinished) {
             timerStartMillis = System.currentTimeMillis();
             long previousDurationMillis = matchData.getDurationSeconds() * 1000;
             chronoMatchTime.setBase(SystemClock.elapsedRealtime() - previousDurationMillis);
             chronoMatchTime.start();
        }
    }
}

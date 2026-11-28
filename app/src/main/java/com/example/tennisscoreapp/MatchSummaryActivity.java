package com.example.tennisscoreapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.tennisscoreapp.database.DatabaseHelper;
import com.example.tennisscoreapp.models.Match;
import com.example.tennisscoreapp.models.Player;

import java.util.List;

public class MatchSummaryActivity extends AppCompatActivity {

    private TextView textMatchup, textWinner, textScore, textDuration;
    private Button buttonBackToHome, buttonDeleteMatch;
    private ImageButton buttonBack;
    private DatabaseHelper databaseHelper;
    private int matchIdFromDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_match_summary);

        databaseHelper = new DatabaseHelper(this);

        linkViewsToXml();

        matchIdFromDatabase = getIntent().getIntExtra("MATCH_ID", -1);
        if (matchIdFromDatabase == -1) {
            Toast.makeText(this, "Error loading match summary", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        displayMatchData(matchIdFromDatabase);
        setupButtons();
    }

    private void linkViewsToXml() {
        textMatchup = findViewById(R.id.tvSummaryMatchup);
        textWinner = findViewById(R.id.tvSummaryWinner);
        textScore = findViewById(R.id.tvSummaryScore);
        textDuration = findViewById(R.id.tvSummaryDuration);
        buttonBackToHome = findViewById(R.id.btnBackToHome);
        buttonDeleteMatch = findViewById(R.id.btnDeleteMatch);
        buttonBack = findViewById(R.id.btnBack);
    }

    private void setupButtons() {
        buttonBack.setOnClickListener(v -> {
            Intent goToHome = new Intent(MatchSummaryActivity.this, MainActivity.class);
            goToHome.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(goToHome);
            finish();
        });

        buttonBackToHome.setOnClickListener(v -> {
            Intent goToHome = new Intent(MatchSummaryActivity.this, MainActivity.class);
            goToHome.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(goToHome);
            finish();
        });
        
        buttonDeleteMatch.setOnClickListener(v -> showDeleteWarningPopup());
    }

    // Fetches the match from SQLite and writes the details to the screen
    private void displayMatchData(int matchId) {
        Match currentMatch = databaseHelper.getMatchById(matchId);
        if (currentMatch == null) {
            return;
        }

        List<Player> playersTeam1 = databaseHelper.getPlayersForMatchTeam(matchId, 1);
        List<Player> playersTeam2 = databaseHelper.getPlayersForMatchTeam(matchId, 2);
        
        String nameOfTeam1 = buildTeamNameString(playersTeam1);
        String nameOfTeam2 = buildTeamNameString(playersTeam2);
        
        textMatchup.setText(getString(R.string.matchup_format, nameOfTeam1, nameOfTeam2));

        String winningTeamName = "Draw / Incomplete";
        if (currentMatch.getWinnerTeam() == 1) {
            winningTeamName = nameOfTeam1;
        } else if (currentMatch.getWinnerTeam() == 2) {
            winningTeamName = nameOfTeam2;
        }

        textWinner.setText(winningTeamName);
        textScore.setText(currentMatch.getScoreSummary());

        // Calculate hours and minutes from total seconds
        long totalSeconds = currentMatch.getDurationSeconds();
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        
        String timeString;
        if (hours > 0) {
            timeString = hours + "h " + minutes + "m";
        } else {
            timeString = minutes + "m";
        }
        textDuration.setText(timeString);
    }
    
    private void showDeleteWarningPopup() {
        AlertDialog.Builder popup = new AlertDialog.Builder(this);
        popup.setTitle("Delete Match");
        popup.setMessage("Are you sure you want to permanently delete this match? It will be removed from all statistics.");
        
        popup.setPositiveButton("Delete", (dialog, which) -> {
            databaseHelper.deleteMatch(matchIdFromDatabase);
            Toast.makeText(this, "Match deleted", Toast.LENGTH_SHORT).show();
            
            Intent goToHome = new Intent(MatchSummaryActivity.this, MainActivity.class);
            goToHome.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(goToHome);
            finish();
        });
        
        popup.setNegativeButton("Cancel", null);
        popup.show();
    }
    
    // Combines names for doubles, or just returns the name for singles
    private String buildTeamNameString(List<Player> teamPlayers) {
        if (teamPlayers.isEmpty()) {
            return "Unknown";
        }
        
        if (teamPlayers.size() == 2) {
            String player1 = teamPlayers.get(0).getName();
            String player2 = teamPlayers.get(1).getName();
            return player1 + " & " + player2;
        }
        
        return teamPlayers.get(0).getName();
    }
}

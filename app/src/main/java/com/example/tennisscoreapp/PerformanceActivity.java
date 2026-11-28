package com.example.tennisscoreapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tennisscoreapp.database.DatabaseHelper;
import com.example.tennisscoreapp.models.Match;
import com.example.tennisscoreapp.models.Player;
import com.example.tennisscoreapp.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class PerformanceActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    private TextView tvPerfTotalMatches, tvPerfWins, tvPerfLosses, tvPerfForm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_performance);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        bottomNav = findViewById(R.id.bottom_navigation);
        tvPerfTotalMatches = findViewById(R.id.tvPerfTotalMatches);
        tvPerfWins = findViewById(R.id.tvPerfWins);
        tvPerfLosses = findViewById(R.id.tvPerfLosses);
        tvPerfForm = findViewById(R.id.tvPerfForm);

        setupBottomNav();
        loadPerformanceData();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_performance);
        }
    }

    // Handles switching between screens using the bottom navigation bar
    private void setupBottomNav() {
        bottomNav.setSelectedItemId(R.id.nav_performance);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(PerformanceActivity.this, MainActivity.class));
                overridePendingTransition(0, 0); // No animation
                finish();
                return true;
            } else if (id == R.id.nav_history) {
                startActivity(new Intent(PerformanceActivity.this, HistoryActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (id == R.id.nav_performance) {
                return true; // Already here
            } else if (id == R.id.nav_settings) {
                startActivity(new Intent(PerformanceActivity.this, SettingsActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            }
            return false;
        });
    }

    // Calculates deep analytics from raw SQLite match records
    private void loadPerformanceData() {
        Player me = dbHelper.getPrimaryPlayerForAccount(sessionManager.getUserId());
        if (me == null) return;

        List<Match> matches = dbHelper.getCompletedMatchesForPlayer(me.getId());
        
        int played = matches.size();
        int won = 0;
        int lost = 0;
        
        StringBuilder formBuilder = new StringBuilder();

        // Tracker for recent form (limit to 5)
        int formCount = Math.min(5, matches.size());
        
        for (int i = 0; i < played; i++) {
            Match m = matches.get(i);
            
            // Check if user was Team 1 or Team 2
            int myTeam = dbHelper.getPlayerTeamInMatch(m.getId(), me.getId());
            boolean isWin = (m.getWinnerTeam() == myTeam);
            
            if (isWin) {
                won++;
                if (i < formCount) formBuilder.append("W ");
            } else {
                lost++;
                if (i < formCount) formBuilder.append("L ");
            }
        }
        
        // Update UI Text Views
        tvPerfTotalMatches.setText(String.valueOf(played));
        tvPerfWins.setText(String.valueOf(won));
        tvPerfLosses.setText(String.valueOf(lost));
        
        if (played == 0) {
            tvPerfForm.setText("-"); // Empty state
        } else {
            tvPerfForm.setText(formBuilder.toString().trim());
        }
    }
}

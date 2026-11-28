package com.example.tennisscoreapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tennisscoreapp.database.DatabaseHelper;
import com.example.tennisscoreapp.models.Match;
import com.example.tennisscoreapp.models.Player;
import com.example.tennisscoreapp.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private DatabaseHelper databaseHelper;
    private TextView textWelcome, textMatchesPlayed, textMatchesWon, textWinRate, textEmptyState;
    private Button buttonStartMatch;
    private BottomNavigationView bottomNavigation;
    
    private RecyclerView recyclerRecentMatches;
    private RecentMatchesAdapter recentMatchesAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            Intent goToLogin = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(goToLogin);
            finish();
            return;
        }

        setContentView(R.layout.activity_main);
        
        databaseHelper = new DatabaseHelper(this);
        databaseHelper.seedGlobalDummyData();

        linkViewsToXml();

        String welcomeMessage = "Hello, " + sessionManager.getUserName() + "!";
        textWelcome.setText(welcomeMessage);

        buttonStartMatch.setOnClickListener(v -> {
            Intent goToNewMatch = new Intent(MainActivity.this, NewMatchActivity.class);
            startActivity(goToNewMatch);
        });
        
        setupBottomNavigationBar();
        calculateAndShowDashboardData();
    }

    private void linkViewsToXml() {
        textWelcome = findViewById(R.id.tvWelcome);
        textMatchesPlayed = findViewById(R.id.tvMatchesPlayed);
        textMatchesWon = findViewById(R.id.tvMatchesWon);
        textWinRate = findViewById(R.id.tvWinRate);
        textEmptyState = findViewById(R.id.tvEmptyState);
        buttonStartMatch = findViewById(R.id.btnStartMatch);
        bottomNavigation = findViewById(R.id.bottom_navigation);
        
        recyclerRecentMatches = findViewById(R.id.rvRecentMatches);
        recyclerRecentMatches.setLayoutManager(new LinearLayoutManager(this));
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(R.id.nav_home);
        }
        calculateAndShowDashboardData();
    }

    // Handles clicking the icons at the bottom of the screen
    private void setupBottomNavigationBar() {
        bottomNavigation.setSelectedItemId(R.id.nav_home);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int selectedId = item.getItemId();
            
            if (selectedId == R.id.nav_home) {
                return true; 
            } else if (selectedId == R.id.nav_history) {
                Intent goToHistory = new Intent(MainActivity.this, HistoryActivity.class);
                startActivity(goToHistory);
                overridePendingTransition(0, 0); 
                finish();
                return true;
            } else if (selectedId == R.id.nav_performance) {
                Intent goToPerformance = new Intent(MainActivity.this, PerformanceActivity.class);
                startActivity(goToPerformance);
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (selectedId == R.id.nav_settings) {
                Intent goToSettings = new Intent(MainActivity.this, SettingsActivity.class);
                startActivity(goToSettings);
                overridePendingTransition(0, 0);
                finish();
                return true;
            }
            return false;
        });
    }

    // Pulls numbers from the database to fill the boxes at the top of the screen
    private void calculateAndShowDashboardData() {
        Player loggedInPlayer = databaseHelper.getPrimaryPlayerForAccount(sessionManager.getUserId());
        if (loggedInPlayer == null) return;

        // Calculate my personal stats
        List<Match> myCompletedMatches = databaseHelper.getCompletedMatchesForPlayer(loggedInPlayer.getId());
        int totalPlayed = myCompletedMatches.size();
        int totalWon = 0;
        
        for (int i = 0; i < myCompletedMatches.size(); i++) {
            Match currentMatch = myCompletedMatches.get(i);
            int whichTeamWasI = databaseHelper.getPlayerTeamInMatch(currentMatch.getId(), loggedInPlayer.getId());
            
            if (currentMatch.getWinnerTeam() == whichTeamWasI) {
                totalWon++;
            }
        }
        
        int winPercentage = 0;
        if (totalPlayed > 0) {
            winPercentage = (totalWon * 100) / totalPlayed;
        }
        
        textMatchesPlayed.setText(String.valueOf(totalPlayed));
        textMatchesWon.setText(String.valueOf(totalWon));
        textWinRate.setText(winPercentage + "%");

        // Load the list of all matches played by anyone
        List<Match> globalRecentMatches = databaseHelper.getAllCompletedMatches(10); 
        
        if (globalRecentMatches.isEmpty()) {
            textEmptyState.setVisibility(View.VISIBLE);
            recyclerRecentMatches.setVisibility(View.GONE);
        } else {
            textEmptyState.setVisibility(View.GONE);
            recyclerRecentMatches.setVisibility(View.VISIBLE);
            
            recentMatchesAdapter = new RecentMatchesAdapter(this, globalRecentMatches);
            recyclerRecentMatches.setAdapter(recentMatchesAdapter);
        }
    }
}

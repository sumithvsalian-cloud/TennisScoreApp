package com.example.tennisscoreapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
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

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView rvHistory;
    private TextView tvHistoryEmpty;
    private BottomNavigationView bottomNav;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private MatchHistoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        rvHistory = findViewById(R.id.rvHistory);
        tvHistoryEmpty = findViewById(R.id.tvHistoryEmpty);
        bottomNav = findViewById(R.id.bottom_navigation);

        // Required setting for RecyclerView to layout items in a vertical list
        rvHistory.setLayoutManager(new LinearLayoutManager(this));

        setupBottomNav();
        loadHistory();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_history);
        }
    }

    // Handles switching between screens using the bottom navigation bar
    private void setupBottomNav() {
        bottomNav.setSelectedItemId(R.id.nav_history);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(HistoryActivity.this, MainActivity.class));
                overridePendingTransition(0, 0); // No animation
                finish();
                return true;
            } else if (id == R.id.nav_performance) {
                startActivity(new Intent(HistoryActivity.this, PerformanceActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (id == R.id.nav_history) {
                return true; // Already here
            } else if (id == R.id.nav_settings) {
                startActivity(new Intent(HistoryActivity.this, SettingsActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            }
            return false;
        });
    }

    // Fetches history and binds it to the RecyclerView Adapter
    private void loadHistory() {
        Player me = dbHelper.getPrimaryPlayerForAccount(sessionManager.getUserId());
        if (me == null) return;

        // Fetch completed matches from SQLite
        List<Match> matches = dbHelper.getCompletedMatchesForPlayer(me.getId());
        
        if (matches.isEmpty()) {
            tvHistoryEmpty.setVisibility(View.VISIBLE);
            rvHistory.setVisibility(View.GONE);
        } else {
            tvHistoryEmpty.setVisibility(View.GONE);
            rvHistory.setVisibility(View.VISIBLE);
            
            // Connect data to UI list using the Adapter pattern
            adapter = new MatchHistoryAdapter(this, matches, me.getId());
            rvHistory.setAdapter(adapter);
        }
    }
}

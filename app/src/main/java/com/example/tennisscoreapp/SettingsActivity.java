package com.example.tennisscoreapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.tennisscoreapp.database.DatabaseHelper;
import com.example.tennisscoreapp.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class SettingsActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private SessionManager sessionManager;
    private DatabaseHelper dbHelper;

    private TextView tvSettingsName, tvSettingsEmail;
    private Button btnSettingsLogout, btnClearData;
    private RadioGroup rgTheme;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        sessionManager = new SessionManager(this);
        dbHelper = new DatabaseHelper(this);

        tvSettingsName = findViewById(R.id.tvSettingsName);
        tvSettingsEmail = findViewById(R.id.tvSettingsEmail);
        btnSettingsLogout = findViewById(R.id.btnSettingsLogout);
        btnClearData = findViewById(R.id.btnClearData);
        rgTheme = findViewById(R.id.rgTheme);
        bottomNav = findViewById(R.id.bottom_navigation);

        tvSettingsName.setText(sessionManager.getUserName());
        tvSettingsEmail.setText(sessionManager.getUserEmail());

        btnSettingsLogout.setOnClickListener(v -> {
            sessionManager.logoutUser();
            Intent intent = new Intent(SettingsActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
        
        btnClearData.setOnClickListener(v -> showClearDataConfirmation());

        int currentTheme = sessionManager.getThemePref();
        if (currentTheme == 1) {
            rgTheme.check(R.id.rbThemeLight);
        } else if (currentTheme == 2) {
            rgTheme.check(R.id.rbThemeDark);
        } else {
            rgTheme.check(R.id.rbThemeSystem);
        }

        rgTheme.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbThemeLight) {
                sessionManager.setThemePref(1);
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            } else if (checkedId == R.id.rbThemeDark) {
                sessionManager.setThemePref(2);
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                sessionManager.setThemePref(0);
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
            }
        });

        setupBottomNav();
    }
    
    private void showClearDataConfirmation() {
        new AlertDialog.Builder(this)
            .setTitle("Clear Match History")
            .setMessage("Are you sure you want to permanently delete ALL your matches? Your account and player profiles will remain untouched.")
            .setPositiveButton("Clear Matches", (dialog, which) -> {
                dbHelper.clearUserMatches(sessionManager.getUserId());
                Toast.makeText(this, "Match history cleared!", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_settings);
        }
    }

    private void setupBottomNav() {
        bottomNav.setSelectedItemId(R.id.nav_settings);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(SettingsActivity.this, MainActivity.class));
                overridePendingTransition(0, 0); 
                finish();
                return true;
            } else if (id == R.id.nav_history) {
                startActivity(new Intent(SettingsActivity.this, HistoryActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (id == R.id.nav_performance) {
                startActivity(new Intent(SettingsActivity.this, PerformanceActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (id == R.id.nav_settings) {
                return true; 
            }
            return false;
        });
    }
}

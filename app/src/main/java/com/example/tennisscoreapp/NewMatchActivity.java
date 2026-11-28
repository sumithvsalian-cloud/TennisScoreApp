package com.example.tennisscoreapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.tennisscoreapp.database.DatabaseHelper;
import com.example.tennisscoreapp.models.Match;
import com.example.tennisscoreapp.models.Player;
import com.example.tennisscoreapp.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class NewMatchActivity extends AppCompatActivity {

    private RadioGroup rgMatchType, rgBestOf, rgStartingServer;
    private Spinner spT1P1, spT1P2, spT2P1, spT2P2;
    private Button btnStartMatch;
    private ImageButton btnAddPlayerIcon, btnBack;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private List<Player> availablePlayers;
    private int currentAccountId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_match);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        currentAccountId = sessionManager.getUserId();

        linkViewsToXml();
        setupSpinners();
        setupListeners();
    }

    private void linkViewsToXml() {
        rgMatchType = findViewById(R.id.rgMatchType);
        rgBestOf = findViewById(R.id.rgBestOf);
        rgStartingServer = findViewById(R.id.rgStartingServer);
        
        spT1P1 = findViewById(R.id.spT1P1);
        spT1P2 = findViewById(R.id.spT1P2);
        spT2P1 = findViewById(R.id.spT2P1);
        spT2P2 = findViewById(R.id.spT2P2);
        
        btnStartMatch = findViewById(R.id.btnStartMatchFinal);
        btnAddPlayerIcon = findViewById(R.id.btnAddPlayerIcon);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupSpinners() {
        int oldT1P1 = spT1P1.getSelectedItemPosition();
        int oldT1P2 = spT1P2.getSelectedItemPosition();
        int oldT2P1 = spT2P1.getSelectedItemPosition();
        int oldT2P2 = spT2P2.getSelectedItemPosition();

        // Fetch ALL players from the database so you can play against anyone registered!
        availablePlayers = databaseHelper.getAllPlayers();
        List<String> playerNames = new ArrayList<>();
        
        // Add a placeholder to force manual selection
        playerNames.add("-- Select Player --");
        
        for (Player p : availablePlayers) {
            playerNames.add(p.getName());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, playerNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spT1P1.setAdapter(adapter);
        spT1P2.setAdapter(adapter);
        spT2P1.setAdapter(adapter);
        spT2P2.setAdapter(adapter);
        
        // Restore previous selection if adding a new player, otherwise defaults to "-- Select Player --"
        if (oldT1P1 > 0 && oldT1P1 < playerNames.size()) spT1P1.setSelection(oldT1P1);
        if (oldT1P2 > 0 && oldT1P2 < playerNames.size()) spT1P2.setSelection(oldT1P2);
        if (oldT2P1 > 0 && oldT2P1 < playerNames.size()) spT2P1.setSelection(oldT2P1);
        if (oldT2P2 > 0 && oldT2P2 < playerNames.size()) spT2P2.setSelection(oldT2P2);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        rgMatchType.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbDoubles) {
                spT1P2.setVisibility(View.VISIBLE);
                spT2P2.setVisibility(View.VISIBLE);
            } else {
                spT1P2.setVisibility(View.GONE);
                spT2P2.setVisibility(View.GONE);
            }
        });

        btnAddPlayerIcon.setOnClickListener(v -> showAddPlayerDialog());
        btnStartMatch.setOnClickListener(v -> startMatch());
    }

    private void showAddPlayerDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add New Player");

        final EditText inputName = new EditText(this);
        inputName.setHint("Player Name");
        builder.setView(inputName);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String name = inputName.getText().toString().trim();
            if (!name.isEmpty()) {
                // Assign to current account, not owner
                long newId = databaseHelper.addPlayer(new Player(0, currentAccountId, name, false));
                if (newId != -1) {
                    Toast.makeText(this, "Player Added", Toast.LENGTH_SHORT).show();
                    setupSpinners();
                } else {
                     Toast.makeText(this, "Player already exists or error", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void startMatch() {
        boolean isDoubles = (rgMatchType.getCheckedRadioButtonId() == R.id.rbDoubles);
        boolean isBestOf5 = (rgBestOf.getCheckedRadioButtonId() == R.id.rbBestOf5);
        int startingServer = (rgStartingServer.getCheckedRadioButtonId() == R.id.rbServerT1) ? 1 : 2;
        int bestOfNum = isBestOf5 ? 5 : 3;

        String matchTypeString = "Singles";
        if (isDoubles) {
             matchTypeString = "Doubles";
        }

        int t1p1Pos = spT1P1.getSelectedItemPosition();
        int t2p1Pos = spT2P1.getSelectedItemPosition();

        if (t1p1Pos == 0 || t2p1Pos == 0) {
             Toast.makeText(this, "Please select players for both teams.", Toast.LENGTH_SHORT).show();
             return;
        }

        // Subtract 1 because index 0 is our "-- Select Player --" placeholder
        Player t1p1 = availablePlayers.get(t1p1Pos - 1);
        Player t2p1 = availablePlayers.get(t2p1Pos - 1);
        Player t1p2 = null;
        Player t2p2 = null;

        if (isDoubles) {
            int t1p2Pos = spT1P2.getSelectedItemPosition();
            int t2p2Pos = spT2P2.getSelectedItemPosition();
            
            if (t1p2Pos == 0 || t2p2Pos == 0) {
                Toast.makeText(this, "Please select all 4 players.", Toast.LENGTH_SHORT).show();
                return;
            }
            
            t1p2 = availablePlayers.get(t1p2Pos - 1);
            t2p2 = availablePlayers.get(t2p2Pos - 1);

            if (t1p1.getId() == t2p1.getId() || t1p1.getId() == t1p2.getId() || t1p1.getId() == t2p2.getId() ||
                t2p1.getId() == t1p2.getId() || t2p1.getId() == t2p2.getId() || 
                t1p2.getId() == t2p2.getId()) {
                
                Toast.makeText(this, "All 4 players must be unique for a Doubles match.", Toast.LENGTH_LONG).show();
                return;
            }
        } else {
            if (t1p1.getId() == t2p1.getId()) {
                 Toast.makeText(this, "Please choose a different opponent! (Or add a new player)", Toast.LENGTH_LONG).show();
                 return;
            }
        }

        String initialState = "{\"isBestOf5\":" + isBestOf5 + ",\"team1Sets\":0,\"team2Sets\":0,\"team1GamesPerSet\":[0],\"team2GamesPerSet\":[0],\"currentSetIndex\":0,\"team1Points\":0,\"team2Points\":0,\"isTiebreakMode\":false,\"team1TiebreakPoints\":0,\"team2TiebreakPoints\":0,\"servingTeam\":" + startingServer + ",\"isMatchFinished\":false,\"winningTeam\":0,\"currentFaults\":0}";

        Match newMatch = new Match(0, currentAccountId, matchTypeString, bestOfNum, "Incomplete", System.currentTimeMillis(), 0, 0, "0-0", initialState);
        
        long matchId = databaseHelper.addMatch(newMatch);

        if (matchId != -1) {
             databaseHelper.addPlayerToMatch((int) matchId, t1p1.getId(), 1);
             databaseHelper.addPlayerToMatch((int) matchId, t2p1.getId(), 2);
             
             if (isDoubles) {
                  databaseHelper.addPlayerToMatch((int) matchId, t1p2.getId(), 1);
                  databaseHelper.addPlayerToMatch((int) matchId, t2p2.getId(), 2);
             }

             Intent intent = new Intent(NewMatchActivity.this, LiveScoringActivity.class);
             intent.putExtra("MATCH_ID", (int) matchId);
             startActivity(intent);
             finish();
        } else {
             Toast.makeText(this, "Failed to create match in database", Toast.LENGTH_SHORT).show();
        }
    }
}

package com.example.tennisscoreapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.tennisscoreapp.models.Match;
import com.example.tennisscoreapp.models.Player;
import com.example.tennisscoreapp.models.User;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "TennisScoreDB";
    private static final int DATABASE_VERSION = 2;

    // Users Table
    private static final String tableUsers = "users";
    private static final String userId = "id";
    private static final String userName = "full_name";
    private static final String userEmail = "email";
    private static final String userPass = "password_hash";

    // Players Table
    private static final String tablePlayers = "players";
    public static final String playerId = "id";
    private static final String playerAccId = "account_id";
    private static final String playerName = "name";
    private static final String playerOwner = "is_owner";

    // Matches Table
    private static final String tableMatches = "matches";
    private static final String matchId = "id";
    private static final String matchAccId = "account_id";
    private static final String matchType = "match_type";
    private static final String matchSets = "best_of_sets";
    private static final String matchStatus = "status";
    private static final String matchDate = "date_millis";
    private static final String matchTime = "duration_seconds";
    private static final String matchWinner = "winner_team";
    private static final String matchScore = "score_summary";
    private static final String matchData = "current_state_json";

    // Match Players Join Table
    private static final String tableMatchPlayers = "match_players";
    private static final String mpMatchId = "match_id";
    private static final String mpPlayerId = "player_id";
    private static final String mpTeamNum = "team_number";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String queryUsers = "CREATE TABLE " + tableUsers + "("
                + userId + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + userName + " TEXT,"
                + userEmail + " TEXT UNIQUE,"
                + userPass + " TEXT" + ")";
        db.execSQL(queryUsers);

        String queryPlayers = "CREATE TABLE " + tablePlayers + "("
                + playerId + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + playerAccId + " INTEGER,"
                + playerName + " TEXT,"
                + playerOwner + " INTEGER DEFAULT 0,"
                + "FOREIGN KEY(" + playerAccId + ") REFERENCES " + tableUsers + "(" + userId + "))";
        db.execSQL(queryPlayers);

        String queryMatches = "CREATE TABLE " + tableMatches + "("
                + matchId + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + matchAccId + " INTEGER,"
                + matchType + " TEXT,"
                + matchSets + " INTEGER,"
                + matchStatus + " TEXT,"
                + matchDate + " INTEGER,"
                + matchTime + " INTEGER,"
                + matchWinner + " INTEGER,"
                + matchScore + " TEXT,"
                + matchData + " TEXT,"
                + "FOREIGN KEY(" + matchAccId + ") REFERENCES " + tableUsers + "(" + userId + "))";
        db.execSQL(queryMatches);

        String queryMatchPlayers = "CREATE TABLE " + tableMatchPlayers + "("
                + mpMatchId + " INTEGER,"
                + mpPlayerId + " INTEGER,"
                + mpTeamNum + " INTEGER,"
                + "PRIMARY KEY (" + mpMatchId + ", " + mpPlayerId + "),"
                + "FOREIGN KEY(" + mpMatchId + ") REFERENCES " + tableMatches + "(" + matchId + "),"
                + "FOREIGN KEY(" + mpPlayerId + ") REFERENCES " + tablePlayers + "(" + playerId + "))";
        db.execSQL(queryMatchPlayers);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            String queryPlayers = "CREATE TABLE IF NOT EXISTS " + tablePlayers + "("
                    + playerId + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + playerAccId + " INTEGER,"
                    + playerName + " TEXT,"
                    + playerOwner + " INTEGER DEFAULT 0,"
                    + "FOREIGN KEY(" + playerAccId + ") REFERENCES " + tableUsers + "(" + userId + "))";
            db.execSQL(queryPlayers);

            String queryMatches = "CREATE TABLE IF NOT EXISTS " + tableMatches + "("
                    + matchId + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + matchAccId + " INTEGER,"
                    + matchType + " TEXT,"
                    + matchSets + " INTEGER,"
                    + matchStatus + " TEXT,"
                    + matchDate + " INTEGER,"
                    + matchTime + " INTEGER,"
                    + matchWinner + " INTEGER,"
                    + matchScore + " TEXT,"
                    + matchData + " TEXT,"
                    + "FOREIGN KEY(" + matchAccId + ") REFERENCES " + tableUsers + "(" + userId + "))";
            db.execSQL(queryMatches);

            String queryMatchPlayers = "CREATE TABLE IF NOT EXISTS " + tableMatchPlayers + "("
                    + mpMatchId + " INTEGER,"
                    + mpPlayerId + " INTEGER,"
                    + mpTeamNum + " INTEGER,"
                    + "PRIMARY KEY (" + mpMatchId + ", " + mpPlayerId + "),"
                    + "FOREIGN KEY(" + mpMatchId + ") REFERENCES " + tableMatches + "(" + matchId + "),"
                    + "FOREIGN KEY(" + mpPlayerId + ") REFERENCES " + tablePlayers + "(" + playerId + "))";
            db.execSQL(queryMatchPlayers);

            Cursor cursor = db.rawQuery("SELECT " + userId + ", " + userName + " FROM " + tableUsers, null);
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    int existingId = cursor.getInt(0);
                    String existingName = cursor.getString(1);

                    ContentValues values = new ContentValues();
                    values.put(playerAccId, existingId);
                    values.put(playerName, existingName);
                    values.put(playerOwner, 1);
                    db.insert(tablePlayers, null, values);
                }
                cursor.close();
            }
        }
    }

    public boolean registerUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(userName, user.getFullName());
        values.put(userEmail, user.getEmail());
        values.put(userPass, user.getPasswordHash());
        
        long newUserId = db.insert(tableUsers, null, values);
        
        if (newUserId != -1) {
            ContentValues playerValues = new ContentValues();
            playerValues.put(playerAccId, newUserId);
            playerValues.put(playerName, user.getFullName());
            playerValues.put(playerOwner, 1);
            db.insert(tablePlayers, null, playerValues);
        }
        db.close();
        return newUserId != -1;
    }

    public User loginUser(String emailInput, String passwordInput) {
        SQLiteDatabase db = this.getReadableDatabase();
        User user = null;
        Cursor cursor = db.rawQuery("SELECT * FROM " + tableUsers + " WHERE " + userEmail + "=? AND " + userPass + "=?", new String[]{emailInput, passwordInput});
        if (cursor != null && cursor.moveToFirst()) {
            user = new User(
                cursor.getInt(cursor.getColumnIndexOrThrow(userId)),
                cursor.getString(cursor.getColumnIndexOrThrow(userName)),
                cursor.getString(cursor.getColumnIndexOrThrow(userEmail)),
                cursor.getString(cursor.getColumnIndexOrThrow(userPass))
            );
            cursor.close();
        }
        db.close();
        return user;
    }

    public boolean checkEmailExists(String emailInput) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT 1 FROM " + tableUsers + " WHERE " + userEmail + "=?", new String[]{emailInput});
        boolean exists = false;
        if (cursor != null) {
             if (cursor.getCount() > 0) {
                 exists = true;
             }
             cursor.close();
        }
        db.close();
        return exists;
    }

    public List<Player> getPlayersForAccount(int currentAccId) {
        List<Player> playerList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + tablePlayers + " WHERE " + playerAccId + "=?", new String[]{String.valueOf(currentAccId)});
        if (cursor != null) {
            while (cursor.moveToNext()) {
                Player player = new Player(
                        cursor.getInt(cursor.getColumnIndexOrThrow(playerId)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(playerAccId)),
                        cursor.getString(cursor.getColumnIndexOrThrow(playerName)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(playerOwner)) == 1
                );
                playerList.add(player);
            }
            cursor.close();
        }
        db.close();
        return playerList;
    }

    public List<Player> getAllPlayers() {
        List<Player> playerList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + tablePlayers, null);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                Player player = new Player(
                        cursor.getInt(cursor.getColumnIndexOrThrow(playerId)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(playerAccId)),
                        cursor.getString(cursor.getColumnIndexOrThrow(playerName)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(playerOwner)) == 1
                );
                playerList.add(player);
            }
            cursor.close();
        }
        db.close();
        return playerList;
    }

    public Player getPlayerById(int queryPlayerId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + tablePlayers + " WHERE " + playerId + "=?", new String[]{String.valueOf(queryPlayerId)});
        Player player = null;
        if (cursor != null && cursor.moveToFirst()) {
            player = new Player(
                    cursor.getInt(cursor.getColumnIndexOrThrow(playerId)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(playerAccId)),
                    cursor.getString(cursor.getColumnIndexOrThrow(playerName)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(playerOwner)) == 1
            );
            cursor.close();
        }
        db.close();
        return player;
    }

    public long addPlayer(Player player) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(playerAccId, player.getAccountId());
        values.put(playerName, player.getName());
        values.put(playerOwner, player.isOwner() ? 1 : 0);
        long newId = db.insert(tablePlayers, null, values);
        db.close();
        return newId;
    }

    public long addMatch(Match match) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(matchAccId, match.getAccountId());
        values.put(matchType, match.getMatchType());
        values.put(matchSets, match.getBestOfSets());
        values.put(matchStatus, match.getStatus());
        values.put(matchDate, match.getDateMillis());
        values.put(matchTime, match.getDurationSeconds());
        values.put(matchWinner, match.getWinnerTeam());
        values.put(matchScore, match.getScoreSummary());
        values.put(matchData, match.getCurrentStateJson());
        
        long newMatchId = db.insert(tableMatches, null, values);
        db.close();
        return newMatchId;
    }
    
    public void addPlayerToMatch(int queryMatchId, int queryPlayerId, int teamNumber) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(mpMatchId, queryMatchId);
        values.put(mpPlayerId, queryPlayerId);
        values.put(mpTeamNum, teamNumber);
        db.insert(tableMatchPlayers, null, values);
        db.close();
    }

    public void updateMatch(Match match) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(matchStatus, match.getStatus());
        values.put(matchTime, match.getDurationSeconds());
        values.put(matchWinner, match.getWinnerTeam());
        values.put(matchScore, match.getScoreSummary());
        values.put(matchData, match.getCurrentStateJson());
        db.update(tableMatches, values, matchId + "=?", new String[]{String.valueOf(match.getId())});
        db.close();
    }

    public void deleteMatch(int matchIdToDelete) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(tableMatchPlayers, mpMatchId + "=?", new String[]{String.valueOf(matchIdToDelete)});
        db.delete(tableMatches, matchId + "=?", new String[]{String.valueOf(matchIdToDelete)});
        db.close();
    }

    public void clearUserMatches(int accountId) {
        SQLiteDatabase db = this.getWritableDatabase();
        String deleteQuery = "DELETE FROM " + tableMatchPlayers + 
            " WHERE " + mpMatchId + " IN (SELECT " + matchId + " FROM " + tableMatches + " WHERE " + matchAccId + "=?)";
        db.execSQL(deleteQuery, new Object[]{accountId});
        db.delete(tableMatches, matchAccId + "=?", new String[]{String.valueOf(accountId)});
        db.close();
    }

    public Match getMatchById(int queryMatchId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + tableMatches + " WHERE " + matchId + "=?", new String[]{String.valueOf(queryMatchId)});
        Match match = null;
        if (cursor != null && cursor.moveToFirst()) {
            match = new Match(
                    cursor.getInt(cursor.getColumnIndexOrThrow(matchId)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(matchAccId)),
                    cursor.getString(cursor.getColumnIndexOrThrow(matchType)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(matchSets)),
                    cursor.getString(cursor.getColumnIndexOrThrow(matchStatus)),
                    cursor.getLong(cursor.getColumnIndexOrThrow(matchDate)),
                    cursor.getLong(cursor.getColumnIndexOrThrow(matchTime)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(matchWinner)),
                    cursor.getString(cursor.getColumnIndexOrThrow(matchScore)),
                    cursor.getString(cursor.getColumnIndexOrThrow(matchData))
            );
            cursor.close();
        }
        db.close();
        return match;
    }

    public List<Player> getPlayersForMatchTeam(int queryMatchId, int teamNumber) {
        List<Player> players = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT p.* FROM " + tablePlayers + " p INNER JOIN " + tableMatchPlayers + " mp ON p." + playerId + " = mp." + mpPlayerId + " WHERE mp." + mpMatchId + "=? AND mp." + mpTeamNum + "=?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(queryMatchId), String.valueOf(teamNumber)});
        if (cursor != null) {
            while (cursor.moveToNext()) {
                players.add(new Player(
                        cursor.getInt(cursor.getColumnIndexOrThrow(playerId)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(playerAccId)),
                        cursor.getString(cursor.getColumnIndexOrThrow(playerName)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(playerOwner)) == 1
                ));
            }
            cursor.close();
        }
        db.close();
        return players;
    }

    public Player getPrimaryPlayerForAccount(int currentAccountId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + tablePlayers + " WHERE " + playerAccId + "=? AND " + playerOwner + "=1 LIMIT 1", new String[]{String.valueOf(currentAccountId)});
        Player player = null;
        if (cursor != null && cursor.moveToFirst()) {
            player = new Player(
                    cursor.getInt(cursor.getColumnIndexOrThrow(playerId)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(playerAccId)),
                    cursor.getString(cursor.getColumnIndexOrThrow(playerName)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(playerOwner)) == 1
            );
            cursor.close();
        }
        db.close();
        return player;
    }

    public List<Match> getCompletedMatchesForPlayer(int queryPlayerId) {
        List<Match> matches = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT m.* FROM " + tableMatches + " m " +
                       "INNER JOIN " + tableMatchPlayers + " mp ON m." + matchId + " = mp." + mpMatchId + " " +
                       "WHERE mp." + mpPlayerId + "=? AND m." + matchStatus + "='Completed' " +
                       "ORDER BY m." + matchDate + " DESC";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(queryPlayerId)});
        if (cursor != null) {
            while (cursor.moveToNext()) {
                matches.add(new Match(
                        cursor.getInt(cursor.getColumnIndexOrThrow(matchId)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(matchAccId)),
                        cursor.getString(cursor.getColumnIndexOrThrow(matchType)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(matchSets)),
                        cursor.getString(cursor.getColumnIndexOrThrow(matchStatus)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(matchDate)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(matchTime)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(matchWinner)),
                        cursor.getString(cursor.getColumnIndexOrThrow(matchScore)),
                        cursor.getString(cursor.getColumnIndexOrThrow(matchData))
                ));
            }
            cursor.close();
        }
        db.close();
        return matches;
    }
    
    public List<Match> getAllCompletedMatches(int limit) {
        List<Match> matches = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + tableMatches + " WHERE " + matchStatus + "='Completed' " +
                       "ORDER BY " + matchDate + " DESC LIMIT ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(limit)});
        if (cursor != null) {
            while (cursor.moveToNext()) {
                matches.add(new Match(
                        cursor.getInt(cursor.getColumnIndexOrThrow(matchId)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(matchAccId)),
                        cursor.getString(cursor.getColumnIndexOrThrow(matchType)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(matchSets)),
                        cursor.getString(cursor.getColumnIndexOrThrow(matchStatus)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(matchDate)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(matchTime)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(matchWinner)),
                        cursor.getString(cursor.getColumnIndexOrThrow(matchScore)),
                        cursor.getString(cursor.getColumnIndexOrThrow(matchData))
                ));
            }
            cursor.close();
        }
        db.close();
        return matches;
    }

    public int getPlayerTeamInMatch(int queryMatchId, int queryPlayerId) {
        SQLiteDatabase db = this.getReadableDatabase();
        int team = -1;
        Cursor cursor = db.rawQuery("SELECT " + mpTeamNum + " FROM " + tableMatchPlayers + " WHERE " + mpMatchId + "=? AND " + mpPlayerId + "=?", new String[]{String.valueOf(queryMatchId), String.valueOf(queryPlayerId)});
        if (cursor != null && cursor.moveToFirst()) {
            team = cursor.getInt(0);
            cursor.close();
        }
        db.close();
        return team;
    }

    // Creates dummy matches completely disconnected from the current user
    // so the "Recent Matches" feed isn't empty, but the user's stats stay at 0.
    public void seedGlobalDummyData() {
        SQLiteDatabase db = this.getWritableDatabase();
        
        // Check if the dummy 'Pro Circuit' account already exists
        Cursor cursorCheck = db.rawQuery("SELECT " + userId + " FROM " + tableUsers + " WHERE " + userEmail + "='system@tennis.com'", null);
        if (cursorCheck != null && cursorCheck.moveToFirst()) {
            cursorCheck.close();
            return; // Data already exists
        }
        if (cursorCheck != null) cursorCheck.close();

        // Create a completely separate background account
        ContentValues userValues = new ContentValues();
        userValues.put(userName, "Pro Circuit");
        userValues.put(userEmail, "system@tennis.com");
        userValues.put(userPass, "dummy_pass");
        int dummyAccountId = (int) db.insert(tableUsers, null, userValues);

        // Add famous players to this separate account
        int rogerId = (int) addPlayer(new Player(0, dummyAccountId, "Roger Federer", false));
        int rafaId = (int) addPlayer(new Player(0, dummyAccountId, "Rafael Nadal", false));
        int novakId = (int) addPlayer(new Player(0, dummyAccountId, "Novak Djokovic", false));
        int carlosId = (int) addPlayer(new Player(0, dummyAccountId, "Carlos Alcaraz", false));

        // Create some epic global matches between them
        long time1 = System.currentTimeMillis() - (1000L * 60 * 60 * 24 * 3);
        Match m1 = new Match(0, dummyAccountId, "Singles", 3, "Completed", time1, 5400, 1, "6-4, 7-6", "{}");
        long m1Id = addMatch(m1);
        addPlayerToMatch((int) m1Id, rogerId, 1);
        addPlayerToMatch((int) m1Id, rafaId, 2);

        long time2 = System.currentTimeMillis() - (1000L * 60 * 60 * 24 * 2);
        Match m2 = new Match(0, dummyAccountId, "Singles", 5, "Completed", time2, 12000, 2, "4-6, 6-3, 5-7, 6-2, 6-4", "{}");
        long m2Id = addMatch(m2);
        addPlayerToMatch((int) m2Id, novakId, 1);
        addPlayerToMatch((int) m2Id, carlosId, 2);

        long time3 = System.currentTimeMillis() - (1000L * 60 * 60 * 5);
        Match m3 = new Match(0, dummyAccountId, "Singles", 3, "Completed", time3, 4200, 1, "7-5, 6-3", "{}");
        long m3Id = addMatch(m3);
        addPlayerToMatch((int) m3Id, carlosId, 1);
        addPlayerToMatch((int) m3Id, rafaId, 2);
    }
}    

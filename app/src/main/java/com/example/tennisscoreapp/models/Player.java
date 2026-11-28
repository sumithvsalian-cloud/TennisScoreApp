package com.example.tennisscoreapp.models;

/**
 * Represents a Tennis Player profile in the app.
 * A logged-in User will have their own primary Player profile (isOwner = true).
 * The User can also create other Player profiles to act as opponents or partners.
 */
public class Player {
    private int id;
    private int accountId; // The ID of the User who created this profile
    private String name;
    private boolean isOwner; // True if this profile belongs to the logged-in User

    public Player() {
    }

    public Player(int id, int accountId, String name, boolean isOwner) {
        this.id = id;
        this.accountId = accountId;
        this.name = name;
        this.isOwner = isOwner;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getAccountId() { return accountId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public boolean isOwner() { return isOwner; }
    public void setOwner(boolean owner) { isOwner = owner; }
    
    // For displaying the player name in spinners/dropdowns
    @Override
    public String toString() {
        return name + (isOwner ? " (Me)" : "");
    }
}

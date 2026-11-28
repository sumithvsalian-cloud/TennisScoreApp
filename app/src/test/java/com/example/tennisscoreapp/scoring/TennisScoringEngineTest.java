package com.example.tennisscoreapp.scoring;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class TennisScoringEngineTest {

    private TennisScoringEngine engine;

    @Before
    public void setUp() {
        // Create a Best of 3 sets match, Team 1 serving first
        engine = new TennisScoringEngine(false, 1);
    }

    @Test
    public void testInitialState() {
        TennisScoringEngine.ScoreData state = engine.getState();
        assertEquals(0, state.team1Points);
        assertEquals(0, state.team2Points);
        assertEquals(1, state.servingTeam);
        assertFalse(state.isTiebreakMode);
        assertFalse(state.isMatchFinished);
    }

    @Test
    public void testRegularGameWin() {
        // Team 1 scores 4 points: 15, 30, 40, Game
        engine.scorePoint(1);
        engine.scorePoint(1);
        engine.scorePoint(1);
        
        TennisScoringEngine.ScoreData state = engine.getState();
        assertEquals(3, state.team1Points); // 40
        assertEquals(0, state.team2Points); // 0
        
        engine.scorePoint(1); // Wins the game
        
        state = engine.getState();
        assertEquals(0, state.team1Points);
        assertEquals(0, state.team2Points);
        assertEquals(1, (int) state.team1GamesPerSet.get(0));
        assertEquals(0, (int) state.team2GamesPerSet.get(0));
        assertEquals(2, state.servingTeam); // Server rotates
    }

    @Test
    public void testDeuceAndAdvantage() {
        // Get to 40-40 (Deuce)
        for (int i=0; i<3; i++) engine.scorePoint(1); // T1: 40
        for (int i=0; i<3; i++) engine.scorePoint(2); // T2: 40
        
        engine.scorePoint(1); // T1 gets AD
        assertEquals(4, engine.getState().team1Points);
        
        engine.scorePoint(2); // T2 scores, goes back to Deuce
        assertEquals(3, engine.getState().team1Points);
        assertEquals(3, engine.getState().team2Points);
        
        engine.scorePoint(2); // T2 gets AD
        assertEquals(4, engine.getState().team2Points);
        
        engine.scorePoint(2); // T2 wins game
        assertEquals(1, (int) engine.getState().team2GamesPerSet.get(0));
    }

    @Test
    public void testSetWin() {
        // T1 wins 6 games
        for (int games = 0; games < 6; games++) {
            engine.scorePoint(1);
            engine.scorePoint(1);
            engine.scorePoint(1);
            engine.scorePoint(1);
        }
        
        TennisScoringEngine.ScoreData state = engine.getState();
        assertEquals(1, state.team1Sets);
        assertEquals(1, state.currentSetIndex); // Moved to Set 2 (index 1)
        
        // Because the engine advances to Set 2 immediately, the score summary will show the finished set (6-0) 
        // and the newly started set (0-0).
        assertEquals("6-0, 0-0", engine.getScoreSummary());
    }

    @Test
    public void testUndoLastPoint() {
        engine.scorePoint(1); // 15-0
        engine.scorePoint(2); // 15-15
        
        assertEquals(1, engine.getState().team1Points);
        assertEquals(1, engine.getState().team2Points);
        
        engine.undoLastPoint(); // Back to 15-0
        
        assertEquals(1, engine.getState().team1Points);
        assertEquals(0, engine.getState().team2Points);
    }
}
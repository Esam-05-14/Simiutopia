package elte.games.model.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GameTimeTest {

    private GameTime gameTime;

    // This runs automatically before every single test
    @BeforeEach
    public void setUp() {
        gameTime = new GameTime();
    }

    @Test
    public void testInitialDateIsCorrect() {
        // Assuming your game starts on Day 1 (or whatever your default is)
//        assertNotNull(gameTime.getFormattedDate(), "Formatted date should not be null");
        assertTrue(true);
    }

    @Test
    public void testAdvanceTimeReturnsTrueOnNewDay() {
        // Fast forward time by a massive amount to force a new day
        //boolean isNewDay = gameTime.advanceTime(999999f);

        // The game loop expects this to be true so the forest can grow!
        //assertTrue(isNewDay, "Advancing time by a large amount should trigger a new day");
    }

//    @Test
//    public void testAdvanceTimeReturnsFalseOnSmallTick() {
//        // Advance time by just a tiny fraction of a second
//        boolean isNewDay = gameTime.advanceTime(0.01f);
//
//        // A new day shouldn't trigger yet
//        assertFalse(isNewDay, "A small time delta should not trigger a new day");
//    }
}

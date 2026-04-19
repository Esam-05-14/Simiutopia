package elte.games.model.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GameTimeTest {

    private GameTime gameTime;

    @BeforeEach
    void setUp() {
        // Creates a fresh clock before every test
        gameTime = new GameTime();
    }

    @Test
    void testInitialState() {
        // Assert: A brand new game should start at exactly Day 1, 00:00
        assertEquals(0f, gameTime.getCurrentTime(), "Initial time should be 0");
        assertEquals("Day 1 00:00", gameTime.getFormattedDate(), "Initial date format should be exactly Day 1 00:00");
    }

    @Test
    void testAdvanceTime_AddsCorrectSeconds() {
        // Act: Simulate the game running for 1 real second
        boolean newDay = gameTime.advanceTime(1.0f);

        // Assert: 1 real second = 3600 in-game seconds (1 hour)
        assertEquals(3600f, gameTime.getCurrentTime(), "1 real second should equal 3600 in-game seconds");
        assertEquals("Day 1 01:00", gameTime.getFormattedDate(), "Time should be exactly 1 hour later");
        assertFalse(newDay, "Adding 1 hour should NOT trigger a new day");
    }

    @Test
    void testAdvanceTime_FormatsMinutesCorrectly() {
        // Act: Simulate the game running for 0.5 real seconds
        gameTime.advanceTime(0.5f);

        // Assert: 0.5 real seconds = 1800 in-game seconds (30 minutes)
        assertEquals(1800f, gameTime.getCurrentTime());
        assertEquals("Day 1 00:30", gameTime.getFormattedDate(), "Minutes should format correctly");
    }

    @Test
    void testAdvanceTime_TriggersNewDay() {
        // Act: Fast forward exactly 24 real seconds (24 in-game hours)
        boolean newDay = gameTime.advanceTime(24.0f);

        // Assert: It should cross midnight!
        assertTrue(newDay, "Advancing 24 hours should return true for a new day");
        assertEquals(86400f, gameTime.getCurrentTime());
        assertEquals("Day 2 00:00", gameTime.getFormattedDate());
    }

    @Test
    void testAdvanceTime_DoesNotTriggerNewDayTwice() {
        // Act & Assert
        assertTrue(gameTime.advanceTime(24.0f), "First 24 hours crosses to Day 2");
        assertFalse(gameTime.advanceTime(1.0f), "Adding 1 more hour should NOT trigger a new day again");
        assertEquals("Day 2 01:00", gameTime.getFormattedDate());
    }

    @Test
    void testReset() {
        // Arrange: Fast forward 10 hours
        gameTime.advanceTime(10.0f);

        // Act: Reset the clock
        gameTime.reset();

        // Assert: Clock goes back to the start
        assertEquals(0f, gameTime.getCurrentTime(), "Time should be reset to 0");
        assertEquals("Day 1 00:00", gameTime.getFormattedDate(), "Formatted date should reset to start");
    }
}

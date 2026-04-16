package elte.games.model.core;

import elte.games.model.core.enums.GameSpeed;

public class GameTime {



    private float currentTime;   // seconds since game start


    private int currentDayTracker; // Remembers what day it is to detect changes

    // TIME SCALE: How fast the game naturally runs at 1x speed.
    // 1 real second = 1 in-game hour (3600 seconds)
    private static final float REAL_SEC_TO_IN_GAME_SEC = 3600f;


    private static final int SECONDS_PER_DAY = 86400;
    private static final int SECONDS_PER_HOUR = 3600;
    private static final int SECONDS_PER_MINUTE = 60;

    public GameTime() {
        this.currentTime = 0f;
        this.currentDayTracker = 1;
    }

    public boolean advanceTime(float delta) {

        currentTime += delta * REAL_SEC_TO_IN_GAME_SEC ;

        int calculatedDay = (int) (currentTime / SECONDS_PER_DAY) + 1;

        // Did we cross midnight?
        if (calculatedDay > currentDayTracker){
            currentDayTracker = calculatedDay;
            return true; // a new day begun
        }
        return false;
    }

    public String getFormattedDate() {
        int totalSeconds = (int) currentTime;

        int day = totalSeconds / SECONDS_PER_DAY + 1;
        int remainder = totalSeconds % SECONDS_PER_DAY;

        int hour = remainder / SECONDS_PER_HOUR;
        remainder %= SECONDS_PER_HOUR;

        int minute = remainder / SECONDS_PER_MINUTE;

        return "Day " + day + " " +
            String.format("%02d:%02d", hour, minute); // in formatted way
    }

    public void reset() {
        currentDayTracker = 1;
        currentTime = 0f;  // ressting the time
    }

    public float getCurrentTime() {
        return currentTime;
    }



}

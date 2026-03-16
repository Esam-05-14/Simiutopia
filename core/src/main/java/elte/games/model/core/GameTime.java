package elte.games.model.core;

public class GameTime {

    private float currentTime;   // seconds since game start
    private float tickRate;      // speed multiplier

    private static final int SECONDS_PER_DAY = 86400;
    private static final int SECONDS_PER_HOUR = 3600;
    private static final int SECONDS_PER_MINUTE = 60;

    public GameTime() {
        this.currentTime = 0f;
        this.tickRate = 1f;
    }

    public void advanceTime(float delta) {
        currentTime += delta * tickRate;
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
        currentTime = 0f;  // ressting the time
    }

    public float getCurrentTime() {
        return currentTime;
    }

    public float getTickRate() {
        return tickRate;
    }

    public void setTickRate(float tickRate) {
        this.tickRate = tickRate;
    }
}

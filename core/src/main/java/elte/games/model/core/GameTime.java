package elte.games.model.core;

public class GameTime {

    private float currentTime;
    private String todayDate;
    private float tickRate;

    public GameTime() {
        this.currentTime = 0f;
        this.todayDate = "Day 1";
        this.tickRate = 1f;
    }

    public void advanceTime(float delta) {
        // TODO: increase time based on delta and tickRate
        currentTime += delta * tickRate;
    }

    public String getFormattedDate() {
        // TODO: return a formatted representation of the current date/time
        return todayDate;
    }

    public void reset() {
        currentTime = 0f;
        todayDate = "Day 1";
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

    public String getTodayDate() {
        return todayDate;
    }

    public void setTodayDate(String todayDate) {
        this.todayDate = todayDate;
    }
}


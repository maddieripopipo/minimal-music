package com.minimalmusic;

/** Counts game ticks (20 per second) and says when the next song is due. */
public class SongTimer {
    private static final int TICKS_PER_MINUTE = 20 * 60;

    private long elapsed;
    private boolean playedBefore;
    /** Between -1 and 1. Picked when a song starts, so setting changes apply straight away. */
    private double roll;

    public void tick() {
        elapsed++;
    }

    public boolean isDue(MinimalConfig config) {
        return elapsed >= targetTicks(config);
    }

    public long targetTicks(MinimalConfig config) {
        if (!playedBefore) {
            return (long) config.firstSongMinutes * TICKS_PER_MINUTE;
        }
        double factor = 1.0 + roll * config.variationPercent / 100.0;
        return Math.round(config.intervalMinutes * TICKS_PER_MINUTE * factor);
    }

    /** @param random a value from 0 (inclusive) to 1 (exclusive) */
    public void songStarted(double random) {
        elapsed = 0;
        playedBefore = true;
        roll = random * 2.0 - 1.0;
    }
}

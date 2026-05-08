package elte.games.util;

public final class DebugLog {
    private static final boolean ENABLED = Boolean.getBoolean("simiutopia.debug");

    private DebugLog() {
    }

    public static void debug(String message) {
        if (ENABLED) {
            System.out.println(message);
        }
    }
}

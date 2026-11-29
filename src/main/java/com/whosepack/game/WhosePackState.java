package com.whosepack.game;

public final class WhosePackState {
    private static volatile boolean enabled = false;
    private static volatile boolean debug = false;

    private WhosePackState() {
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean enabled) {
        WhosePackState.enabled = enabled;
    }

    public static boolean isDebug() {
        return debug;
    }

    public static void setDebug(boolean debug) {
        WhosePackState.debug = debug;
    }
}

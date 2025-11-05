package net.cukrus.demo.kitchen.utils;

public final class TimeUtils {
    private TimeUtils() {}

    public static long secondsToMillis(long seconds) {
        return Math.multiplyExact(seconds, 1000L);
    }

    public static long millisToSeconds(long millis) {
        return Math.floorDiv(millis, 1000L);
    }
}

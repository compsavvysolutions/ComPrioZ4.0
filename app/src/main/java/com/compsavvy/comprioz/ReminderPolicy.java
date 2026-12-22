package com.compsavvy.comprioz;

/** Platform-independent timing policy. All timestamps are epoch milliseconds. */
public final class ReminderPolicy {
    public static final long ONE_HOUR = 3_600_000L;
    public enum Event { NONE, ADVANCE, DUE }
    private ReminderPolicy() {}
    public static Event event(long due, long completedAt, boolean advanceSent, boolean dueSent, long now) {
        if (due <= 0 || completedAt != 0 || dueSent) return Event.NONE;
        if (now >= due) return Event.DUE;
        if (!advanceSent && now >= due - ONE_HOUR) return Event.ADVANCE;
        return Event.NONE;
    }
    public static long next(long due, long completedAt, boolean advanceSent, boolean dueSent, long now) {
        if (due <= 0 || completedAt != 0 || dueSent) return Long.MAX_VALUE;
        if (now >= due) return now;
        return Math.max(now, advanceSent ? due : due - ONE_HOUR);
    }
}

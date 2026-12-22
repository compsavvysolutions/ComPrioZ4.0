package com.compsavvy.comprioz;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.Build;
import java.util.ArrayList;
import java.util.List;

public class ReminderReceiver extends BroadcastReceiver {
    static final String CHANNEL = "task_deadlines";
    static void channel(Context c) {
        NotificationManager n = c.getSystemService(NotificationManager.class);
        n.createNotificationChannel(new NotificationChannel(CHANNEL, "Work reminders", NotificationManager.IMPORTANCE_HIGH));
    }
    static boolean allowed(Context c) {
        if (Build.VERSION.SDK_INT >= 33 && c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return false;
        NotificationManager manager = c.getSystemService(NotificationManager.class);
        NotificationChannel ch = manager.getNotificationChannel(CHANNEL);
        return manager.areNotificationsEnabled() && (ch == null || ch.getImportance() != NotificationManager.IMPORTANCE_NONE);
    }
    static boolean exactAvailable(Context c) {
        return Build.VERSION.SDK_INT < 31 || c.getSystemService(AlarmManager.class).canScheduleExactAlarms();
    }
    static PendingIntent alarm(Context c) {
        return PendingIntent.getBroadcast(c, 100, new Intent(c, ReminderReceiver.class), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
    static void schedule(Context c, List<TaskStore.Task> tasks) {
        channel(c);
        AlarmManager am = c.getSystemService(AlarmManager.class);
        PendingIntent pi = alarm(c);
        am.cancel(pi);
        if (!allowed(c)) return; // re-arm when user returns/grants notifications.
        long now = System.currentTimeMillis(), next = Long.MAX_VALUE;
        for (TaskStore.Task t : tasks) next = Math.min(next, ReminderPolicy.next(t.due,t.completedAt,t.advanceReminded,t.reminded,now));
        if (next == Long.MAX_VALUE) return;
        long at = Math.max(now + 1000L, next);
        if (exactAvailable(c)) {
            try { am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi); return; }
            catch (SecurityException ignored) { /* permission may be revoked concurrently */ }
        }
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
    }
    static void cancelTaskNotifications(Context c, String id) {
        NotificationManager n = c.getSystemService(NotificationManager.class);
        n.cancel(id, 1); n.cancel(id, 2);
    }
    @Override public void onReceive(Context c, Intent i) {
        channel(c);
        ArrayList<TaskStore.Task> tasks = TaskStore.load(c);
        if (!allowed(c)) return;
        long now = System.currentTimeMillis();
        NotificationManager manager = c.getSystemService(NotificationManager.class);
        PendingIntent open = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        boolean changed = false;
        for (TaskStore.Task t : tasks) {
            ReminderPolicy.Event event = ReminderPolicy.event(t.due,t.completedAt,t.advanceReminded,t.reminded,now);
            if (event == ReminderPolicy.Event.NONE) continue;
            boolean advance = event == ReminderPolicy.Event.ADVANCE;
            long minutes = Math.max(1L, (t.due-now+59999L)/60000L);
            String heading = advance ? "Upcoming work · " + minutes + " min" : "Scheduled work is due";
            boolean showTitle=c.getSharedPreferences("comprioz",0).getBoolean("showNotificationTitle",false);
            Notification n = new Notification.Builder(c, CHANNEL)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(0xff245bff)
                .setContentTitle(heading)
                .setContentText(showTitle?t.title:"Open ComPrioZ to view your scheduled priority.")
                .setVisibility(Notification.VISIBILITY_PRIVATE)
                .setContentIntent(open).setAutoCancel(true).build();
            // Guard again to satisfy the runtime permission requirement and avoid lost alerts.
            if (Build.VERSION.SDK_INT >= 33 && c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) break;
            try {
                if (!advance) manager.cancel(t.id, 2);
                manager.notify(t.id, advance ? 2 : 1, n);
                if (advance) t.advanceReminded = true;
                else { t.advanceReminded = true; t.reminded = true; }
                changed = true;
            } catch (SecurityException ignored) { break; }
        }
        if (changed) TaskStore.save(c, tasks);
        schedule(c, tasks);
    }
}

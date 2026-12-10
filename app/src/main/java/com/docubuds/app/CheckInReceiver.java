package com.docubuds.app;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.Build;
import java.time.*;

/** Generic local scheduling metadata only; never reads or unlocks the vault. */
public final class CheckInReceiver extends BroadcastReceiver {
  private static final String PREFS = "gentle_checkins", CHANNEL = "gentle_checkins";
  private static final int ID = 4701;
  static final String[][] MESSAGES = {
    {
      "Anything important to tuck away?",
      "A new document, receipt or letter? Give it a home in DocuBuds."
    },
    {
      "A little paperwork check-in",
      "Anything you've been meaning to save? Take a moment while it's on your mind."
    },
    {
      "Future you says thanks",
      "Save an important document today so it's easier to find when you need it."
    },
    {"Your document buddy is here", "Got anything new worth keeping? Your spaces are ready."},
    {
      "Before it gets lost in the gallery…", "Give that important document a space you'll remember."
    },
    {
      "Something arrived recently?",
      "A letter, certificate or receipt might deserve a place in your vault."
    },
    {"A small task for a calmer day", "Put one important document where you can find it later."},
    {
      "Keep the important bits together",
      "A quick visit to DocuBuds could save a search another day."
    },
    {
      "Made any paperwork progress?",
      "If you've received something important, here's a gentle nudge to save it."
    },
    {
      "Your next 'where did I save it?' moment",
      "Make it easier on yourself. Organise a document while you remember it."
    },
    {
      "A home for your important things",
      "Add a document or jot down a note you don't want to lose."
    },
    {"Just a friendly nudge", "Anything important still waiting to be organised?"}
  };

  private static android.content.SharedPreferences prefs(Context c) {
    return c.getSharedPreferences(PREFS, 0);
  }

  public static int days(Context c) {
    return prefs(c).getInt("days", 14);
  }

  public static boolean permitted(Context c) {
    return (Build.VERSION.SDK_INT < 33
            || c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED)
        && c.getSystemService(NotificationManager.class).areNotificationsEnabled();
  }

  private static PendingIntent action(Context c, String action) {
    return PendingIntent.getBroadcast(
        c,
        0,
        new Intent(c, CheckInReceiver.class).setAction(action),
        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
  }

  private static long daytime(long at) {
    ZonedDateTime d = Instant.ofEpochMilli(at).atZone(ZoneId.systemDefault());
    return d.toLocalDate()
        .atTime(11, 0)
        .atZone(d.getZone())
        .plusDays(d.getHour() >= 11 ? 1 : 0)
        .toInstant()
        .toEpochMilli();
  }

  public static void opened(Context c) {
    prefs(c)
        .edit()
        .putBoolean("started", true)
        .putLong("due", CheckInTiming.next(System.currentTimeMillis(), days(c), ZoneId.systemDefault()))
        .apply();
    c.getSystemService(NotificationManager.class).cancel(ID);
    schedule(c);
  }

  public static void frequency(Context c, int days) {
    if (days != 0 && days != 7 && days != 14 && days != 30) return;
    prefs(c).edit().putInt("days", days).apply();
    opened(c);
  }

  public static void schedule(Context c) {
    AlarmManager alarms = c.getSystemService(AlarmManager.class);
    PendingIntent alarm = action(c, "docubuds.checkin");
    alarms.cancel(alarm);
    if (!prefs(c).getBoolean("started", false) || days(c) == 0) return;
    long due = prefs(c).getLong("due", 0);
    if (due <= System.currentTimeMillis()) due = daytime(System.currentTimeMillis() + 60000);
    // Inexact, battery-friendly delivery. Android may delay this alarm.
    alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, due, alarm);
  }

  @Override
  public void onReceive(Context c, Intent intent) {
    String a = intent.getAction();
    if ("docubuds.checkin.pause".equals(a)) {
      frequency(c, 0);
      return;
    }
    if ("docubuds.checkin.snooze".equals(a)) {
      if (days(c) == 0) return;
      prefs(c).edit().putLong("due", CheckInTiming.next(System.currentTimeMillis(), 7, ZoneId.systemDefault())).apply();
      c.getSystemService(NotificationManager.class).cancel(ID);
      schedule(c);
      return;
    }
    if (!"docubuds.checkin".equals(a)) {
      schedule(c);
      return;
    }
    if (days(c) == 0 || !prefs(c).getBoolean("started", false)) return;
    long now = System.currentTimeMillis();
    if (prefs(c).getLong("due", Long.MAX_VALUE) > now) {
      schedule(c);
      return;
    }
    int hour = LocalTime.now().getHour();
    if (hour < 9 || hour >= 20) {
      prefs(c).edit().putLong("due", daytime(now)).apply();
      schedule(c);
      return;
    }
    if (permitted(c)) {
      NotificationManager nm = c.getSystemService(NotificationManager.class);
      nm.createNotificationChannel(
          new NotificationChannel(CHANNEL, "Gentle check-ins", NotificationManager.IMPORTANCE_LOW));
      int index = Math.floorMod(prefs(c).getInt("message", 0), MESSAGES.length);
      String[] message = MESSAGES[index];
      PendingIntent open =
          PendingIntent.getActivity(
              c,
              ID,
              new Intent(c, MainActivity.class)
                  .setAction("checkin")
                  .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP),
              PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
      nm.notify(
          ID,
          new Notification.Builder(c, CHANNEL)
              .setSmallIcon(R.drawable.app_icon)
              .setContentTitle(message[0])
              .setContentText(message[1])
              .setStyle(new Notification.BigTextStyle().bigText(message[1]))
              .setVisibility(Notification.VISIBILITY_PRIVATE)
              .setContentIntent(open)
              .setAutoCancel(true)
              .addAction(new Notification.Action.Builder(null, "Open DocuBuds", open).build())
              .addAction(
                  new Notification.Action.Builder(
                          null, "Next week", action(c, "docubuds.checkin.snooze"))
                      .build())
              .addAction(
                  new Notification.Action.Builder(
                          null, "Pause check-ins", action(c, "docubuds.checkin.pause"))
                      .build())
              .build());
      prefs(c).edit().putInt("message", (index + 1) % MESSAGES.length).apply();
    }
    prefs(c).edit().putLong("due", CheckInTiming.next(now, days(c), ZoneId.systemDefault())).apply();
    schedule(c);
  }
}

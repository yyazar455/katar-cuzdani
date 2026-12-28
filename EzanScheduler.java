package com.orjinaladam.katarcuzdani;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import org.json.JSONArray;
import org.json.JSONObject;

final class EzanScheduler {
    static final String ACTION_FIRE = "com.orjinaladam.katarcuzdani.EZAN_FIRE";
    private static final String PREFS = "ezan_prefs";

    private EzanScheduler() {}

    static boolean canExact(Context c) {
        if (Build.VERSION.SDK_INT >= 31) {
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            return am != null && am.canScheduleExactAlarms();
        }
        return true;
    }

    private static PendingIntent pi(Context c, int id, String title, String body, boolean shortV) {
        Intent i = new Intent(c, EzanReceiver.class);
        i.setAction(ACTION_FIRE);
        i.putExtra("title", title);
        i.putExtra("body", body);
        i.putExtra("short", shortV);
        return PendingIntent.getBroadcast(c, id, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static void setAlarm(Context c, long at, PendingIntent p) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        if (canExact(c)) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p);
        } else {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p);
        }
    }

    static void cancelAlarms(Context c) {
        SharedPreferences sp = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String ids = sp.getString("ids", "");
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null || ids.length() == 0) return;
        String[] parts = ids.split(",");
        for (int k = 0; k < parts.length; k++) {
            try {
                int id = Integer.parseInt(parts[k].trim());
                am.cancel(pi(c, id, "", "", false));
            } catch (Exception e) {
            }
        }
    }

    static void cancelAll(Context c) {
        cancelAlarms(c);
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove("items").remove("ids").apply();
    }

    static void schedule(Context c, String raw) {
        cancelAlarms(c);
        StringBuilder ids = new StringBuilder();
        try {
            JSONArray arr = new JSONArray(raw);
            long now = System.currentTimeMillis();
            for (int k = 0; k < arr.length(); k++) {
                JSONObject o = arr.getJSONObject(k);
                long at = o.optLong("at", 0L);
                int id = o.optInt("id", 0);
                if (at <= now || id == 0) continue;
                setAlarm(c, at, pi(c, id, o.optString("title", "Ezan vakti"), o.optString("body", ""), o.optBoolean("short", false)));
                if (ids.length() > 0) ids.append(',');
                ids.append(id);
            }
        } catch (Exception e) {
        }
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("items", raw).putString("ids", ids.toString()).apply();
    }

    static void reschedule(Context c) {
        String raw = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("items", "");
        if (raw != null && raw.length() > 0) schedule(c, raw);
    }

    static void testAlarm(Context c, long delayMs, boolean shortV) {
        setAlarm(c, System.currentTimeMillis() + delayMs, pi(c, 9999, "Ezan (test)", "Test alarm\u0131", shortV));
    }
}

package com.example.qurantour.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class ProgressManager {
    private static final String KEY_LANG = "translation_lang";
    private static final String PREF = "progress";
    private static final String KEY_AYAH = "current_ayah";
    private static final String KEY_DATE = "last_date";
    
    // Streak Keys
    private static final String KEY_STREAK = "streak_count";
    private static final String KEY_INSTALL_DATE = "install_date";
    private static final String KEY_PREV_STREAKS = "previous_streaks_list";

    // Reminder Keys
    private static final String KEY_NOTIFICATIONS_ENABLED = "notifications_enabled";
    private static final String KEY_REMINDER_HOUR = "reminder_hour";
    private static final String KEY_REMINDER_MINUTE = "reminder_minute";

    public static void setLanguage(Context context, String lang){
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        prefs.edit().putString(KEY_LANG, lang).apply();
    }

    public static String getLanguage(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getString(KEY_LANG, "en");
    }

    public static void setNotificationsEnabled(Context context, boolean enabled) {
        SharedPreferences sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        sp.edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled).apply();
    }

    public static boolean isNotificationsEnabled(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        return sp.getBoolean(KEY_NOTIFICATIONS_ENABLED, true);
    }

    public static void saveReminderTime(Context context, int hour, int minute) {
        SharedPreferences sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        sp.edit().putInt(KEY_REMINDER_HOUR, hour).putInt(KEY_REMINDER_MINUTE, minute).apply();
    }

    public static int getReminderHour(Context context) {
        return context.getSharedPreferences(PREF, Context.MODE_PRIVATE).getInt(KEY_REMINDER_HOUR, 9);
    }

    public static int getReminderMinute(Context context) {
        return context.getSharedPreferences(PREF, Context.MODE_PRIVATE).getInt(KEY_REMINDER_MINUTE, 0);
    }

    public static int getTodayAyah(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        int currentAyah = sp.getInt(KEY_AYAH, 1);
        String lastDate = sp.getString(KEY_DATE, "");
        String today = getFormattedDate(new Date());

        if (lastDate.equals("")) {
            sp.edit()
                    .putString(KEY_DATE, today)
                    .putString(KEY_INSTALL_DATE, today)
                    .putInt(KEY_AYAH, 1) // Start from 1 on fresh install
                    .putInt(KEY_STREAK, 1)
                    .apply();
            return 1;
        }

        if (!today.equals(lastDate)) {
            if (currentAyah < 6235) {
                currentAyah += 2;
            }

            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());
                Date dToday = sdf.parse(today);
                Date dLast = sdf.parse(lastDate);
                long diff = (dToday.getTime() - dLast.getTime()) / (24 * 60 * 60 * 1000);

                int streak = sp.getInt(KEY_STREAK, 1);
                String installDate = sp.getString(KEY_INSTALL_DATE, lastDate);

                if (diff == 1) {
                    streak++;
                    sp.edit()
                            .putInt(KEY_STREAK, streak)
                            .putString(KEY_DATE, today)
                            .apply();
                } else if (diff > 1) {
                    // Streak broken! Save previous streak record
                    saveStreakRecord(context, installDate, lastDate, streak);
                    // Start new streak
                    sp.edit()
                            .putInt(KEY_STREAK, 1)
                            .putString(KEY_INSTALL_DATE, today)
                            .putString(KEY_DATE, today)
                            .apply();
                } else {
                    sp.edit().putString(KEY_DATE, today).apply();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            sp.edit()
                    .putInt(KEY_AYAH, currentAyah)
                    .apply();
        }
        return currentAyah;
    }

    private static void saveStreakRecord(Context context, String startDate, String endDate, int count) {
        if (count <= 0) return;
        SharedPreferences sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        Set<String> set = new HashSet<>(sp.getStringSet(KEY_PREV_STREAKS, new HashSet<>()));
        String record = startDate + "|" + endDate + "|" + count;
        set.add(record);
        sp.edit().putStringSet(KEY_PREV_STREAKS, set).apply();
    }

    public static List<String> getPreviousStreaks(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        Set<String> set = sp.getStringSet(KEY_PREV_STREAKS, new HashSet<>());
        return new ArrayList<>(set);
    }

    public static int getStreak(Context context) {
        return context.getSharedPreferences(PREF, Context.MODE_PRIVATE).getInt(KEY_STREAK, 1);
    }

    public static void setStreak(Context context, int value) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putInt(KEY_STREAK, value).apply();
    }

    public static boolean isStreakBroken(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        String lastDate = sp.getString(KEY_DATE, "");
        if (lastDate.isEmpty()) return false;

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());
            Date dLast = sdf.parse(lastDate);
            Date dToday = sdf.parse(getFormattedDate(new Date()));

            long diff = (dToday.getTime() - dLast.getTime()) / (24 * 60 * 60 * 1000);
            return diff > 1;
        } catch (Exception e) {
            return false;
        }
    }

    private static String getFormattedDate(Date date) {
        return new SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(date);
    }

    private static final String KEY_FAVOURITES = "favorite_ayah_ids";

    public static boolean isFavorite(Context context, int ayahId) {
        SharedPreferences sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        Set<String> favs = sp.getStringSet(KEY_FAVOURITES, new HashSet<>());
        return favs.contains(String.valueOf(ayahId));
    }

    public static void toggleFavorite(Context context, int ayahId) {
        SharedPreferences sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        Set<String> favs = new HashSet<>(sp.getStringSet(KEY_FAVOURITES, new HashSet<>()));
        String idStr = String.valueOf(ayahId);
        if (favs.contains(idStr)) {
            favs.remove(idStr);
        } else {
            favs.add(idStr);
        }
        sp.edit().putStringSet(KEY_FAVOURITES, favs).apply();
    }

    public static Set<String> getFavoriteIds(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        return sp.getStringSet(KEY_FAVOURITES, new HashSet<>());
    }
}

package ru.kniga.hozyayki.util;

import android.content.Context;

import androidx.appcompat.app.AppCompatDelegate;

/** Настройки: тёмная или светлая тема. По умолчанию тёмная. */
public final class Prefs {
    private Prefs() {}

    private static final String FILE = "prefs";
    private static final String KEY_DARK = "dark";

    public static boolean isDark(Context c) {
        return c.getSharedPreferences(FILE, Context.MODE_PRIVATE).getBoolean(KEY_DARK, true);
    }

    public static void applyTheme(Context c) {
        AppCompatDelegate.setDefaultNightMode(isDark(c)
                ? AppCompatDelegate.MODE_NIGHT_YES
                : AppCompatDelegate.MODE_NIGHT_NO);
    }

    /** Переключает тему. Экран пересоздаётся сам. */
    public static void toggleTheme(Context c) {
        c.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit()
                .putBoolean(KEY_DARK, !isDark(c)).apply();
        applyTheme(c);
    }
}

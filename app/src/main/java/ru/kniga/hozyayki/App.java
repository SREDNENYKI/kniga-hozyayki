package ru.kniga.hozyayki;

import android.app.Application;

import ru.kniga.hozyayki.data.AppDatabase;
import ru.kniga.hozyayki.util.Prefs;

/** Класс приложения: создаёт базу один раз и включает сохранённую тему. */
public class App extends Application {
    private static AppDatabase db;

    public static AppDatabase db() {
        return db;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Prefs.applyTheme(this);
        db = AppDatabase.create(this);
    }
}

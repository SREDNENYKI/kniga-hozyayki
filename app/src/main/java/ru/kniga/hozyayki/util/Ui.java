package ru.kniga.hozyayki.util;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.TextView;

import androidx.core.app.ActivityOptionsCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import ru.kniga.hozyayki.R;
import ru.kniga.hozyayki.ui.RecipeDetailActivity;

/** Мелкие помощники для интерфейса. */
public final class Ui {
    private Ui() {}

    public static final Locale RU = new Locale("ru");
    public static final String[] DAYS_SHORT = {"Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"};
    public static final String[] DAYS_FULL = {"Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье"};

    public static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    /** 0 = понедельник ... 6 = воскресенье */
    public static int dayOfWeek() {
        return LocalDate.now().getDayOfWeek().getValue() - 1;
    }

    public static long today() {
        return LocalDate.now().toEpochDay();
    }

    public static String date(long epochDay) {
        return LocalDate.ofEpochDay(epochDay).format(DateTimeFormatter.ofPattern("d MMMM", RU));
    }

    /** Картинка блюда по имени ресурса, например "dish_borsch". */
    public static int dish(Context c, String name) {
        int id = c.getResources().getIdentifier(name, "drawable", c.getPackageName());
        return id != 0 ? id : R.drawable.ic_launcher;
    }

    /** 3,5 вместо 3.5 и без лишних нулей. */
    public static String num(double v) {
        double r = Math.round(v * 10) / 10.0;
        if (r == Math.floor(r)) return String.valueOf((long) r);
        return String.valueOf(r).replace('.', ',');
    }

    /** 1 шаг, 2 шага, 5 шагов */
    public static String steps(int n) {
        int m10 = n % 10, m100 = n % 100;
        if (m10 == 1 && m100 != 11) return n + " шаг";
        if (m10 >= 2 && m10 <= 4 && (m100 < 12 || m100 > 14)) return n + " шага";
        return n + " шагов";
    }

    /** Плашка «Сегодня / Завтра / N дн / Просрочено». */
    public static void dayTag(TextView t, long daysLeft) {
        Context c = t.getContext();
        if (daysLeft < 0) {
            t.setText("Просрочено");
            t.setBackgroundResource(R.drawable.bg_tag_bad);
            t.setTextColor(0xFFFFFFFF);
        } else if (daysLeft <= 1) {
            t.setText(daysLeft == 0 ? "Сегодня" : "Завтра");
            t.setBackgroundResource(R.drawable.bg_tag_hot);
            t.setTextColor(ContextCompat.getColor(c, R.color.on_lime));
        } else {
            t.setText(daysLeft + " дн");
            t.setBackgroundResource(R.drawable.bg_tag);
            t.setTextColor(ContextCompat.getColor(c, R.color.mut));
        }
        t.setVisibility(View.VISIBLE);
    }

    /** Открыть рецепт. Картинка «перелетает» в шапку рецепта (shared element). */
    public static void openRecipe(Activity a, long recipeId, View image) {
        Intent i = new Intent(a, RecipeDetailActivity.class).putExtra(RecipeDetailActivity.EXTRA_ID, recipeId);
        if (image != null) {
            ViewCompat.setTransitionName(image, "dish");
            ActivityOptionsCompat o = ActivityOptionsCompat.makeSceneTransitionAnimation(a, image, "dish");
            a.startActivity(i, o.toBundle());
        } else {
            a.startActivity(i);
        }
    }
}

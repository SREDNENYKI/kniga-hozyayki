package ru.kniga.hozyayki.ui;

import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import ru.kniga.hozyayki.App;
import ru.kniga.hozyayki.R;
import ru.kniga.hozyayki.data.AppDatabase;
import ru.kniga.hozyayki.data.entity.Chore;
import ru.kniga.hozyayki.data.entity.ChoreLog;
import ru.kniga.hozyayki.data.entity.MealPlan;
import ru.kniga.hozyayki.data.entity.PantryItem;
import ru.kniga.hozyayki.data.entity.Recipe;
import ru.kniga.hozyayki.ui.widget.DishImageView;
import ru.kniga.hozyayki.util.Anim;
import ru.kniga.hozyayki.util.Prefs;
import ru.kniga.hozyayki.util.Ui;

/** Вкладка «Сегодня»: что готовим, дела по дому, что скоро испортится. */
public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup parent, @Nullable Bundle state) {
        return inf.inflate(R.layout.fragment_home, parent, false);
    }

    @Override
    public void onResume() {
        super.onResume();
        render();
    }

    /** Блюдо на сегодня: ужин, иначе обед, иначе завтрак, иначе любое. */
    private Recipe todayRecipe(AppDatabase db) {
        List<MealPlan> plan = db.planDao().forDay(Ui.dayOfWeek());
        for (String type : new String[]{"d", "l", "b"}) {
            for (MealPlan m : plan) if (m.mealType.equals(type)) return db.recipeDao().byId(m.recipeId);
        }
        return db.recipeDao().all().get(0);
    }

    private void render() {
        View v = getView();
        if (v == null) return;
        AppDatabase db = App.db();
        long today = Ui.today();

        ((TextView) v.findViewById(R.id.sub)).setText(Ui.DAYS_FULL[Ui.dayOfWeek()] + ", "
                + LocalDate.now().format(DateTimeFormatter.ofPattern("d MMMM", Ui.RU)));

        ImageView theme = v.findViewById(R.id.theme);
        theme.setImageResource(Prefs.isDark(requireContext()) ? R.drawable.ic_sun : R.drawable.ic_moon);
        theme.setOnClickListener(x -> Prefs.toggleTheme(requireContext()));

        // Главная карточка
        Recipe r = todayRecipe(db);
        int stepCount = db.recipeDao().stepCount(r.id);
        DishImageView img = v.findViewById(R.id.heroImg);
        img.setImageResource(Ui.dish(requireContext(), r.image));
        ((TextView) v.findViewById(R.id.heroChip)).setText("Ужин · " + Ui.steps(stepCount));
        Anim.countUp(v.findViewById(R.id.heroMin), r.minutes);
        ((TextView) v.findViewById(R.id.heroTitle)).setText(r.title);
        ((TextView) v.findViewById(R.id.heroDesc)).setText(r.description);
        LinearLayout segs = v.findViewById(R.id.heroSegs);
        segs.removeAllViews();
        for (int i = 0; i < stepCount; i++) {
            View s = new View(requireContext());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Ui.dp(requireContext(), 30), ViewGroup.LayoutParams.MATCH_PARENT);
            lp.setMarginEnd(Ui.dp(requireContext(), 6));
            s.setBackgroundResource(i < 2 ? R.drawable.bg_seg_bar_on : R.drawable.bg_seg_bar);
            segs.addView(s, lp);
        }
        View hero = v.findViewById(R.id.hero);
        Anim.pressable(hero);
        hero.setOnClickListener(x -> Ui.openRecipe(requireActivity(), r.id, img));

        View start = v.findViewById(R.id.start);
        Anim.pressable(start);
        start.setOnClickListener(x -> {
            startActivity(new Intent(requireContext(), CookActivity.class).putExtra(CookActivity.EXTRA_ID, r.id));
            requireActivity().overridePendingTransition(R.anim.slide_up, R.anim.hold);
        });

        // Плитки-счётчики
        List<Chore> chores = db.houseDao().chores();
        int due = 0;
        for (Chore c : chores) if (c.lastDoneDay + c.everyDays <= today) due++;
        int spoil = 0;
        List<PantryItem> pantry = db.houseDao().pantry();
        for (PantryItem p : pantry) if (p.expiresDay - today <= 3) spoil++;
        tile(v, 1, due, "дел по дому сегодня", 4);
        tile(v, 2, db.shopDao().leftCount(), "купить в магазине", 3);
        tile(v, 3, spoil, "скоро испортится", 4);
        v.findViewById(R.id.allChores).setOnClickListener(x -> ((MainActivity) requireActivity()).goTab(4));

        // Дела на сегодня
        LinearLayout list = v.findViewById(R.id.chores);
        list.removeAllViews();
        LayoutInflater inf = getLayoutInflater();
        for (Chore c : chores) {
            if (c.lastDoneDay + c.everyDays > today) continue;
            View row = inf.inflate(R.layout.item_row, list, false);
            ((TextView) row.findViewById(R.id.title)).setText(c.name);
            TextView sub = row.findViewById(R.id.subtitle);
            sub.setText(c.zone);
            sub.setVisibility(View.VISIBLE);
            Ui.dayTag(row.findViewById(R.id.tag), c.lastDoneDay + c.everyDays - today);
            ImageView check = row.findViewById(R.id.check);
            check.setOnClickListener(x -> {
                markDone(db, c);
                check.setBackgroundResource(R.drawable.bg_check_on);
                check.setImageResource(R.drawable.ic_check);
                TextView t = row.findViewById(R.id.title);
                t.setPaintFlags(t.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                Anim.pop(check);
                ((MainActivity) requireActivity()).toast("Готово! Следующий раз через " + c.everyDays + " дн");
                row.postDelayed(() -> Anim.swipeOut(row, this::render), 500);
            });
            list.addView(row);
        }
        if (list.getChildCount() == 0) list.addView(emptyRow(inf, list, "Всё сделано. Можно отдыхать."));
        list.scheduleLayoutAnimation();

        // Холодильник: что скоро испортится
        LinearLayout pl = v.findViewById(R.id.pantry);
        pl.removeAllViews();
        for (PantryItem p : pantry) {
            if (p.expiresDay - today > 3) continue;
            View row = inf.inflate(R.layout.item_row, pl, false);
            row.findViewById(R.id.check).setVisibility(View.GONE);
            ((TextView) row.findViewById(R.id.title)).setText(p.name);
            TextView sub = row.findViewById(R.id.subtitle);
            sub.setText("до " + Ui.date(p.expiresDay));
            sub.setVisibility(View.VISIBLE);
            Ui.dayTag(row.findViewById(R.id.tag), p.expiresDay - today);
            pl.addView(row);
        }
        if (pl.getChildCount() == 0) pl.addView(emptyRow(inf, pl, "Ничего не горит."));
        pl.scheduleLayoutAnimation();
    }

    private void tile(View v, int i, int value, String text, int tab) {
        int id = getResources().getIdentifier("tile" + i, "id", requireContext().getPackageName());
        int nId = getResources().getIdentifier("tile" + i + "n", "id", requireContext().getPackageName());
        int tId = getResources().getIdentifier("tile" + i + "t", "id", requireContext().getPackageName());
        View tile = v.findViewById(id);
        Anim.countUp(v.findViewById(nId), value);
        ((TextView) v.findViewById(tId)).setText(text);
        Anim.pressable(tile);
        tile.setOnClickListener(x -> ((MainActivity) requireActivity()).goTab(tab));
    }

    static void markDone(AppDatabase db, Chore c) {
        c.lastDoneDay = Ui.today();
        db.houseDao().update(c);
        ChoreLog log = new ChoreLog();
        log.choreId = c.id;
        log.doneDay = c.lastDoneDay;
        db.houseDao().insert(log);
    }

    static View emptyRow(LayoutInflater inf, ViewGroup parent, String text) {
        View row = inf.inflate(R.layout.item_row, parent, false);
        row.findViewById(R.id.check).setVisibility(View.GONE);
        TextView t = row.findViewById(R.id.title);
        t.setText(text);
        t.setTextColor(t.getContext().getColor(R.color.mut));
        return row;
    }
}

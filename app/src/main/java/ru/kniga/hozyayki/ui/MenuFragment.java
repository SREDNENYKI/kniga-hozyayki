package ru.kniga.hozyayki.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import ru.kniga.hozyayki.App;
import ru.kniga.hozyayki.R;
import ru.kniga.hozyayki.data.AppDatabase;
import ru.kniga.hozyayki.data.IngredientLine;
import ru.kniga.hozyayki.data.ShopLogic;
import ru.kniga.hozyayki.data.entity.MealPlan;
import ru.kniga.hozyayki.data.entity.Recipe;
import ru.kniga.hozyayki.ui.widget.DishImageView;
import ru.kniga.hozyayki.util.Anim;
import ru.kniga.hozyayki.util.Ui;

/** Вкладка «Меню»: неделя, завтрак/обед/ужин на выбранный день, сборка списка покупок. */
public class MenuFragment extends Fragment {

    private static final String[][] MEALS = {{"b", "Завтрак"}, {"l", "Обед"}, {"d", "Ужин"}};
    private int selectedDay = Ui.dayOfWeek();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup parent, @Nullable Bundle state) {
        return inf.inflate(R.layout.fragment_menu, parent, false);
    }

    @Override
    public void onResume() {
        super.onResume();
        render();
    }

    private void render() {
        View v = getView();
        if (v == null) return;
        LocalDate monday = LocalDate.now().minusDays(Ui.dayOfWeek());
        DateTimeFormatter f = DateTimeFormatter.ofPattern("d MMM", Ui.RU);
        ((TextView) v.findViewById(R.id.sub)).setText(monday.format(f) + " — " + monday.plusDays(6).format(f));

        LinearLayout days = v.findViewById(R.id.days);
        days.removeAllViews();
        for (int i = 0; i < 7; i++) {
            View d = getLayoutInflater().inflate(R.layout.item_day, days, false);
            ((TextView) d.findViewById(R.id.name)).setText(Ui.DAYS_SHORT[i]);
            ((TextView) d.findViewById(R.id.num)).setText(String.valueOf(monday.plusDays(i).getDayOfMonth()));
            boolean has = !App.db().planDao().forDay(i).isEmpty();
            d.findViewById(R.id.dot).setVisibility(has ? View.VISIBLE : View.INVISIBLE);
            final int day = i;
            d.setOnClickListener(x -> {
                selectedDay = day;
                paintDays(days);
                renderMeals(v);
            });
            days.addView(d);
        }
        paintDays(days);
        renderMeals(v);

        View build = v.findViewById(R.id.build);
        Anim.pressable(build);
        build.setOnClickListener(x -> buildShoppingList());
    }

    /** Выбранный день — лаймовый и чуть приподнят. */
    private void paintDays(LinearLayout days) {
        for (int i = 0; i < days.getChildCount(); i++) {
            View d = days.getChildAt(i);
            boolean on = i == selectedDay;
            d.setBackgroundResource(on ? R.drawable.bg_tile_lime : R.drawable.bg_card);
            int ink = ContextCompat.getColor(requireContext(), on ? R.color.on_lime : R.color.ink);
            int mut = ContextCompat.getColor(requireContext(), on ? R.color.on_lime : R.color.mut);
            ((TextView) d.findViewById(R.id.num)).setTextColor(ink);
            ((TextView) d.findViewById(R.id.name)).setTextColor(mut);
            d.animate().translationY(on ? -Ui.dp(requireContext(), 4) : 0).setDuration(250).start();
            if (on) Anim.pop(d);
        }
    }

    private void renderMeals(View v) {
        LinearLayout meals = v.findViewById(R.id.meals);
        meals.removeAllViews();
        List<MealPlan> plan = App.db().planDao().forDay(selectedDay);
        for (String[] meal : MEALS) {
            Recipe r = null;
            for (MealPlan m : plan) if (m.mealType.equals(meal[0])) r = App.db().recipeDao().byId(m.recipeId);
            View row = getLayoutInflater().inflate(R.layout.item_meal, meals, false);
            ((TextView) row.findViewById(R.id.type)).setText(meal[1]);
            TextView title = row.findViewById(R.id.title);
            TextView min = row.findViewById(R.id.minutes);
            if (r != null) {
                DishImageView thumb = row.findViewById(R.id.thumb);
                thumb.setImageResource(Ui.dish(requireContext(), r.image));
                thumb.setFocus(0.85f, 1.8f);
                row.findViewById(R.id.empty).setVisibility(View.GONE);
                title.setText(r.title);
                min.setText(r.minutes + " мин");
            } else {
                row.findViewById(R.id.thumbCard).setVisibility(View.INVISIBLE);
                title.setText("Выбрать блюдо");
                title.setTextColor(ContextCompat.getColor(requireContext(), R.color.mut));
                min.setVisibility(View.GONE);
            }
            Anim.pressable(row);
            row.setOnClickListener(x -> pickRecipe(meal));
            meals.addView(row);
        }
        meals.scheduleLayoutAnimation();
    }

    /** Нижняя шторка со списком рецептов. */
    private void pickRecipe(String[] meal) {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        NestedScrollView scroll = new NestedScrollView(requireContext());
        LinearLayout box = new LinearLayout(requireContext());
        box.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(requireContext(), 18);
        box.setPadding(p, p, p, p);
        scroll.addView(box);

        TextView sub = new TextView(requireContext());
        sub.setText(Ui.DAYS_FULL[selectedDay] + " · " + meal[1]);
        sub.setTextColor(ContextCompat.getColor(requireContext(), R.color.mut));
        box.addView(sub);
        TextView h = new TextView(requireContext(), null, 0, R.style.Disp);
        h.setText("Что готовим?");
        h.setTextSize(26);
        h.setPadding(0, Ui.dp(requireContext(), 6), 0, Ui.dp(requireContext(), 14));
        box.addView(h);

        for (Recipe r : App.db().recipeDao().all()) {
            View row = getLayoutInflater().inflate(R.layout.item_pick, box, false);
            DishImageView t = row.findViewById(R.id.thumb);
            t.setImageResource(Ui.dish(requireContext(), r.image));
            t.setFocus(0.85f, 1.8f);
            ((TextView) row.findViewById(R.id.title)).setText(r.title);
            ((TextView) row.findViewById(R.id.minutes)).setText(r.minutes + " мин");
            row.setOnClickListener(x -> {
                MealPlan m = new MealPlan();
                m.dayOfWeek = selectedDay;
                m.mealType = meal[0];
                m.recipeId = r.id;
                App.db().planDao().put(m);
                dialog.dismiss();
                render();
            });
            box.addView(row);
        }
        View clear = HomeFragment.emptyRow(getLayoutInflater(), box, "Оставить пустым");
        clear.setOnClickListener(x -> {
            App.db().planDao().clear(selectedDay, meal[0]);
            dialog.dismiss();
            render();
        });
        box.addView(clear);
        dialog.setContentView(scroll);
        dialog.show();
    }

    /** Собирает продукты всех блюд недели в список покупок. */
    private void buildShoppingList() {
        AppDatabase db = App.db();
        List<IngredientLine> all = new ArrayList<>();
        for (MealPlan m : db.planDao().all()) all.addAll(db.recipeDao().ingredients(m.recipeId));
        MainActivity main = (MainActivity) requireActivity();
        if (all.isEmpty()) {
            main.toast("Сначала выбери блюда на неделю");
            return;
        }
        int added = ShopLogic.addIngredients(db, all, 1.0);
        main.updateBadge();
        main.toast("Добавлено в покупки: " + added);
        getView().postDelayed(() -> main.goTab(3), 450);
    }
}

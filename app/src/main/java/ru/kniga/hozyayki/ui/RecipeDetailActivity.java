package ru.kniga.hozyayki.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;

import java.util.List;

import ru.kniga.hozyayki.App;
import ru.kniga.hozyayki.R;
import ru.kniga.hozyayki.data.AppDatabase;
import ru.kniga.hozyayki.data.IngredientLine;
import ru.kniga.hozyayki.data.ShopLogic;
import ru.kniga.hozyayki.data.entity.MealPlan;
import ru.kniga.hozyayki.data.entity.Recipe;
import ru.kniga.hozyayki.data.entity.RecipeStep;
import ru.kniga.hozyayki.ui.widget.DishImageView;
import ru.kniga.hozyayki.util.Anim;
import ru.kniga.hozyayki.util.Ui;

/** Экран рецепта: большое фото, время, пересчёт порций, продукты и шаги. */
public class RecipeDetailActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "recipe_id";
    private Recipe recipe;
    private List<IngredientLine> ingredients;
    private int servings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe);
        AppDatabase db = App.db();
        recipe = db.recipeDao().byId(getIntent().getLongExtra(EXTRA_ID, 1));
        ingredients = db.recipeDao().ingredients(recipe.id);
        List<RecipeStep> steps = db.recipeDao().steps(recipe.id);
        servings = recipe.servings;

        DishImageView hero = findViewById(R.id.hero);
        ViewCompat.setTransitionName(hero, "dish"); // картинка «прилетает» из карточки
        hero.setImageResource(Ui.dish(this, recipe.image));

        ((TextView) findViewById(R.id.kicker)).setText(db.recipeDao().categoryName(recipe.categoryId) + " · " + Ui.steps(steps.size()));
        ((TextView) findViewById(R.id.minutes)).setText(String.valueOf(recipe.minutes));
        ((TextView) findViewById(R.id.title)).setText(recipe.title);
        ((TextView) findViewById(R.id.desc)).setText(recipe.description);

        // Текст на фото поднимается чуть позже картинки
        View heroText = findViewById(R.id.heroText);
        heroText.setAlpha(0f);
        heroText.setTranslationY(Ui.dp(this, 40));
        heroText.animate().alpha(1f).translationY(0f).setStartDelay(280).setDuration(600)
                .setInterpolator(new DecelerateInterpolator(2f)).start();

        findViewById(R.id.minus).setOnClickListener(x -> changeServings(-1, x));
        findViewById(R.id.plus).setOnClickListener(x -> changeServings(1, x));
        renderIngredients();

        LinearLayout box = findViewById(R.id.steps);
        for (RecipeStep s : steps) {
            View row = getLayoutInflater().inflate(R.layout.item_step, box, false);
            ((TextView) row.findViewById(R.id.num)).setText(String.format(Ui.RU, "%02d", s.position));
            ((TextView) row.findViewById(R.id.title)).setText(s.title);
            ((TextView) row.findViewById(R.id.text)).setText(s.text);
            if (s.timerMinutes > 0) {
                TextView t = row.findViewById(R.id.timer);
                t.setText(s.timerMinutes + " мин");
                t.setVisibility(View.VISIBLE);
            }
            box.addView(row);
        }

        findViewById(R.id.back).setOnClickListener(x -> supportFinishAfterTransition());
        ImageView fav = findViewById(R.id.fav);
        paintFav(fav);
        fav.setOnClickListener(x -> {
            recipe.favorite = !recipe.favorite;
            db.recipeDao().update(recipe);
            paintFav(fav);
            Anim.pop(fav);
        });

        View toMenu = findViewById(R.id.toMenu);
        Anim.pressable(toMenu);
        toMenu.setOnClickListener(x -> {
            MealPlan m = new MealPlan();
            m.dayOfWeek = Ui.dayOfWeek();
            m.mealType = "d";
            m.recipeId = recipe.id;
            db.planDao().put(m);
            Toast.makeText(this, "На ужин сегодня", Toast.LENGTH_SHORT).show();
        });
        View toShop = findViewById(R.id.toShop);
        Anim.pressable(toShop);
        toShop.setOnClickListener(x -> {
            ShopLogic.addIngredients(db, ingredients, (double) servings / recipe.servings);
            Toast.makeText(this, "Продукты в списке покупок", Toast.LENGTH_SHORT).show();
        });
        View cook = findViewById(R.id.cook);
        Anim.pressable(cook);
        cook.setOnClickListener(x -> {
            startActivity(new Intent(this, CookActivity.class).putExtra(CookActivity.EXTRA_ID, recipe.id));
            overridePendingTransition(R.anim.slide_up, R.anim.hold);
        });

        // Нижняя панель выезжает снизу
        View bar = findViewById(R.id.bar);
        bar.setTranslationY(Ui.dp(this, 120));
        bar.animate().translationY(0).setStartDelay(350).setDuration(500).setInterpolator(new DecelerateInterpolator(2f)).start();
    }

    private void paintFav(ImageView fav) {
        if (recipe.favorite) {
            fav.setImageResource(R.drawable.ic_heart_fill);
            fav.clearColorFilter();
        } else {
            fav.setImageResource(R.drawable.ic_heart);
            fav.setColorFilter(0xFFFFFFFF);
        }
    }

    private void changeServings(int delta, View button) {
        servings = Math.max(1, servings + delta);
        Anim.pop(button);
        TextView s = findViewById(R.id.servings);
        s.setText(String.valueOf(servings));
        Anim.pop(s);
        renderIngredients();
    }

    /** Количества пересчитываются пропорционально порциям. */
    private void renderIngredients() {
        ((TextView) findViewById(R.id.servings)).setText(String.valueOf(servings));
        LinearLayout box = findViewById(R.id.ings);
        box.removeAllViews();
        double k = (double) servings / recipe.servings;
        for (IngredientLine l : ingredients) {
            View row = getLayoutInflater().inflate(R.layout.item_ingredient, box, false);
            ((TextView) row.findViewById(R.id.name)).setText(l.name);
            TextView a = row.findViewById(R.id.amount);
            a.setText(Ui.num(l.amount * k) + " " + l.unit);
            a.setAlpha(0f);
            a.setTranslationY(Ui.dp(this, 6));
            a.animate().alpha(1f).translationY(0).setDuration(300).start();
            box.addView(row);
        }
    }
}

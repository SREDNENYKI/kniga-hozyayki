package ru.kniga.hozyayki.ui;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.RelativeSizeSpan;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import ru.kniga.hozyayki.App;
import ru.kniga.hozyayki.R;
import ru.kniga.hozyayki.data.entity.Recipe;
import ru.kniga.hozyayki.data.entity.RecipeStep;
import ru.kniga.hozyayki.ui.widget.DishImageView;
import ru.kniga.hozyayki.util.Anim;
import ru.kniga.hozyayki.util.Ui;

/**
 * Режим готовки: по одному шагу на экран, огромный таймер, кнопки «Пауза» и «Дальше».
 * Экран не гаснет, пока открыт.
 */
public class CookActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "recipe_id";
    private List<RecipeStep> steps;
    private final List<LinearProgressIndicator> bars = new ArrayList<>();
    private int index;
    private CountDownTimer timer;
    private long leftMs, totalMs;
    private boolean running;

    private TextView big, title, text;
    private MaterialButton left, right;
    private View content;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cook);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        Recipe r = App.db().recipeDao().byId(getIntent().getLongExtra(EXTRA_ID, 1));
        steps = App.db().recipeDao().steps(r.id);
        DishImageView img = findViewById(R.id.img);
        img.setImageResource(Ui.dish(this, r.image));
        img.setFocus(0.7f, 1f);

        big = findViewById(R.id.big);
        title = findViewById(R.id.title);
        text = findViewById(R.id.text);
        left = findViewById(R.id.left);
        right = findViewById(R.id.right);
        content = findViewById(R.id.content);

        // Полоски шагов сверху, как в историях
        LinearLayout box = findViewById(R.id.bars);
        for (int i = 0; i < steps.size(); i++) {
            LinearProgressIndicator p = new LinearProgressIndicator(this);
            p.setMax(1000);
            p.setTrackThickness(Ui.dp(this, 4));
            p.setTrackCornerRadius(Ui.dp(this, 2));
            p.setIndicatorColor(ContextCompat.getColor(this, R.color.lime));
            p.setTrackColor(0x33FFFFFF);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
            if (i > 0) lp.setMarginStart(Ui.dp(this, 5));
            box.addView(p, lp);
            bars.add(p);
        }

        findViewById(R.id.close).setOnClickListener(x -> finish());
        left.setOnClickListener(x -> onLeft());
        right.setOnClickListener(x -> next());
        Anim.pressable(left);
        Anim.pressable(right);
        show(0, 1);
    }

    private void show(int i, int direction) {
        stopTimer();
        index = i;
        RecipeStep s = steps.get(i);
        for (int k = 0; k < bars.size(); k++) bars.get(k).setProgressCompat(k < i ? 1000 : 0, false);

        // Новый шаг въезжает сбоку
        content.setAlpha(0f);
        content.setTranslationX(Ui.dp(this, 50) * direction);
        content.animate().alpha(1f).translationX(0).setDuration(450).setInterpolator(new DecelerateInterpolator(2f)).start();

        title.setText(s.title);
        text.setText(s.text);
        right.setText(i == steps.size() - 1 ? "Готово" : "Дальше");

        if (s.timerMinutes > 0) {
            totalMs = leftMs = s.timerMinutes * 60_000L;
            updateBig();
            left.setText("Пауза");
            startTimer();
        } else {
            totalMs = leftMs = 0;
            String main = String.format(Locale.ROOT, "%02d", i + 1);
            SpannableString sp = new SpannableString(main + "/" + String.format(Locale.ROOT, "%02d", steps.size()));
            sp.setSpan(new RelativeSizeSpan(0.3f), main.length(), sp.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            big.setText(sp);
            bars.get(i).setProgressCompat(1000, true);
            left.setText(i > 0 ? "Назад" : "Закрыть");
        }
    }

    private void startTimer() {
        running = true;
        timer = new CountDownTimer(leftMs, 250) {
            @Override
            public void onTick(long ms) {
                leftMs = ms;
                updateBig();
                bars.get(index).setProgressCompat((int) (1000 * (1 - (double) ms / totalMs)), true);
            }

            @Override
            public void onFinish() {
                leftMs = 0;
                running = false;
                updateBig();
                bars.get(index).setProgressCompat(1000, true);
                left.setText("Готово");
                Anim.pop(big);
                Toast.makeText(CookActivity.this, "Таймер: " + steps.get(index).title, Toast.LENGTH_LONG).show();
            }
        }.start();
    }

    private void stopTimer() {
        if (timer != null) timer.cancel();
        timer = null;
        running = false;
    }

    private void updateBig() {
        long sec = (leftMs + 999) / 1000;
        big.setText(String.format(Locale.ROOT, "%02d:%02d", sec / 60, sec % 60));
    }

    private void onLeft() {
        if (totalMs == 0) { // шаг без таймера: «Назад»
            if (index > 0) show(index - 1, -1);
            else finish();
        } else if (leftMs == 0) {
            next();
        } else if (running) {
            stopTimer();
            left.setText("Продолжить");
        } else {
            left.setText("Пауза");
            startTimer();
        }
    }

    private void next() {
        if (index >= steps.size() - 1) {
            Toast.makeText(this, "Приятного аппетита!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            show(index + 1, 1);
        }
    }

    @Override
    public void finish() {
        stopTimer();
        super.finish();
        overridePendingTransition(R.anim.hold, R.anim.slide_down);
    }
}

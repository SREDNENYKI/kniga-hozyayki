package ru.kniga.hozyayki.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;

import ru.kniga.hozyayki.App;
import ru.kniga.hozyayki.R;

/** Главный экран: нижнее меню из 5 вкладок, вкладки — это фрагменты. */
public class MainActivity extends AppCompatActivity {

    private static final int[] TAB_IDS = {R.id.nav_home, R.id.nav_recipes, R.id.nav_menu, R.id.nav_shop, R.id.nav_house};
    private BottomNavigationView nav;
    private int current = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        nav = findViewById(R.id.nav);
        nav.setOnItemSelectedListener(item -> {
            show(indexOf(item.getItemId()));
            return true;
        });
        nav.setOnItemReselectedListener(item -> { /* повторное нажатие — ничего не делаем */ });

        if (savedInstanceState == null) {
            show(0);
        } else {
            current = savedInstanceState.getInt("tab", 0);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("tab", current);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateBadge();
    }

    private int indexOf(int itemId) {
        for (int i = 0; i < TAB_IDS.length; i++) if (TAB_IDS[i] == itemId) return i;
        return 0;
    }

    private Fragment create(int index) {
        switch (index) {
            case 1: return new RecipesFragment();
            case 2: return new MenuFragment();
            case 3: return new ShopFragment();
            case 4: return new HouseFragment();
            default: return new HomeFragment();
        }
    }

    /** Переход между вкладками: новая вкладка въезжает с той стороны, куда нажали. */
    private void show(int index) {
        FragmentTransaction t = getSupportFragmentManager().beginTransaction();
        if (current >= 0 && index > current) t.setCustomAnimations(R.anim.enter_right, R.anim.exit_left);
        else if (current >= 0 && index < current) t.setCustomAnimations(R.anim.enter_left, R.anim.exit_right);
        t.replace(R.id.container, create(index)).commit();
        current = index;
    }

    /** Переключить вкладку из кода (например, после «Собрать список покупок»). */
    public void goTab(int index) {
        nav.setSelectedItemId(TAB_IDS[index]);
    }

    /** Красный значок с числом некупленных продуктов на вкладке «Покупки». */
    public void updateBadge() {
        int n = App.db().shopDao().leftCount();
        BadgeDrawable b = nav.getOrCreateBadge(R.id.nav_shop);
        b.setBackgroundColor(ContextCompat.getColor(this, R.color.danger));
        b.setBadgeTextColor(0xFFFFFFFF);
        b.setNumber(n);
        b.setVisible(n > 0);
    }

    /** Лаймовое всплывающее сообщение над нижним меню. */
    public void toast(String text) {
        Snackbar s = Snackbar.make(findViewById(R.id.container), text, Snackbar.LENGTH_SHORT);
        s.setAnchorView(nav);
        s.setBackgroundTint(ContextCompat.getColor(this, R.color.lime));
        s.setTextColor(ContextCompat.getColor(this, R.color.on_lime));
        s.show();
    }
}

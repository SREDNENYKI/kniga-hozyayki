package ru.kniga.hozyayki.ui;

import android.graphics.Paint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.progressindicator.CircularProgressIndicator;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ru.kniga.hozyayki.App;
import ru.kniga.hozyayki.R;
import ru.kniga.hozyayki.data.ShopLogic;
import ru.kniga.hozyayki.data.entity.Department;
import ru.kniga.hozyayki.data.entity.ShoppingItem;
import ru.kniga.hozyayki.util.Anim;
import ru.kniga.hozyayki.util.Ui;

/** Вкладка «Покупки»: прогресс, добавление, список по отделам магазина. */
public class ShopFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup parent, @Nullable Bundle state) {
        return inf.inflate(R.layout.fragment_shop, parent, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle state) {
        ((TextView) v.findViewById(R.id.sub)).setText("Список");
        EditText input = v.findViewById(R.id.addText);
        View add = v.findViewById(R.id.addBtn);
        Runnable doAdd = () -> {
            String name = input.getText().toString().trim();
            if (name.isEmpty()) return;
            ShopLogic.addManual(App.db(), name);
            input.setText("");
            Anim.pop(add);
            ((MainActivity) requireActivity()).toast("Добавлено: " + name);
            render(true);
        };
        add.setOnClickListener(x -> doAdd.run());
        input.setOnEditorActionListener((tv, action, e) -> {
            if (action == EditorInfo.IME_ACTION_DONE) {
                doAdd.run();
                return true;
            }
            return false;
        });
        v.findViewById(R.id.clear).setOnClickListener(x -> {
            int n = App.db().shopDao().clearBought();
            ((MainActivity) requireActivity()).toast(n > 0 ? "Убрано: " + n : "Купленного нет");
            render(true);
        });
        Anim.pressable(v.findViewById(R.id.clear));
    }

    @Override
    public void onResume() {
        super.onResume();
        render(true);
    }

    private void render(boolean animate) {
        View v = getView();
        if (v == null) return;
        progress(v);
        ((MainActivity) requireActivity()).updateBadge();

        Map<Long, String> depts = new HashMap<>();
        for (Department d : App.db().recipeDao().departments()) depts.put(d.id, d.name);

        LinearLayout list = v.findViewById(R.id.list);
        list.removeAllViews();
        LayoutInflater inf = getLayoutInflater();
        List<ShoppingItem> items = App.db().shopDao().all(); // уже отсортированы по отделу
        long lastDept = -1;
        for (ShoppingItem it : items) {
            if (it.departmentId != lastDept) {
                TextView label = (TextView) inf.inflate(R.layout.item_label, list, false);
                label.setText(depts.get(it.departmentId));
                list.addView(label);
                lastDept = it.departmentId;
            }
            list.addView(row(inf, list, it));
        }
        if (items.isEmpty()) list.addView(HomeFragment.emptyRow(inf, list, "Пусто. Добавь вручную или собери из меню."));
        if (animate) list.scheduleLayoutAnimation();
    }

    private View row(LayoutInflater inf, ViewGroup parent, ShoppingItem it) {
        View row = inf.inflate(R.layout.item_row, parent, false);
        TextView title = row.findViewById(R.id.title);
        title.setText(it.name);
        TextView right = row.findViewById(R.id.right);
        if (it.amount != null) {
            right.setText(Ui.num(it.amount) + " " + it.unit);
            right.setVisibility(View.VISIBLE);
        }
        ImageView check = row.findViewById(R.id.check);
        View del = row.findViewById(R.id.delete);
        del.setVisibility(View.VISIBLE);
        paint(row, check, title, it.bought);

        check.setOnClickListener(x -> {
            it.bought = !it.bought;
            App.db().shopDao().update(it);
            paint(row, check, title, it.bought);
            Anim.pop(check);
            View v = getView();
            if (v != null) progress(v);
            ((MainActivity) requireActivity()).updateBadge();
        });
        del.setOnClickListener(x -> Anim.swipeOut(row, () -> {
            App.db().shopDao().delete(it);
            render(false);
        }));
        return row;
    }

    private void paint(View row, ImageView check, TextView title, boolean done) {
        check.setBackgroundResource(done ? R.drawable.bg_check_on : R.drawable.bg_check);
        check.setImageResource(done ? R.drawable.ic_check : 0);
        title.setPaintFlags(done ? title.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG
                : title.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
        title.setAlpha(done ? 0.5f : 1f);
    }

    /** Большая цифра «куплено N/M» и кольцо прогресса. */
    private void progress(View v) {
        int total = App.db().shopDao().totalCount();
        int done = total - App.db().shopDao().leftCount();
        ((TextView) v.findViewById(R.id.count)).setText(done + "/" + total);
        CircularProgressIndicator ring = v.findViewById(R.id.ring);
        ring.setProgressCompat(total == 0 ? 0 : done * 100 / total, true);
    }
}

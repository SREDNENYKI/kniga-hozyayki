package ru.kniga.hozyayki.ui;

import android.graphics.Paint;
import android.os.Bundle;
import android.transition.TransitionManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import ru.kniga.hozyayki.App;
import ru.kniga.hozyayki.R;
import ru.kniga.hozyayki.data.entity.Chore;
import ru.kniga.hozyayki.data.entity.PantryItem;
import ru.kniga.hozyayki.data.entity.Tip;
import ru.kniga.hozyayki.util.Anim;
import ru.kniga.hozyayki.util.Ui;

/** Вкладка «Дом»: уборка, кладовая со сроками годности, советы. */
public class HouseFragment extends Fragment {

    private int section = 0; // 0 уборка, 1 кладовая, 2 советы
    private final int[] segIds = {R.id.seg0, R.id.seg1, R.id.seg2};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup parent, @Nullable Bundle state) {
        return inf.inflate(R.layout.fragment_house, parent, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle state) {
        ((TextView) v.findViewById(R.id.sub)).setText("Уборка, кладовая, советы");
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            v.findViewById(segIds[i]).setOnClickListener(x -> {
                section = idx;
                render(true);
            });
        }
        v.findViewById(R.id.fab).setOnClickListener(x -> addPantryDialog());
    }

    @Override
    public void onResume() {
        super.onResume();
        render(true);
    }

    private void render(boolean animate) {
        View v = getView();
        if (v == null) return;
        for (int i = 0; i < 3; i++) {
            TextView s = v.findViewById(segIds[i]);
            boolean on = i == section;
            s.setBackgroundResource(on ? R.drawable.bg_seg_on : 0);
            s.setTextColor(ContextCompat.getColor(requireContext(), on ? R.color.on_lime : R.color.mut));
        }
        View fab = v.findViewById(R.id.fab);
        if (section == 1) {
            if (fab.getVisibility() != View.VISIBLE) {
                fab.setVisibility(View.VISIBLE);
                Anim.pop(fab);
            }
        } else {
            fab.setVisibility(View.GONE);
        }

        LinearLayout list = v.findViewById(R.id.list);
        list.removeAllViews();
        if (section == 0) chores(list);
        else if (section == 1) pantry(list);
        else tips(list);
        if (animate) list.scheduleLayoutAnimation();
    }

    private void chores(LinearLayout list) {
        long today = Ui.today();
        for (Chore c : App.db().houseDao().chores()) {
            View row = getLayoutInflater().inflate(R.layout.item_row, list, false);
            TextView title = row.findViewById(R.id.title);
            title.setText(c.name);
            TextView sub = row.findViewById(R.id.subtitle);
            int times = App.db().houseDao().timesDone(c.id);
            sub.setText(c.zone + " · раз в " + c.everyDays + " дн · сделано " + times + " раз");
            sub.setVisibility(View.VISIBLE);
            Ui.dayTag(row.findViewById(R.id.tag), c.lastDoneDay + c.everyDays - today);
            ImageView check = row.findViewById(R.id.check);
            check.setOnClickListener(x -> {
                HomeFragment.markDone(App.db(), c);
                check.setBackgroundResource(R.drawable.bg_check_on);
                check.setImageResource(R.drawable.ic_check);
                title.setPaintFlags(title.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                Anim.pop(check);
                ((MainActivity) requireActivity()).toast("Готово! Следующий раз через " + c.everyDays + " дн");
                row.postDelayed(() -> render(false), 650);
            });
            list.addView(row);
        }
    }

    private void pantry(LinearLayout list) {
        long today = Ui.today();
        for (PantryItem p : App.db().houseDao().pantry()) {
            View row = getLayoutInflater().inflate(R.layout.item_row, list, false);
            row.findViewById(R.id.check).setVisibility(View.GONE);
            ((TextView) row.findViewById(R.id.title)).setText(p.name);
            TextView sub = row.findViewById(R.id.subtitle);
            sub.setText(App.db().houseDao().storageName(p.storageId) + " · до " + Ui.date(p.expiresDay));
            sub.setVisibility(View.VISIBLE);
            Ui.dayTag(row.findViewById(R.id.tag), p.expiresDay - today);
            View del = row.findViewById(R.id.delete);
            del.setVisibility(View.VISIBLE);
            del.setOnClickListener(x -> Anim.swipeOut(row, () -> {
                App.db().houseDao().delete(p);
                render(false);
            }));
            list.addView(row);
        }
    }

    private void tips(LinearLayout list) {
        String lastSection = null;
        for (Tip t : App.db().houseDao().tips()) {
            if (!t.section.equals(lastSection)) {
                TextView label = (TextView) getLayoutInflater().inflate(R.layout.item_label, list, false);
                label.setText(t.section);
                list.addView(label);
                lastSection = t.section;
            }
            View card = getLayoutInflater().inflate(R.layout.item_tip, list, false);
            ((TextView) card.findViewById(R.id.title)).setText(t.title);
            TextView body = card.findViewById(R.id.body);
            body.setText(t.body);
            View plus = card.findViewById(R.id.plus);
            card.setOnClickListener(x -> {
                // Плавно раскрываем карточку: TransitionManager сам анимирует изменение размера
                TransitionManager.beginDelayedTransition((ViewGroup) list.getParent());
                boolean open = body.getVisibility() != View.VISIBLE;
                body.setVisibility(open ? View.VISIBLE : View.GONE);
                plus.animate().rotation(open ? 45 : 0).setDuration(300).start();
            });
            list.addView(card);
        }
    }

    private void addPantryDialog() {
        View form = getLayoutInflater().inflate(R.layout.dialog_pantry, null, false);
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Новый продукт")
                .setView(form)
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Добавить", (d, w) -> {
                    String name = ((EditText) form.findViewById(R.id.name)).getText().toString().trim();
                    String days = ((EditText) form.findViewById(R.id.days)).getText().toString().trim();
                    if (name.isEmpty()) return;
                    PantryItem p = new PantryItem();
                    p.name = name;
                    p.storageId = 1; // холодильник
                    p.expiresDay = Ui.today() + (days.isEmpty() ? 7 : Integer.parseInt(days));
                    App.db().houseDao().insert(p);
                    render(true);
                })
                .show();
    }
}

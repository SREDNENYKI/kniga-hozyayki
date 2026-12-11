package ru.kniga.hozyayki.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import ru.kniga.hozyayki.App;
import ru.kniga.hozyayki.R;
import ru.kniga.hozyayki.data.entity.Category;
import ru.kniga.hozyayki.data.entity.Recipe;
import ru.kniga.hozyayki.ui.widget.DishImageView;
import ru.kniga.hozyayki.util.Anim;
import ru.kniga.hozyayki.util.Ui;

/** Вкладка «Рецепты»: поиск, фильтр по категориям, сетка карточек. */
public class RecipesFragment extends Fragment {

    private static final long FAVORITES = -1;
    private long categoryId = 0; // 0 — все, -1 — избранное
    private String query = "";
    private final List<Recipe> items = new ArrayList<>();
    private Adapter adapter;
    private RecyclerView list;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup parent, @Nullable Bundle state) {
        return inf.inflate(R.layout.fragment_recipes, parent, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle state) {
        list = v.findViewById(R.id.list);
        list.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        adapter = new Adapter();
        list.setAdapter(adapter);

        EditText search = v.findViewById(R.id.search);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                query = s.toString().trim();
                reload(false);
            }
        });
        buildChips(v);
    }

    @Override
    public void onResume() {
        super.onResume();
        View v = getView();
        if (v != null) {
            ((TextView) v.findViewById(R.id.sub)).setText(App.db().recipeDao().count() + " рецептов");
        }
        reload(true);
    }

    private void buildChips(View v) {
        LinearLayout chips = v.findViewById(R.id.chips);
        chips.removeAllViews();
        List<Object[]> all = new ArrayList<>();
        all.add(new Object[]{0L, "Все"});
        all.add(new Object[]{FAVORITES, "Избранное"});
        for (Category c : App.db().recipeDao().categories()) all.add(new Object[]{c.id, c.name});
        for (Object[] c : all) {
            TextView chip = new TextView(requireContext());
            chip.setText((String) c[1]);
            chip.setTextSize(13);
            chip.setTypeface(chip.getTypeface(), android.graphics.Typeface.BOLD);
            int p = Ui.dp(requireContext(), 15), pv = Ui.dp(requireContext(), 10);
            chip.setPadding(p, pv, p, pv);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd(Ui.dp(requireContext(), 8));
            chip.setTag(c[0]);
            chip.setOnClickListener(x -> {
                categoryId = (Long) x.getTag();
                paintChips(chips);
                Anim.pop(x);
                reload(true);
            });
            chips.addView(chip, lp);
        }
        paintChips(chips);
    }

    private void paintChips(LinearLayout chips) {
        for (int i = 0; i < chips.getChildCount(); i++) {
            TextView c = (TextView) chips.getChildAt(i);
            boolean on = ((Long) c.getTag()) == categoryId;
            c.setBackgroundResource(on ? R.drawable.bg_chip_on : R.drawable.bg_chip);
            c.setTextColor(ContextCompat.getColor(requireContext(), on ? R.color.on_lime : R.color.mut));
        }
    }

    private void reload(boolean animate) {
        long cat = categoryId > 0 ? categoryId : 0;
        int fav = categoryId == FAVORITES ? 1 : 0;
        items.clear();
        items.addAll(App.db().recipeDao().search(query, cat, fav));
        adapter.notifyDataSetChanged();
        if (animate) list.scheduleLayoutAnimation();
    }

    /** Адаптер сетки рецептов. */
    private class Adapter extends RecyclerView.Adapter<Holder> {
        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
            return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recipe, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull Holder h, int pos) {
            Recipe r = items.get(pos);
            h.img.setImageResource(Ui.dish(requireContext(), r.image));
            h.minutes.setText(String.valueOf(r.minutes));
            h.title.setText(r.title);
            paintFav(h.fav, r.favorite);
            h.card.setOnClickListener(x -> Ui.openRecipe(requireActivity(), r.id, h.img));
            h.fav.setOnClickListener(x -> {
                r.favorite = !r.favorite;
                App.db().recipeDao().update(r);
                paintFav(h.fav, r.favorite);
                Anim.pop(h.fav);
                ((MainActivity) requireActivity()).toast(r.favorite ? "В избранном" : "Убрано из избранного");
                if (categoryId == FAVORITES) list.postDelayed(() -> reload(false), 300);
            });
        }

        @Override
        public int getItemCount() {
            return items.size();
        }
    }

    private static void paintFav(ImageView fav, boolean on) {
        if (on) {
            fav.setImageResource(R.drawable.ic_heart_fill);
            fav.clearColorFilter();
        } else {
            fav.setImageResource(R.drawable.ic_heart);
            fav.setColorFilter(0xFFFFFFFF);
        }
    }

    private static class Holder extends RecyclerView.ViewHolder {
        final View card;
        final DishImageView img;
        final TextView minutes, title;
        final ImageView fav;

        Holder(View v) {
            super(v);
            card = v.findViewById(R.id.card);
            img = v.findViewById(R.id.img);
            minutes = v.findViewById(R.id.minutes);
            title = v.findViewById(R.id.title);
            fav = v.findViewById(R.id.fav);
            Anim.pressable(card);
        }
    }
}

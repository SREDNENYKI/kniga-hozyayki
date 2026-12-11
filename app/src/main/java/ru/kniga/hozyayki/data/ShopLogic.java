package ru.kniga.hozyayki.data;

import java.util.List;
import java.util.Locale;

import ru.kniga.hozyayki.data.entity.ShoppingItem;

/** Логика списка покупок: добавление продуктов из рецептов и угадывание отдела. */
public final class ShopLogic {
    private ShopLogic() {}

    /** Отделы в порядке, как их заводит Seed: id 1..7. */
    private static final String[][] KEYWORDS = {
            {"картоф", "морков", "лук", "чеснок", "свекл", "капуст", "помидор", "черри", "огур", "банан", "яблок", "лимон", "зелень", "укроп", "перец", "гриб", "шампин", "руккол", "салат"},
            {"молок", "сливк", "творог", "сыр", "сметан", "кефир", "йогурт", "яйц"},
            {"кур", "говяд", "свин", "фарш", "рыб", "филе", "бекон"},
            {"мук", "сахар", "соль", "рис", "греч", "паст", "спагет", "хлопь", "масло", "соус", "томатн", "специ", "сода", "разрыхл", "мёд", "мед"},
            {"хлеб", "батон", "лаваш"},
            {"губк", "средств", "мыл", "порош", "бумаг", "пакет"}
    };

    public static long guessDepartment(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        for (int i = 0; i < KEYWORDS.length; i++) {
            for (String k : KEYWORDS[i]) {
                if (n.contains(k)) return i + 1;
            }
        }
        return 7; // «Другое»
    }

    /**
     * Добавляет продукты в список. Если такой продукт уже есть и не куплен, количество складывается.
     * @param k коэффициент порций (2.0 — в два раза больше)
     * @return сколько новых строк появилось
     */
    public static int addIngredients(AppDatabase db, List<IngredientLine> lines, double k) {
        int added = 0;
        for (IngredientLine l : lines) {
            ShoppingItem ex = db.shopDao().findOpen(l.name, l.unit);
            if (ex != null) {
                ex.amount = (ex.amount == null ? 0 : ex.amount) + l.amount * k;
                db.shopDao().update(ex);
            } else {
                ShoppingItem s = new ShoppingItem();
                s.name = l.name;
                s.amount = l.amount * k;
                s.unit = l.unit;
                s.departmentId = l.departmentId;
                db.shopDao().insert(s);
                added++;
            }
        }
        return added;
    }

    public static void addManual(AppDatabase db, String name) {
        ShoppingItem s = new ShoppingItem();
        s.name = name;
        s.unit = "";
        s.departmentId = guessDepartment(name);
        db.shopDao().insert(s);
    }
}

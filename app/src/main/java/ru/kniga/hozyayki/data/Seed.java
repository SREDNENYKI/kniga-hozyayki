package ru.kniga.hozyayki.data;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import ru.kniga.hozyayki.data.entity.*;
import ru.kniga.hozyayki.util.Ui;

/** Начальные данные, которые записываются в базу при первом запуске. */
final class Seed {
    private Seed() {}

    static void fill(AppDatabase db) {
        db.runInTransaction(() -> fillInternal(db));
    }

    private static void fillInternal(AppDatabase db) {
        String[] depts = {"Овощи и фрукты", "Молочное", "Мясо и рыба", "Бакалея", "Хлеб", "Бытовое", "Другое"};
        for (String n : depts) {
            Department d = new Department();
            d.name = n;
            db.recipeDao().insert(d);
        }
        String[] storages = {"Холодильник", "Морозилка", "Шкаф"};
        for (String n : storages) {
            StoragePlace s = new StoragePlace();
            s.name = n;
            db.recipeDao().insert(s);
        }
        Map<String, Long> cat = new HashMap<>();
        for (String n : new String[]{"Завтраки", "Супы", "Горячее", "Выпечка", "Салаты"}) {
            Category c = new Category();
            c.name = n;
            cat.put(n, db.recipeDao().insert(c));
        }

        long r;
        r = recipe(db, "Сырники со сметаной", cat.get("Завтраки"), 25, 2, true, "dish_syrniki", "Румяные снаружи, нежные внутри. Готовы за 25 минут.");
        ing(db, r, "Творог 5–9%", 400, "г");
        ing(db, r, "Яйцо", 1, "шт");
        ing(db, r, "Мука", 3, "ст. л.");
        ing(db, r, "Сахар", 2, "ст. л.");
        ing(db, r, "Масло растительное", 2, "ст. л.");
        ing(db, r, "Сметана", 100, "г");
        step(db, r, 1, "Замес", "Разомни творог вилкой, добавь яйцо и сахар.", 0);
        step(db, r, 2, "Мука", "Вмешай муку: тесто должно держать форму и не липнуть.", 0);
        step(db, r, 3, "Форма", "Сформируй шайбы толщиной 1,5 см и обваляй в муке.", 0);
        step(db, r, 4, "Жарка", "Жарь на среднем огне по 4 минуты с каждой стороны.", 8);

        r = recipe(db, "Борщ", cat.get("Супы"), 120, 6, false, "dish_borsch", "Наваристый, на говяжьем бульоне. На второй день ещё вкуснее.");
        ing(db, r, "Говядина на кости", 600, "г");
        ing(db, r, "Свекла", 2, "шт");
        ing(db, r, "Капуста", 300, "г");
        ing(db, r, "Картофель", 3, "шт");
        ing(db, r, "Морковь", 1, "шт");
        ing(db, r, "Лук", 1, "шт");
        ing(db, r, "Томатная паста", 2, "ст. л.");
        ing(db, r, "Сметана", 150, "г");
        step(db, r, 1, "Бульон", "Залей мясо 3 л холодной воды, доведи до кипения, сними пену.", 0);
        step(db, r, 2, "Варка", "Вари бульон на слабом огне.", 90);
        step(db, r, 3, "Свёкла", "Потуши тёртую свёклу с томатной пастой и ложкой бульона.", 15);
        step(db, r, 4, "Овощи", "Добавь картофель и капусту, через 10 минут — свёклу.", 10);
        step(db, r, 5, "Отдых", "Выдави чеснок, выключи огонь и дай настояться.", 20);

        r = recipe(db, "Паста с курицей в сливках", cat.get("Горячее"), 30, 3, true, "dish_pasta", "Сливочный соус, грибы и пармезан. Ужин без заморочек.");
        ing(db, r, "Спагетти", 300, "г");
        ing(db, r, "Куриное филе", 400, "г");
        ing(db, r, "Сливки 20%", 250, "мл");
        ing(db, r, "Шампиньоны", 200, "г");
        ing(db, r, "Сыр твёрдый", 60, "г");
        ing(db, r, "Чеснок", 2, "зуб.");
        step(db, r, 1, "Паста", "Отвари пасту аль денте, оставь стакан воды от варки.", 9);
        step(db, r, 2, "Курица", "Обжарь курицу до корочки, добавь грибы и чеснок.", 8);
        step(db, r, 3, "Соус", "Влей сливки, прогрей и вмешай тёртый сыр.", 4);
        step(db, r, 4, "Подача", "Смешай пасту с соусом. Если густо, добавь воды от варки.", 0);

        r = recipe(db, "Овсянка с бананом", cat.get("Завтраки"), 10, 1, false, "dish_oatmeal", "Быстрый завтрак на молоке с мёдом.");
        ing(db, r, "Овсяные хлопья", 50, "г");
        ing(db, r, "Молоко", 200, "мл");
        ing(db, r, "Банан", 1, "шт");
        ing(db, r, "Мёд", 1, "ч. л.");
        step(db, r, 1, "Молоко", "Доведи молоко до кипения и всыпь хлопья.", 0);
        step(db, r, 2, "Варка", "Вари, помешивая.", 5);
        step(db, r, 3, "Подача", "Добавь нарезанный банан и мёд.", 0);

        r = recipe(db, "Шарлотка с яблоками", cat.get("Выпечка"), 60, 6, false, "dish_sharlotka", "Классика из трёх яиц и стакана муки.");
        ing(db, r, "Яблоки", 4, "шт");
        ing(db, r, "Яйцо", 3, "шт");
        ing(db, r, "Сахар", 1, "стакан");
        ing(db, r, "Мука", 1, "стакан");
        ing(db, r, "Разрыхлитель", 1, "ч. л.");
        step(db, r, 1, "Пена", "Взбей яйца с сахаром до плотной пены.", 5);
        step(db, r, 2, "Мука", "Аккуратно вмешай муку с разрыхлителем.", 0);
        step(db, r, 3, "Форма", "Выложи яблоки в форму и залей тестом.", 0);
        step(db, r, 4, "Духовка", "Выпекай при 180 °C.", 40);

        r = recipe(db, "Салат с курицей и рукколой", cat.get("Салаты"), 15, 2, false, "dish_salad", "Тёплая курица, черри и пармезан.");
        ing(db, r, "Куриное филе", 200, "г");
        ing(db, r, "Руккола", 80, "г");
        ing(db, r, "Помидоры черри", 150, "г");
        ing(db, r, "Сыр твёрдый", 40, "г");
        ing(db, r, "Лимон", 1, "шт");
        step(db, r, 1, "Курица", "Обжарь курицу и нарежь ломтиками.", 10);
        step(db, r, 2, "Сборка", "Смешай рукколу, помидоры и курицу.", 0);
        step(db, r, 3, "Заправка", "Сбрызни соком лимона и посыпь сыром.", 0);

        // Меню: сегодня и пара следующих дней
        int today = Ui.dayOfWeek();
        plan(db, today, "b", 1);
        plan(db, today, "d", 3);
        plan(db, (today + 1) % 7, "b", 4);
        plan(db, (today + 1) % 7, "l", 2);
        plan(db, (today + 2) % 7, "l", 6);

        shop(db, "Картофель", 1.0, "кг", 1, true);
        shop(db, "Лимон", 1.0, "шт", 1, false);
        shop(db, "Сметана", 200.0, "г", 2, true);
        shop(db, "Хлеб", null, "", 5, false);

        long now = LocalDate.now().toEpochDay();
        chore(db, "Пропылесосить", "Комнаты", 3, now - 3);
        chore(db, "Помыть полы", "Вся квартира", 7, now - 9);
        chore(db, "Сменить постельное", "Спальня", 7, now - 6);
        chore(db, "Протереть пыль", "Гостиная", 5, now - 2);
        chore(db, "Помыть окна", "Все комнаты", 90, now - 40);

        pantry(db, "Молоко", 1, now + 1);
        pantry(db, "Сметана", 1, now + 3);
        pantry(db, "Куриное филе", 1, now);
        pantry(db, "Сыр твёрдый", 1, now + 12);
        pantry(db, "Йогурт", 1, now - 1);
        pantry(db, "Пельмени", 2, now + 60);
        pantry(db, "Гречка", 3, now + 200);

        tip(db, "Пятна", "Кровь", "Только холодная вода: горячая закрепляет пятно. Застирай хозяйственным мылом, на светлой ткани помогает перекись.");
        tip(db, "Пятна", "Жир", "Сразу засыпь крахмалом или солью на 15 минут, стряхни, затем средство для посуды и стирка.");
        tip(db, "Пятна", "Красное вино", "Промокни, не три. Засыпь солью и промой холодной водой.");
        tip(db, "Мерки", "Стакан 250 мл", "Вода 250 г, сахар 200 г, мука 160 г, рис 210 г.");
        tip(db, "Мерки", "Столовая ложка", "Вода 18 г, сахар 25 г, соль 30 г, мука 25 г.");
        tip(db, "Чем заменить", "Яйцо в выпечке", "Половина банана или 1 ст. л. молотого льна с 3 ст. л. воды.");
        tip(db, "Чем заменить", "Разрыхлитель", "На 1 ч. л.: ¼ ч. л. соды и ½ ч. л. лимонного сока.");
    }

    private static long recipe(AppDatabase db, String title, long categoryId, int minutes, int servings,
                               boolean fav, String image, String description) {
        Recipe x = new Recipe();
        x.title = title;
        x.categoryId = categoryId;
        x.minutes = minutes;
        x.servings = servings;
        x.favorite = fav;
        x.image = image;
        x.description = description;
        return db.recipeDao().insert(x);
    }

    /** Продукт ищем в справочнике, а если его нет — создаём. */
    private static void ing(AppDatabase db, long recipeId, String product, double amount, String unit) {
        Product p = db.recipeDao().productByName(product);
        long pid;
        if (p == null) {
            Product n = new Product();
            n.name = product;
            n.departmentId = ShopLogic.guessDepartment(product);
            pid = db.recipeDao().insert(n);
        } else {
            pid = p.id;
        }
        RecipeIngredient i = new RecipeIngredient();
        i.recipeId = recipeId;
        i.productId = pid;
        i.amount = amount;
        i.unit = unit;
        db.recipeDao().insert(i);
    }

    private static void step(AppDatabase db, long recipeId, int pos, String title, String text, int timer) {
        RecipeStep s = new RecipeStep();
        s.recipeId = recipeId;
        s.position = pos;
        s.title = title;
        s.text = text;
        s.timerMinutes = timer;
        db.recipeDao().insert(s);
    }

    private static void plan(AppDatabase db, int day, String type, long recipeId) {
        MealPlan m = new MealPlan();
        m.dayOfWeek = day;
        m.mealType = type;
        m.recipeId = recipeId;
        db.planDao().put(m);
    }

    private static void shop(AppDatabase db, String name, Double amount, String unit, long dept, boolean bought) {
        ShoppingItem s = new ShoppingItem();
        s.name = name;
        s.amount = amount;
        s.unit = unit;
        s.departmentId = dept;
        s.bought = bought;
        db.shopDao().insert(s);
    }

    private static void chore(AppDatabase db, String name, String zone, int every, long last) {
        Chore c = new Chore();
        c.name = name;
        c.zone = zone;
        c.everyDays = every;
        c.lastDoneDay = last;
        long id = db.houseDao().insert(c);
        ChoreLog l = new ChoreLog();
        l.choreId = id;
        l.doneDay = last;
        db.houseDao().insert(l);
    }

    private static void pantry(AppDatabase db, String name, long storage, long expires) {
        PantryItem p = new PantryItem();
        p.name = name;
        p.storageId = storage;
        p.expiresDay = expires;
        db.houseDao().insert(p);
    }

    private static void tip(AppDatabase db, String section, String title, String body) {
        Tip t = new Tip();
        t.section = section;
        t.title = title;
        t.body = body;
        db.houseDao().insert(t);
    }
}

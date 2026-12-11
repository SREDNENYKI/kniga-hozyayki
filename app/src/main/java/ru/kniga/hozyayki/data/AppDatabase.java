package ru.kniga.hozyayki.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import ru.kniga.hozyayki.data.dao.HouseDao;
import ru.kniga.hozyayki.data.dao.PlanDao;
import ru.kniga.hozyayki.data.dao.RecipeDao;
import ru.kniga.hozyayki.data.dao.ShopDao;
import ru.kniga.hozyayki.data.entity.*;

/**
 * База данных приложения (SQLite через библиотеку Room). 13 таблиц.
 */
@Database(entities = {
        Category.class, Department.class, StoragePlace.class,
        Recipe.class, Product.class, RecipeIngredient.class, RecipeStep.class,
        MealPlan.class, ShoppingItem.class,
        Chore.class, ChoreLog.class, PantryItem.class, Tip.class
}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract RecipeDao recipeDao();
    public abstract PlanDao planDao();
    public abstract ShopDao shopDao();
    public abstract HouseDao houseDao();

    public static AppDatabase create(Context context) {
        AppDatabase db = Room.databaseBuilder(context, AppDatabase.class, "kniga.db")
                // Упрощение для учебного проекта: запросы выполняются в главном потоке.
                // Данных мало, поэтому интерфейс не тормозит.
                .allowMainThreadQueries()
                .build();
        if (db.recipeDao().count() == 0) {
            Seed.fill(db); // первый запуск: заполняем примерами
        }
        return db;
    }
}

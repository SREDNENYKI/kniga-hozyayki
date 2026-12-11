package ru.kniga.hozyayki.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import ru.kniga.hozyayki.data.IngredientLine;
import ru.kniga.hozyayki.data.entity.*;

/** Меню на неделю. */
@Dao
public interface PlanDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void put(MealPlan m);

    @Query("SELECT * FROM meal_plan WHERE dayOfWeek = :day")
    List<MealPlan> forDay(int day);

    @Query("SELECT * FROM meal_plan")
    List<MealPlan> all();

    @Query("DELETE FROM meal_plan WHERE dayOfWeek = :day AND mealType = :type")
    void clear(int day, String type);
}

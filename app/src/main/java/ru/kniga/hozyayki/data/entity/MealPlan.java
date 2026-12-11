package ru.kniga.hozyayki.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;
import androidx.room.Index;

/** Таблица 8. Меню на неделю: какой рецепт в какой день и приём пищи. */
@Entity(tableName = "meal_plan",
        foreignKeys = @ForeignKey(entity = Recipe.class, parentColumns = "id", childColumns = "recipeId", onDelete = ForeignKey.CASCADE),
        indices = {@Index("recipeId"), @Index(value = {"dayOfWeek", "mealType"}, unique = true)})
public class MealPlan {
    @PrimaryKey(autoGenerate = true)
    public long id;

    /** 0 = понедельник ... 6 = воскресенье */
    public int dayOfWeek;
    /** "b" завтрак, "l" обед, "d" ужин */
    public String mealType;
    public long recipeId;
}

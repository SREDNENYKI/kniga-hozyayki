package ru.kniga.hozyayki.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;
import androidx.room.Index;

/** Таблица 7. Шаги приготовления рецепта. */
@Entity(tableName = "recipe_steps",
        foreignKeys = @ForeignKey(entity = Recipe.class, parentColumns = "id", childColumns = "recipeId", onDelete = ForeignKey.CASCADE),
        indices = @Index("recipeId"))
public class RecipeStep {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public long recipeId;
    /** Порядковый номер шага, с 1 */
    public int position;
    public String title;
    public String text;
    /** 0 — шаг без таймера */
    public int timerMinutes;
}

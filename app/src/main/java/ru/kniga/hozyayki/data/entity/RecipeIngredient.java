package ru.kniga.hozyayki.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;
import androidx.room.Index;

/** Таблица 6. Связь «рецепт — продукт» (многие ко многим) с количеством. */
@Entity(tableName = "recipe_ingredients",
        foreignKeys = {
                @ForeignKey(entity = Recipe.class, parentColumns = "id", childColumns = "recipeId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = Product.class, parentColumns = "id", childColumns = "productId")},
        indices = {@Index("recipeId"), @Index("productId")})
public class RecipeIngredient {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public long recipeId;
    public long productId;
    public double amount;
    public String unit;
}

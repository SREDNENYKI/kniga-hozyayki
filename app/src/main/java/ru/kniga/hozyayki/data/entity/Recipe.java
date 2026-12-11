package ru.kniga.hozyayki.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;
import androidx.room.Index;

/** Таблица 4. Рецепты. Каждый рецепт относится к одной категории. */
@Entity(tableName = "recipes",
        foreignKeys = @ForeignKey(entity = Category.class, parentColumns = "id", childColumns = "categoryId"),
        indices = @Index("categoryId"))
public class Recipe {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String title;
    public long categoryId;
    public int minutes;
    /** На сколько порций рассчитаны количества продуктов */
    public int servings;
    public String description;
    /** Имя картинки в res/drawable-nodpi, например "dish_borsch" */
    public String image;
    public boolean favorite;
}

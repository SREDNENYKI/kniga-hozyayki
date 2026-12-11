package ru.kniga.hozyayki.data;

/** Результат JOIN-запроса: ингредиент рецепта вместе с названием продукта. Не таблица. */
public class IngredientLine {
    public String name;
    public double amount;
    public String unit;
    public long departmentId;
}

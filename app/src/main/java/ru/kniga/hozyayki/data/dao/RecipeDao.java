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

/** Запросы к рецептам и справочникам. */
@Dao
public interface RecipeDao {
    @Insert long insert(Category c);
    @Insert long insert(Department d);
    @Insert long insert(StoragePlace s);
    @Insert long insert(Recipe r);
    @Insert long insert(Product p);
    @Insert long insert(RecipeIngredient i);
    @Insert long insert(RecipeStep s);
    @Update void update(Recipe r);

    @Query("SELECT COUNT(*) FROM recipes")
    int count();

    @Query("SELECT * FROM recipes ORDER BY id")
    List<Recipe> all();

    @Query("SELECT * FROM recipes WHERE id = :id")
    Recipe byId(long id);

    /** Поиск по названию рецепта или по продукту, с фильтром по категории (0 — все) и избранному. */
    @Query("SELECT DISTINCT r.* FROM recipes r " +
            "LEFT JOIN recipe_ingredients ri ON ri.recipeId = r.id " +
            "LEFT JOIN products p ON p.id = ri.productId " +
            "WHERE (:categoryId = 0 OR r.categoryId = :categoryId) " +
            "AND (:onlyFav = 0 OR r.favorite = 1) " +
            "AND (r.title LIKE '%' || :q || '%' OR p.name LIKE '%' || :q || '%') " +
            "ORDER BY r.id")
    List<Recipe> search(String q, long categoryId, int onlyFav);

    @Query("SELECT * FROM categories ORDER BY id")
    List<Category> categories();

    @Query("SELECT name FROM categories WHERE id = :id")
    String categoryName(long id);

    @Query("SELECT * FROM departments ORDER BY id")
    List<Department> departments();

    @Query("SELECT * FROM products WHERE name = :name LIMIT 1")
    Product productByName(String name);

    @Query("SELECT p.name AS name, ri.amount AS amount, ri.unit AS unit, p.departmentId AS departmentId " +
            "FROM recipe_ingredients ri JOIN products p ON p.id = ri.productId " +
            "WHERE ri.recipeId = :recipeId ORDER BY ri.id")
    List<IngredientLine> ingredients(long recipeId);

    @Query("SELECT * FROM recipe_steps WHERE recipeId = :recipeId ORDER BY position")
    List<RecipeStep> steps(long recipeId);

    @Query("SELECT COUNT(*) FROM recipe_steps WHERE recipeId = :recipeId")
    int stepCount(long recipeId);
}

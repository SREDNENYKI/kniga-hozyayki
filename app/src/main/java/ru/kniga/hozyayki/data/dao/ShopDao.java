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

/** Список покупок. */
@Dao
public interface ShopDao {
    @Insert long insert(ShoppingItem i);
    @Update void update(ShoppingItem i);
    @Delete void delete(ShoppingItem i);

    @Query("SELECT * FROM shopping_items ORDER BY departmentId, bought, id")
    List<ShoppingItem> all();

    @Query("SELECT COUNT(*) FROM shopping_items WHERE bought = 0")
    int leftCount();

    @Query("SELECT COUNT(*) FROM shopping_items")
    int totalCount();

    @Query("SELECT * FROM shopping_items WHERE bought = 0 AND name = :name AND unit = :unit LIMIT 1")
    ShoppingItem findOpen(String name, String unit);

    @Query("DELETE FROM shopping_items WHERE bought = 1")
    int clearBought();
}

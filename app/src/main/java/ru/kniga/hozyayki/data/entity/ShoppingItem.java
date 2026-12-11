package ru.kniga.hozyayki.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;
import androidx.room.Index;

/** Таблица 9. Список покупок. */
@Entity(tableName = "shopping_items",
        foreignKeys = @ForeignKey(entity = Department.class, parentColumns = "id", childColumns = "departmentId"),
        indices = @Index("departmentId"))
public class ShoppingItem {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String name;
    /** null — количество не указано */
    public Double amount;
    public String unit;
    public long departmentId;
    public boolean bought;
}

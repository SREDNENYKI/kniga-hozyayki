package ru.kniga.hozyayki.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;
import androidx.room.Index;

/** Таблица 5. Справочник продуктов. Продукт лежит в каком-то отделе магазина. */
@Entity(tableName = "products",
        foreignKeys = @ForeignKey(entity = Department.class, parentColumns = "id", childColumns = "departmentId"),
        indices = {@Index("departmentId"), @Index(value = "name", unique = true)})
public class Product {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String name;
    public long departmentId;
}

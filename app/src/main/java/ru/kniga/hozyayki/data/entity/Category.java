package ru.kniga.hozyayki.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Таблица 1. Категории рецептов. */
@Entity(tableName = "categories")
public class Category {
    @PrimaryKey(autoGenerate = true)
    public long id;

    /** Название категории: «Завтраки», «Супы»... */
    public String name;
}

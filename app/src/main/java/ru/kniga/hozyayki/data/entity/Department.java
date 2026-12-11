package ru.kniga.hozyayki.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Таблица 2. Отделы магазина, по ним группируется список покупок. */
@Entity(tableName = "departments")
public class Department {
    @PrimaryKey(autoGenerate = true)
    public long id;

    /** Отдел магазина: «Овощи и фрукты», «Молочное»... */
    public String name;
}

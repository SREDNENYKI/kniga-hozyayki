package ru.kniga.hozyayki.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Таблица 13. Справочник советов хозяйке. */
@Entity(tableName = "tips")
public class Tip {
    @PrimaryKey(autoGenerate = true)
    public long id;

    /** Раздел: «Пятна», «Мерки», «Чем заменить» */
    public String section;
    public String title;
    public String body;
}

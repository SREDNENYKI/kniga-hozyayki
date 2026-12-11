package ru.kniga.hozyayki.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Таблица 10. Регулярные дела по дому. */
@Entity(tableName = "chores")
public class Chore {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String name;
    /** Где: «Кухня», «Спальня»... */
    public String zone;
    /** Как часто, в днях */
    public int everyDays;
    /** Когда сделано последний раз (LocalDate.toEpochDay()) */
    public long lastDoneDay;
}

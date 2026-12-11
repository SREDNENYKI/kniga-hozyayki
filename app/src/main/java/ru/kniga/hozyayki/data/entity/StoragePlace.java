package ru.kniga.hozyayki.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Таблица 3. Места хранения продуктов в доме. */
@Entity(tableName = "storage_places")
public class StoragePlace {
    @PrimaryKey(autoGenerate = true)
    public long id;

    /** «Холодильник», «Морозилка», «Шкаф» */
    public String name;
}

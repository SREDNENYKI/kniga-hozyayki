package ru.kniga.hozyayki.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;
import androidx.room.Index;

/** Таблица 12. Продукты дома со сроком годности. */
@Entity(tableName = "pantry_items",
        foreignKeys = @ForeignKey(entity = StoragePlace.class, parentColumns = "id", childColumns = "storageId"),
        indices = @Index("storageId"))
public class PantryItem {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String name;
    public long storageId;
    /** Срок годности (LocalDate.toEpochDay()) */
    public long expiresDay;
}

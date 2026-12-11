package ru.kniga.hozyayki.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;
import androidx.room.Index;

/** Таблица 11. История выполнения дел (сколько раз и когда делали). */
@Entity(tableName = "chore_log",
        foreignKeys = @ForeignKey(entity = Chore.class, parentColumns = "id", childColumns = "choreId", onDelete = ForeignKey.CASCADE),
        indices = @Index("choreId"))
public class ChoreLog {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public long choreId;
    public long doneDay;
}

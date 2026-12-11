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

/** Дела по дому, кладовая и советы. */
@Dao
public interface HouseDao {
    @Insert long insert(Chore c);
    @Insert long insert(ChoreLog l);
    @Insert long insert(PantryItem p);
    @Insert long insert(Tip t);
    @Update void update(Chore c);
    @Delete void delete(PantryItem p);

    /** Сначала самые «горящие»: у кого раньше наступает следующий срок. */
    @Query("SELECT * FROM chores ORDER BY lastDoneDay + everyDays")
    List<Chore> chores();

    @Query("SELECT COUNT(*) FROM chore_log WHERE choreId = :choreId")
    int timesDone(long choreId);

    @Query("SELECT * FROM pantry_items ORDER BY expiresDay")
    List<PantryItem> pantry();

    @Query("SELECT * FROM storage_places ORDER BY id")
    List<StoragePlace> storages();

    @Query("SELECT name FROM storage_places WHERE id = :id")
    String storageName(long id);

    @Query("SELECT * FROM tips ORDER BY section, id")
    List<Tip> tips();
}

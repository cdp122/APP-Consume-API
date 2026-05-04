package io.github.cdp122.app_horario.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import io.github.cdp122.app_horario.domain.model.Horarios;

@Dao
public interface HorarioDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Horarios horario);

    @Update
    void update(Horarios horario);

    @Delete
    void delete(Horarios horario);

    @Query("SELECT * FROM horarios WHERE id_sync != 4")
    LiveData<List<Horarios>> getAllHorarios();

    @Query("SELECT * FROM horarios WHERE nombre_horario = :nombre LIMIT 1")
    Horarios getHorarioByName(String nombre);

    @Query("SELECT * FROM horarios WHERE id_horario = :id")
    Horarios getHorarioById(String id);

    @Query("UPDATE horarios SET id_horario = :newId, id_sync = 1 WHERE id_horario = :oldId")
    void updateIdAndSynced(String oldId, String newId);

    @Query("DELETE FROM horarios WHERE id_horario = :id")
    void deleteById(String id);

    @Query("SELECT * FROM horarios WHERE id_sync != 1")
    List<Horarios> getUnsyncedHorarios();

    @Query("UPDATE horarios SET id_horario = :newId WHERE id_horario = :oldId")
    void updateId(String oldId, String newId);

}

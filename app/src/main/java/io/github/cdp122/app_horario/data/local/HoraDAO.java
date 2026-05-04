package io.github.cdp122.app_horario.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import io.github.cdp122.app_horario.domain.model.Horas;

@Dao
public interface HoraDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Horas hora);

    @Update
    void update(Horas hora);

    @Delete
    void delete(Horas hora);

    @Query("SELECT * FROM horas WHERE id_horario = :idHorario AND id_sync != 4 ORDER BY num_dia ASC, hora_inicio ASC")
    LiveData<List<Horas>> getHorasByHorario(String idHorario);

    @Query("SELECT * FROM horas WHERE id_horas = :idHora")
    Horas getHoraById(String idHora);

    @Query("SELECT * FROM horas WHERE id_sync != 4 ORDER BY num_dia ASC, hora_inicio ASC")
    List<Horas> getAllHorasSync();

    @Query("SELECT * FROM horas WHERE id_sync != 1")
    List<Horas> getUnsyncedHoras();

    @Query("DELETE FROM horas WHERE id_horas = :id")
    void deleteById(String id);
}

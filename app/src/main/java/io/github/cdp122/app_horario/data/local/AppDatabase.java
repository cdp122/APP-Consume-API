package io.github.cdp122.app_horario.data.local;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import io.github.cdp122.app_horario.domain.model.Horarios;
import io.github.cdp122.app_horario.domain.model.Horas;

@Database(entities = {Horarios.class, Horas.class}, version = 5, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public abstract HorarioDAO horarioDao();
    public abstract HoraDAO horaDao();
}

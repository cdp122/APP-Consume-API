package io.github.cdp122.app_horario.domain.repository;

import androidx.lifecycle.LiveData;
import java.util.List;
import io.github.cdp122.app_horario.domain.model.Horarios;
import io.github.cdp122.app_horario.domain.model.Horas;

public interface HorarioRepository {
    // Horarios
    LiveData<List<Horarios>> getAllHorarios();
    void insertHorario(Horarios horario);
    void updateHorario(Horarios horario);
    void deleteHorario(Horarios horario);
    Horarios getHorarioByName(String nombre);

    // Horas
    LiveData<List<Horas>> getHorasByHorario(String idHorario);
    void insertHora(Horas hora);
    void updateHora(Horas hora);
    void deleteHora(Horas hora);
    List<Horas> getAllHorasSync();
    void sync(SyncCallback callback);

    interface SyncCallback {
        void onSuccess();
        void onError(String message);
    }

    void checkApiStatus(StatusCallback callback);

    interface StatusCallback {
        void onSuccess();
        void onError(String message);
    }
}

package io.github.cdp122.app_horario.ui.horario;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;
import io.github.cdp122.app_horario.domain.model.Horarios;
import io.github.cdp122.app_horario.domain.repository.HorarioRepository;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HorarioViewModel extends ViewModel {
    private final HorarioRepository repository;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    public HorarioViewModel(HorarioRepository repository) {
        this.repository = repository;
    }

    public LiveData<List<Horarios>> getAllHorarios() {
        return repository.getAllHorarios();
    }

    public void addHorario(String nombre) {
        executorService.execute(() -> {
            Horarios nuevo = new Horarios(nombre);
            repository.insertHorario(nuevo);
        });
    }

    public void updateHorario(Horarios horario) {
        executorService.execute(() -> {
            repository.updateHorario(horario);
        });
    }

    public void deleteHorario(Horarios horario) {
        executorService.execute(() -> {
            repository.deleteHorario(horario);
        });
    }

    public void sync(HorarioRepository.SyncCallback callback) {
        repository.sync(callback);
    }
}

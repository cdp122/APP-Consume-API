package io.github.cdp122.app_horario.ui.horario.horas;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import java.util.List;
import io.github.cdp122.app_horario.domain.model.Horas;
import io.github.cdp122.app_horario.domain.repository.HorarioRepository;
import io.github.cdp122.app_horario.domain.usecase.ProgramarAlertaUseCase;

public class HorasViewModel extends ViewModel {
    private final HorarioRepository repository;
    private final ProgramarAlertaUseCase programarAlertaUseCase;
    private final MutableLiveData<String> currentHorarioId = new MutableLiveData<>();

    public HorasViewModel(HorarioRepository repository, ProgramarAlertaUseCase programarAlertaUseCase) {
        this.repository = repository;
        this.programarAlertaUseCase = programarAlertaUseCase;
    }

    public void setHorarioId(String id) {
        currentHorarioId.setValue(id);
    }

    public LiveData<String> getCurrentHorarioId() {
        return currentHorarioId;
    }

    public LiveData<List<Horas>> getHoras(String idHorario) {
        return repository.getHorasByHorario(idHorario);
    }

    public void addHora(Horas hora) {
        repository.insertHora(hora);
        programarAlertaUseCase.execute(hora);
    }

    public void updateHora(Horas hora) {
        repository.updateHora(hora);
        programarAlertaUseCase.execute(hora);
    }

    public void deleteHora(Horas hora) {
        programarAlertaUseCase.cancelar(hora);
        repository.deleteHora(hora);
    }

    public void sync(HorarioRepository.SyncCallback callback) {
        repository.sync(callback);
    }

    public void checkApiStatus(HorarioRepository.StatusCallback callback) {
        repository.checkApiStatus(callback);
    }
}

package io.github.cdp122.app_horario.ui.horario.horas;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import io.github.cdp122.app_horario.domain.repository.HorarioRepository;
import io.github.cdp122.app_horario.domain.usecase.ProgramarAlertaUseCase;

public class HorasViewModelFactory implements ViewModelProvider.Factory {
    private final HorarioRepository repository;
    private final ProgramarAlertaUseCase useCase;

    public HorasViewModelFactory(HorarioRepository repository, ProgramarAlertaUseCase useCase) {
        this.repository = repository;
        this.useCase = useCase;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(HorasViewModel.class)) {
            return (T) new HorasViewModel(repository, useCase);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}

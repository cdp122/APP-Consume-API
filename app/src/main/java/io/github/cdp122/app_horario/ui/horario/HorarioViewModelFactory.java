package io.github.cdp122.app_horario.ui.horario;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import io.github.cdp122.app_horario.domain.repository.HorarioRepository;

public class HorarioViewModelFactory implements ViewModelProvider.Factory {
    private final HorarioRepository repository;

    public HorarioViewModelFactory(HorarioRepository repository) {
        this.repository = repository;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(HorarioViewModel.class)) {
            return (T) new HorarioViewModel(repository);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}

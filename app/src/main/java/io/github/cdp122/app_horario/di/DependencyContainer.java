package io.github.cdp122.app_horario.di;

import android.content.Context;
import androidx.room.Room;
import io.github.cdp122.app_horario.data.local.AppDatabase;
import io.github.cdp122.app_horario.data.remote.ApiService;
import io.github.cdp122.app_horario.data.repository.HorarioRepositoryImpl;
import io.github.cdp122.app_horario.domain.repository.HorarioRepository;
import io.github.cdp122.app_horario.domain.usecase.ProgramarAlertaUseCase;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class DependencyContainer {

    private final AppDatabase appDatabase;
    private final ApiService apiService;
    private final HorarioRepository repository;
    private final ProgramarAlertaUseCase programarAlertaUseCase;

    public DependencyContainer(Context context) {
        // SharedPreferences for API URL
        android.content.SharedPreferences prefs = context.getSharedPreferences("horario_prefs", Context.MODE_PRIVATE);
        // Usar la misma URL por defecto que en SettingsActivity y asegurar que termine en /
        String baseUrl = prefs.getString("api_url", "http://localhost:5000/");
        
        if (baseUrl != null && !baseUrl.endsWith("/")) {
            baseUrl += "/";
        }

        // Si la URL es inválida o localhost sin el formato correcto, corregirla para evitar crashes
        if (baseUrl == null || baseUrl.trim().isEmpty()) {
            baseUrl = "http://10.0.2.2:5000/";
        }

        // Database
        appDatabase = Room.databaseBuilder(context.getApplicationContext(), 
                AppDatabase.class, "horarios_db")
                .fallbackToDestructiveMigration()
                .build();

        // Network
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);

        // UseCase
        programarAlertaUseCase = new ProgramarAlertaUseCase(context.getApplicationContext());

        // Repository
        repository = new HorarioRepositoryImpl(
                appDatabase.horarioDao(),
                appDatabase.horaDao(),
                apiService
        );
    }

    public HorarioRepository getRepository() {
        return repository;
    }

    public ProgramarAlertaUseCase getProgramarAlertaUseCase() {
        return programarAlertaUseCase;
    }
}

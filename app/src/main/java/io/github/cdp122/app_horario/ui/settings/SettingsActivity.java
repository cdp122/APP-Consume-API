package io.github.cdp122.app_horario.ui.settings;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import io.github.cdp122.app_horario.HorarioApp;
import io.github.cdp122.app_horario.databinding.ActivitySettingsBinding;

public class SettingsActivity extends AppCompatActivity {

    private ActivitySettingsBinding binding;
    private static final String PREFS_NAME = "horario_prefs";
    private static final String KEY_API_URL = "api_url";
    private static final String DEFAULT_URL = "https://3df6-2801-10-6800-128-00-1ed6.ngrok-free.app/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String currentUrl = prefs.getString(KEY_API_URL, DEFAULT_URL);
        binding.etApiUrl.setText(currentUrl);

        binding.btnSaveSettings.setOnClickListener(v -> {
            String newUrl = binding.etApiUrl.getText().toString().trim();
            if (!newUrl.isEmpty()) {
                if (!newUrl.endsWith("/")) {
                    newUrl += "/";
                }
                prefs.edit().putString(KEY_API_URL, newUrl).apply();
                
                // Reiniciar el contenedor de dependencias para aplicar la nueva URL
                ((HorarioApp) getApplication()).resetDependencyContainer();
                
                // Verificar conexión con la nueva URL
                io.github.cdp122.app_horario.domain.repository.HorarioRepository repository = 
                        ((HorarioApp) getApplication()).getDependencyContainer().getRepository();
                
                repository.checkApiStatus(new io.github.cdp122.app_horario.domain.repository.HorarioRepository.StatusCallback() {
                    @Override
                    public void onSuccess() {
                        runOnUiThread(() -> {
                            Toast.makeText(SettingsActivity.this, "Conectado Exitosamente", Toast.LENGTH_SHORT).show();
                            finish();
                        });
                    }

                    @Override
                    public void onError(String message) {
                        runOnUiThread(() -> {
                            Toast.makeText(SettingsActivity.this, "Error al conectar: " + message, Toast.LENGTH_SHORT).show();
                        });
                    }
                });
            } else {
                Toast.makeText(this, "La URL no puede estar vacía", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}

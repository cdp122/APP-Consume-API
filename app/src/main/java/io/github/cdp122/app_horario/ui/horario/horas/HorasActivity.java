package io.github.cdp122.app_horario.ui.horario.horas;

import android.Manifest;
import android.app.TimePickerDialog;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import io.github.cdp122.app_horario.HorarioApp;
import io.github.cdp122.app_horario.databinding.ActivityMainBinding;
import io.github.cdp122.app_horario.databinding.DialogAddHoraBinding;
import io.github.cdp122.app_horario.di.DependencyContainer;
import io.github.cdp122.app_horario.domain.model.Horas;
import io.github.cdp122.app_horario.ui.adapter.HoraAdapter;
import java.util.Calendar;
import java.util.Locale;

public class HorasActivity extends AppCompatActivity implements HoraAdapter.OnHoraClickListener {

    private ActivityMainBinding binding;
    private HorasViewModel viewModel;
    private HoraAdapter adapter;
    private String currentHorarioId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        DependencyContainer container = ((HorarioApp) getApplication()).getDependencyContainer();
        HorasViewModelFactory factory = new HorasViewModelFactory(container.getRepository(), container.getProgramarAlertaUseCase());
        viewModel = new ViewModelProvider(this, factory).get(HorasViewModel.class);
        
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        setupRecyclerView();
        checkPermissions();

        String horarioId = getIntent().getStringExtra("EXTRA_HORARIO_ID");
        String horarioNombre = getIntent().getStringExtra("EXTRA_HORARIO_NOMBRE");
        if (horarioNombre != null) {
            setTitle(horarioNombre);
        }
        if (horarioId != null) {
            viewModel.setHorarioId(horarioId);
        }

        viewModel.getCurrentHorarioId().observe(this, id -> {
            if (id != null) {
                currentHorarioId = id;
                viewModel.getHoras(id).observe(this, horas -> {
                    adapter.setHoras(horas);
                });
            }
        });

        binding.fabAdd.setOnClickListener(v -> showAddEditDialog(null));
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(io.github.cdp122.app_horario.R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        } else if (item.getItemId() == io.github.cdp122.app_horario.R.id.action_sync) {
            viewModel.sync(new io.github.cdp122.app_horario.domain.repository.HorarioRepository.SyncCallback() {
                @Override
                public void onSuccess() {
                    runOnUiThread(() -> Toast.makeText(HorasActivity.this, "Sincronización exitosa", Toast.LENGTH_SHORT).show());
                }

                @Override
                public void onError(String message) {
                    runOnUiThread(() -> {
                        Log.e("SYNC_ERROR", message);
                        new AlertDialog.Builder(HorasActivity.this)
                                .setTitle("Error de Sincronización")
                                .setMessage(message)
                                .setPositiveButton("OK", null)
                                .show();
                    });
                }
            });
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setupRecyclerView() {
        adapter = new HoraAdapter(this);
        binding.rvHoras.setLayoutManager(new LinearLayoutManager(this));
        binding.rvHoras.setAdapter(adapter);
    }

    private void checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
    }

    private void showAddEditDialog(Horas horaToEdit) {
        DialogAddHoraBinding dialogBinding = DialogAddHoraBinding.inflate(LayoutInflater.from(this));
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dialogBinding.getRoot());

        if (horaToEdit != null) {
            dialogBinding.etAsignatura.setText(horaToEdit.getAsignatura());
            dialogBinding.etAula.setText(horaToEdit.getAula());
            dialogBinding.btnHoraInicio.setText(horaToEdit.getHoraInicio());
            dialogBinding.btnHoraFin.setText(horaToEdit.getHoraFin());
            dialogBinding.spDia.setSelection(horaToEdit.getNumDia());
        } else {
            // Valores por defecto: Hora actual + 11 mins y Día actual
            Calendar calendar = Calendar.getInstance();
            int diaActual = calendar.get(Calendar.DAY_OF_WEEK); // Domingo=1, Lunes=2...
            // Convertir a nuestro formato (Lunes=0, Martes=1...)
            int diaConvertido = (diaActual == Calendar.SUNDAY) ? 6 : diaActual - 2;
            dialogBinding.spDia.setSelection(diaConvertido);

            calendar.add(Calendar.MINUTE, 11);
            String timeDefault = String.format(Locale.getDefault(), "%02d:%02d", 
                    calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE));
            dialogBinding.btnHoraInicio.setText(timeDefault);
            
            calendar.add(Calendar.HOUR_OF_DAY, 2); // Hora fin por defecto 2 horas después
            String timeEndDefault = String.format(Locale.getDefault(), "%02d:%02d", 
                    calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE));
            dialogBinding.btnHoraFin.setText(timeEndDefault);
        }

        dialogBinding.btnHoraInicio.setOnClickListener(v -> showTimePicker(dialogBinding, true));
        dialogBinding.btnHoraFin.setOnClickListener(v -> showTimePicker(dialogBinding, false));

        builder.setTitle(horaToEdit == null ? "Agregar Hora" : "Editar Hora");
        builder.setPositiveButton("Guardar", (dialog, which) -> {
            String asignatura = dialogBinding.etAsignatura.getText().toString();
            String aula = dialogBinding.etAula.getText().toString();
            String inicio = dialogBinding.btnHoraInicio.getText().toString();
            String fin = dialogBinding.btnHoraFin.getText().toString();
            int dia = dialogBinding.spDia.getSelectedItemPosition();

            if (asignatura.isEmpty() || aula.isEmpty() || inicio.equals("Hora Inicio") || fin.equals("Hora Fin")) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            if (horaToEdit == null) {
                Horas nuevaHora = new Horas(inicio, fin, currentHorarioId, dia, asignatura, aula);
                viewModel.addHora(nuevaHora);
            } else {
                // Creamos una nueva instancia para que DiffUtil detecte el cambio correctamente
                Horas horaActualizada = new Horas(inicio, fin, currentHorarioId, dia, asignatura, aula);
                horaActualizada.setIdHoras(horaToEdit.getIdHoras());
                // Preservar el estado de sync anterior para la lógica de update si es necesario, 
                // o dejar que el repository lo maneje (ya lo hace el repo: if sync == 1 -> state = 3)
                horaActualizada.setIdSync(horaToEdit.getIdSync());
                viewModel.updateHora(horaActualizada);
            }
        });
        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void showTimePicker(DialogAddHoraBinding dialogBinding, boolean isInicio) {
        String currentTime = isInicio ? dialogBinding.btnHoraInicio.getText().toString() : dialogBinding.btnHoraFin.getText().toString();
        int hour = 12;
        int minute = 0;

        try {
            String[] parts = currentTime.split(":");
            if (parts.length == 2) {
                hour = Integer.parseInt(parts[0]);
                minute = Integer.parseInt(parts[1]);
            } else {
                Calendar cal = Calendar.getInstance();
                cal.add(Calendar.MINUTE, 5);
                hour = cal.get(Calendar.HOUR_OF_DAY);
                minute = cal.get(Calendar.MINUTE);
            }
        } catch (Exception e) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.MINUTE, 5);
            hour = cal.get(Calendar.HOUR_OF_DAY);
            minute = cal.get(Calendar.MINUTE);
        }

        TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, hourOfDay, minuteSelected) -> {
            String time = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minuteSelected);
            if (isInicio) dialogBinding.btnHoraInicio.setText(time);
            else dialogBinding.btnHoraFin.setText(time);
        }, hour, minute, true);
        timePickerDialog.show();
    }

    @Override
    public void onEditClick(Horas hora) {
        showAddEditDialog(hora);
    }

    @Override
    public void onDeleteClick(Horas hora) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar")
                .setMessage("¿Estás seguro de eliminar esta clase?")
                .setPositiveButton("Sí", (dialog, which) -> viewModel.deleteHora(hora))
                .setNegativeButton("No", null)
                .show();
    }
}

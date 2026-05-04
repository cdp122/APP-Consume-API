package io.github.cdp122.app_horario.ui.horario;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.widget.EditText;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import io.github.cdp122.app_horario.HorarioApp;
import io.github.cdp122.app_horario.databinding.ActivityHorariosBinding;
import io.github.cdp122.app_horario.di.DependencyContainer;
import io.github.cdp122.app_horario.domain.model.Horarios;
import io.github.cdp122.app_horario.ui.adapter.HorarioAdapter;
import io.github.cdp122.app_horario.ui.horario.horas.HorasActivity;

public class HorarioActivity extends AppCompatActivity implements HorarioAdapter.OnHorarioClickListener {

    private ActivityHorariosBinding binding;
    private HorarioViewModel viewModel;
    private HorarioAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHorariosBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        DependencyContainer container = ((HorarioApp) getApplication()).getDependencyContainer();
        HorarioViewModelFactory factory = new HorarioViewModelFactory(container.getRepository());
        viewModel = new ViewModelProvider(this, factory).get(HorarioViewModel.class);

        setupRecyclerView();

        viewModel.getAllHorarios().observe(this, horarios -> {
            adapter.setHorarios(horarios);
        });

        binding.fabAddHorario.setOnClickListener(v -> showAddEditHorarioDialog(null));

        setSupportActionBar(binding.toolbar);
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(io.github.cdp122.app_horario.R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == io.github.cdp122.app_horario.R.id.action_settings) {
            startActivity(new Intent(this, io.github.cdp122.app_horario.ui.settings.SettingsActivity.class));
            return true;
        } else if (item.getItemId() == io.github.cdp122.app_horario.R.id.action_sync) {
            binding.progressBar.setVisibility(android.view.View.VISIBLE);
            viewModel.sync(new io.github.cdp122.app_horario.domain.repository.HorarioRepository.SyncCallback() {
                @Override
                public void onSuccess() {
                    runOnUiThread(() -> {
                        binding.progressBar.setVisibility(android.view.View.GONE);
                        android.widget.Toast.makeText(HorarioActivity.this, "Sincronización global exitosa", android.widget.Toast.LENGTH_SHORT).show();
                    });
                }

                @Override
                public void onError(String message) {
                    runOnUiThread(() -> {
                        binding.progressBar.setVisibility(android.view.View.GONE);
                        new AlertDialog.Builder(HorarioActivity.this)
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
        adapter = new HorarioAdapter(this);
        binding.rvHorarios.setLayoutManager(new LinearLayoutManager(this));
        binding.rvHorarios.setAdapter(adapter);
    }

    private void showAddEditHorarioDialog(Horarios horarioToEdit) {
        EditText etNombre = new EditText(this);
        etNombre.setHint("Nombre del horario");
        
        if (horarioToEdit != null) {
            etNombre.setText(horarioToEdit.getNombreHorario());
        }
        
        new AlertDialog.Builder(this)
                .setTitle(horarioToEdit == null ? "Nuevo Horario" : "Editar Horario")
                .setView(etNombre)
                .setPositiveButton(horarioToEdit == null ? "Crear" : "Guardar", (dialog, which) -> {
                    String nombre = etNombre.getText().toString();
                    if (!nombre.isEmpty()) {
                        if (horarioToEdit == null) {
                            viewModel.addHorario(nombre);
                        } else {
                            horarioToEdit.setNombreHorario(nombre);
                            viewModel.updateHorario(horarioToEdit);
                        }
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public void onHorarioClick(Horarios horario) {
        Intent intent = new Intent(this, HorasActivity.class);
        intent.putExtra("EXTRA_HORARIO_ID", horario.getIdHorario());
        intent.putExtra("EXTRA_HORARIO_NOMBRE", horario.getNombreHorario());
        startActivity(intent);
    }

    @Override
    public void onEditClick(Horarios horario) {
        showAddEditHorarioDialog(horario);
    }

    @Override
    public void onDeleteClick(Horarios horario) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Horario")
                .setMessage("¿Estás seguro de eliminar el horario '" + horario.getNombreHorario() + "'? Se borrarán todas sus horas.")
                .setPositiveButton("Eliminar", (dialog, which) -> viewModel.deleteHorario(horario))
                .setNegativeButton("Cancelar", null)
                .show();
    }
}

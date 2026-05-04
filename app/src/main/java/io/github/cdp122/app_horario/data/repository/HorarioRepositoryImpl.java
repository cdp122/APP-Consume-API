package io.github.cdp122.app_horario.data.repository;

import androidx.lifecycle.LiveData;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import io.github.cdp122.app_horario.data.local.HoraDAO;
import io.github.cdp122.app_horario.data.local.HorarioDAO;
import io.github.cdp122.app_horario.data.remote.ApiService;
import io.github.cdp122.app_horario.domain.model.Horarios;
import io.github.cdp122.app_horario.domain.model.Horas;
import io.github.cdp122.app_horario.domain.repository.HorarioRepository;
import io.github.cdp122.app_horario.data.remote.model.SyncRequest;
import io.github.cdp122.app_horario.data.remote.model.SyncResponse;
import io.github.cdp122.app_horario.data.remote.model.SyncChange;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HorarioRepositoryImpl implements HorarioRepository {
    private final HorarioDAO horarioDAO;
    private final HoraDAO horaDAO;
    private final ApiService apiService;
    private final ExecutorService executorService;

    public HorarioRepositoryImpl(HorarioDAO horarioDAO, HoraDAO horaDAO, ApiService apiService) {
        this.horarioDAO = horarioDAO;
        this.horaDAO = horaDAO;
        this.apiService = apiService;
        this.executorService = Executors.newSingleThreadExecutor();
    }

    @Override
    public LiveData<List<Horarios>> getAllHorarios() {
        return horarioDAO.getAllHorarios();
    }

    @Override
    public void insertHorario(Horarios horario) {
        executorService.execute(() -> {
            horario.setIdSync(2); // CREATED
            horarioDAO.insert(horario);
            
            apiService.createHorario(horario).enqueue(new Callback<Horarios>() {
                @Override
                public void onResponse(Call<Horarios> call, Response<Horarios> response) {
                    if (response.isSuccessful()) {
                        executorService.execute(() -> {
                            Horarios h = horarioDAO.getHorarioById(horario.getIdHorario());
                            if (h != null) {
                                h.setIdSync(1); // SYNCED
                                horarioDAO.update(h);
                            }
                        });
                    }
                }
                @Override
                public void onFailure(Call<Horarios> call, Throwable t) {
                    // Se queda en CREATED (2)
                }
            });
        });
    }

    @Override
    public void updateHorario(Horarios horario) {
        executorService.execute(() -> {
            int previousStatus = horario.getIdSync();
            if (previousStatus == 1) {
                horario.setIdSync(3); // UPDATED
            }
            horarioDAO.update(horario);

            apiService.updateHorario(horario.getIdHorario(), horario).enqueue(new Callback<Horarios>() {
                @Override
                public void onResponse(Call<Horarios> call, Response<Horarios> response) {
                    if (response.isSuccessful()) {
                        executorService.execute(() -> {
                            Horarios h = horarioDAO.getHorarioById(horario.getIdHorario());
                            if (h != null) {
                                h.setIdSync(1); // SYNCED
                                horarioDAO.update(h);
                            }
                        });
                    }
                }
                @Override
                public void onFailure(Call<Horarios> call, Throwable t) {
                    // Se mantiene en UPDATED o CREATED
                }
            });
        });
    }

    @Override
    public void deleteHorario(Horarios horario) {
        executorService.execute(() -> {
            if (horario.getIdSync() == 2) {
                // Si es nuevo y no se ha sincronizado, borrar físicamente
                horarioDAO.delete(horario);
            } else {
                // Borrado suave: marcar como 4 para que el DAO lo filtre de la UI inmediatamente
                horario.setIdSync(4);
                horarioDAO.update(horario);

                apiService.deleteHorario(horario.getIdHorario()).enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (response.isSuccessful()) {
                            // Borrado físico definitivo tras éxito en API usando ID
                            executorService.execute(() -> horarioDAO.deleteById(horario.getIdHorario()));
                        }
                    }
                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        // Se queda en estado 4 (oculto) para el próximo bulk sync
                    }
                });
            }
        });
    }

    @Override
    public Horarios getHorarioByName(String nombre) {
        return horarioDAO.getHorarioByName(nombre);
    }

    @Override
    public LiveData<List<Horas>> getHorasByHorario(String idHorario) {
        return horaDAO.getHorasByHorario(idHorario);
    }

    @Override
    public void insertHora(Horas hora) {
        executorService.execute(() -> {
            hora.setIdSync(2); // CREATED
            horaDAO.insert(hora);
            
            apiService.createHora(hora).enqueue(new Callback<Horas>() {
                @Override
                public void onResponse(Call<Horas> call, Response<Horas> response) {
                    if (response.isSuccessful()) {
                        executorService.execute(() -> {
                            Horas h = horaDAO.getHoraById(hora.getIdHoras());
                            if (h != null) {
                                h.setIdSync(1); // SYNCED
                                horaDAO.update(h);
                            }
                        });
                    }
                }
                @Override
                public void onFailure(Call<Horas> call, Throwable t) {
                    // Se queda en CREATED
                }
            });
        });
    }

    @Override
    public void updateHora(Horas hora) {
        executorService.execute(() -> {
            int previousStatus = hora.getIdSync();
            if (previousStatus == 1) {
                hora.setIdSync(3); // UPDATED
            }
            horaDAO.update(hora);

            apiService.updateHora(hora.getIdHoras(), hora).enqueue(new Callback<Horas>() {
                @Override
                public void onResponse(Call<Horas> call, Response<Horas> response) {
                    if (response.isSuccessful()) {
                        executorService.execute(() -> {
                            Horas h = horaDAO.getHoraById(hora.getIdHoras());
                            if (h != null) {
                                h.setIdSync(1); // SYNCED
                                horaDAO.update(h);
                            }
                        });
                    }
                }
                @Override
                public void onFailure(Call<Horas> call, Throwable t) {
                    // Se mantiene en UPDATED o CREATED
                }
            });
        });
    }

    @Override
    public void deleteHora(Horas hora) {
        executorService.execute(() -> {
            if (hora.getIdSync() == 2) {
                // Si es nuevo y no se ha sincronizado, borrar físicamente
                horaDAO.delete(hora);
            } else {
                // Borrado suave: marcar como 4 para que el DAO lo filtre de la UI inmediatamente
                hora.setIdSync(4);
                horaDAO.update(hora);

                apiService.deleteHora(hora.getIdHoras()).enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (response.isSuccessful()) {
                            // Borrado físico definitivo tras éxito en API usando ID
                            executorService.execute(() -> horaDAO.deleteById(hora.getIdHoras()));
                        }
                    }
                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        // Se queda en estado 4 (oculto) para el próximo bulk sync
                    }
                });
            }
        });
    }

    @Override
    public void sync(SyncCallback callback) {
        executorService.execute(() -> {
            try {
                // 1. Obtener cambios remotos (GET /sync)
                Response<SyncRequest> remoteChangesResponse = apiService.getSyncChanges().execute();
                if (remoteChangesResponse.isSuccessful() && remoteChangesResponse.body() != null) {
                    applyRemoteChanges(remoteChangesResponse.body());
                }

                // 2. Enviar cambios locales (POST /sync)
                SyncRequest localChanges = buildLocalChangesRequest();
                if (localChanges.getChanges().isEmpty()) {
                    callback.onSuccess();
                    return;
                }

                Response<SyncResponse> syncResponse = apiService.postSyncChanges(localChanges).execute();
                if (syncResponse.isSuccessful()) {
                    if (syncResponse.body() != null && syncResponse.body().getErrors() != null && !syncResponse.body().getErrors().isEmpty()) {
                        handleSyncErrors(syncResponse.body().getErrors(), localChanges);
                        callback.onError("Sincronización parcial con errores.");
                    } else {
                        // Marcar todo como SYNCED y borrar los DELETED
                        finalizeLocalSync(localChanges);
                        callback.onSuccess();
                    }
                } else {
                    callback.onError("Error en sincronización: " + syncResponse.code());
                }

            } catch (Exception e) {
                callback.onError("Fallo de red: " + e.getMessage());
            }
        });
    }

    private void handleSyncErrors(java.util.List<io.github.cdp122.app_horario.data.remote.model.SyncResponse.SyncError> errors, io.github.cdp122.app_horario.data.remote.model.SyncRequest localChanges) {
        if (errors == null || localChanges == null || localChanges.getChanges() == null) return;
        
        java.util.Set<String> errorIds = new java.util.HashSet<>();
        for (io.github.cdp122.app_horario.data.remote.model.SyncResponse.SyncError error : errors) {
            errorIds.add(error.getId());
        }

        for (io.github.cdp122.app_horario.data.remote.model.SyncChange change : localChanges.getChanges()) {
            if (errorIds.contains(change.getId())) {
                updateSyncStatus(change.getId(), change.getType(), 5); // ERROR
            } else {
                // Si el cambio fue exitoso, aplicar finalización según la acción
                if ("DELETE".equals(change.getAction())) {
                    deletePhysically(change.getId(), change.getType());
                } else {
                    updateSyncStatus(change.getId(), change.getType(), 1); // SYNCED
                }
            }
        }
    }

    private void finalizeLocalSync(io.github.cdp122.app_horario.data.remote.model.SyncRequest localChanges) {
        if (localChanges == null || localChanges.getChanges() == null) return;
        for (io.github.cdp122.app_horario.data.remote.model.SyncChange change : localChanges.getChanges()) {
            if ("DELETE".equals(change.getAction())) {
                deletePhysically(change.getId(), change.getType());
            } else {
                updateSyncStatus(change.getId(), change.getType(), 1); // SYNCED
            }
        }
    }

    private void updateSyncStatus(String id, String type, int status) {
        if ("HORARIO".equals(type)) {
            Horarios h = horarioDAO.getHorarioById(id);
            if (h != null) {
                h.setIdSync(status);
                horarioDAO.update(h);
            }
        } else {
            Horas h = horaDAO.getHoraById(id);
            if (h != null) {
                h.setIdSync(status);
                horaDAO.update(h);
            }
        }
    }

    private void deletePhysically(String id, String type) {
        if ("HORARIO".equals(type)) {
            horarioDAO.deleteById(id);
        } else {
            horaDAO.deleteById(id);
        }
    }

    private SyncRequest buildLocalChangesRequest() {
        java.util.List<io.github.cdp122.app_horario.data.remote.model.SyncChange> changes = new java.util.ArrayList<>();
        
        java.util.List<Horarios> unsyncedHorarios = horarioDAO.getUnsyncedHorarios();
        if (unsyncedHorarios != null) {
            for (Horarios h : unsyncedHorarios) {
                String action = h.getIdSync() == 2 ? "CREATE" : (h.getIdSync() == 4 ? "DELETE" : "UPDATE");
                changes.add(new io.github.cdp122.app_horario.data.remote.model.SyncChange(h.getIdHorario(), action, "HORARIO", h));
            }
        }
        
        java.util.List<Horas> unsyncedHoras = horaDAO.getUnsyncedHoras();
        if (unsyncedHoras != null) {
            for (Horas h : unsyncedHoras) {
                String action = h.getIdSync() == 2 ? "CREATE" : (h.getIdSync() == 4 ? "DELETE" : "UPDATE");
                changes.add(new io.github.cdp122.app_horario.data.remote.model.SyncChange(h.getIdHoras(), action, "HORA", h));
            }
        }
        
        return new io.github.cdp122.app_horario.data.remote.model.SyncRequest(changes);
    }

    private void applyRemoteChanges(io.github.cdp122.app_horario.data.remote.model.SyncRequest remoteChanges) {
        if (remoteChanges == null || remoteChanges.getChanges() == null) return;
        com.google.gson.Gson gson = new com.google.gson.Gson();
        
        // Separar cambios para procesarlos en orden y evitar fallos de FK
        java.util.List<io.github.cdp122.app_horario.data.remote.model.SyncChange> horarioChanges = new java.util.ArrayList<>();
        java.util.List<io.github.cdp122.app_horario.data.remote.model.SyncChange> horaChanges = new java.util.ArrayList<>();

        for (io.github.cdp122.app_horario.data.remote.model.SyncChange change : remoteChanges.getChanges()) {
            if ("HORARIO".equals(change.getType())) horarioChanges.add(change);
            else if ("HORA".equals(change.getType())) horaChanges.add(change);
        }

        // 1. Procesar Horarios (Padres)
        for (io.github.cdp122.app_horario.data.remote.model.SyncChange change : horarioChanges) {
            if ("DELETE".equals(change.getAction())) {
                horarioDAO.deleteById(change.getId());
            } else {
                if (change.getData() != null) {
                    Horarios h = gson.fromJson(gson.toJson(change.getData()), Horarios.class);
                    if (h != null) {
                        h.setIdSync(1); // SYNCED
                        horarioDAO.insert(h);
                    }
                }
            }
        }

        // 2. Procesar Horas (Hijos)
        for (io.github.cdp122.app_horario.data.remote.model.SyncChange change : horaChanges) {
            if ("DELETE".equals(change.getAction())) {
                horaDAO.deleteById(change.getId());
            } else {
                if (change.getData() != null) {
                    Horas h = gson.fromJson(gson.toJson(change.getData()), Horas.class);
                    if (h != null) {
                        h.setIdSync(1); // SYNCED
                        horaDAO.insert(h);
                    }
                }
            }
        }
    }

    @Override
    public void checkApiStatus(StatusCallback callback) {
        apiService.getStatus().enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) callback.onSuccess();
                else callback.onError("Error: " + response.code());
            }
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    @Override
    public List<Horas> getAllHorasSync() {
        return horaDAO.getAllHorasSync();
    }
}

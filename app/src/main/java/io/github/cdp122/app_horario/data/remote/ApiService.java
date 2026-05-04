package io.github.cdp122.app_horario.data.remote;

import java.util.List;

import io.github.cdp122.app_horario.data.remote.model.SyncRequest;
import io.github.cdp122.app_horario.data.remote.model.SyncResponse;
import io.github.cdp122.app_horario.domain.model.Horarios;
import io.github.cdp122.app_horario.domain.model.Horas;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {
    @GET("status")
    Call<Void> getStatus();

    @GET("horarios")
    Call<List<Horarios>> getHorarios();

    @GET("horarios/{id}")
    Call<Horarios> getHorarioById(@Path("id") String id);

    @POST("horarios")
    Call<Horarios> createHorario(@Body Horarios horario);

    @PUT("horarios/{id}")
    Call<Horarios> updateHorario(@Path("id") String id, @Body Horarios horario);

    @DELETE("horarios/{id}")
    Call<Void> deleteHorario(@Path("id") String id);

    @GET("horas")
    Call<List<Horas>> getHoras();

    @GET("horas/{id}")
    Call<Horas> getHoraById(@Path("id") String id);

    @POST("horas")
    Call<Horas> createHora(@Body Horas hora);

    @PUT("horas/{id}")
    Call<Horas> updateHora(@Path("id") String id, @Body Horas hora);

    @DELETE("horas/{id}")
    Call<Void> deleteHora(@Path("id") String id);

    @GET("sync")
    Call<SyncRequest> getSyncChanges();

    @POST("sync")
    Call<SyncResponse> postSyncChanges(@Body SyncRequest request);
}

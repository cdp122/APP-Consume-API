package io.github.cdp122.app_horario.domain.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import com.google.gson.annotations.SerializedName;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import com.google.gson.annotations.SerializedName;
import java.util.UUID;

@Entity(tableName = "horarios")
public class Horarios {
    @PrimaryKey
    @NonNull
    @SerializedName("id_horario")
    @ColumnInfo(name = "id_horario")
    private String idHorario;

    @SerializedName("nombre_horario")
    @ColumnInfo(name = "nombre_horario")
    private String nombreHorario;

    @SerializedName("id_sync")
    @ColumnInfo(name = "id_sync")
    private int idSync;

    public Horarios(String nombreHorario) {
        this.idHorario = UUID.randomUUID().toString();
        this.nombreHorario = nombreHorario;
        this.idSync = 2; // CREATED
    }

    @NonNull
    public String getIdHorario() {
        return idHorario;
    }

    public void setIdHorario(@NonNull String idHorario) {
        this.idHorario = idHorario;
    }

    public String getNombreHorario() {
        return nombreHorario;
    }

    public void setNombreHorario(String nombreHorario) {
        this.nombreHorario = nombreHorario;
    }

    public int getIdSync() {
        return idSync;
    }

    public void setIdSync(int idSync) {
        this.idSync = idSync;
    }
}

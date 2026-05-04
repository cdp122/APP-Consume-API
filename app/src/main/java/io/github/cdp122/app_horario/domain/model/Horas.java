package io.github.cdp122.app_horario.domain.model;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import com.google.gson.annotations.SerializedName;
import java.util.UUID;

@Entity(
    tableName = "horas",
    foreignKeys = @ForeignKey(
        entity = Horarios.class,
        parentColumns = "id_horario",
        childColumns = "id_horario",
        onDelete = ForeignKey.CASCADE,
        onUpdate = ForeignKey.CASCADE
    ),
    indices = {@Index("id_horario")}
)
public class Horas {
    @PrimaryKey
    @NonNull
    @SerializedName("id_horas")
    @ColumnInfo(name = "id_horas")
    private String idHoras;

    @SerializedName("hora_inicio")
    @ColumnInfo(name = "hora_inicio")
    private String horaInicio;

    @SerializedName("hora_fin")
    @ColumnInfo(name = "hora_fin")
    private String horaFin;

    @NonNull
    @SerializedName("id_horario")
    @ColumnInfo(name = "id_horario")
    private String idHorario;

    @SerializedName("num_dia")
    @ColumnInfo(name = "num_dia")
    private int numDia;

    @SerializedName("asignatura")
    @ColumnInfo(name = "asignatura")
    private String asignatura;

    @SerializedName("aula")
    @ColumnInfo(name = "aula")
    private String aula;

    @SerializedName("id_sync")
    @ColumnInfo(name = "id_sync")
    private int idSync;

    public Horas(String horaInicio, String horaFin, String idHorario, int numDia, String asignatura, String aula) {
        this.idHoras = UUID.randomUUID().toString();
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.idHorario = idHorario;
        this.numDia = numDia;
        this.asignatura = asignatura;
        this.aula = aula;
        this.idSync = 2; // CREATED
    }

    @NonNull
    public String getIdHoras() {
        return idHoras;
    }

    public void setIdHoras(@NonNull String idHoras) {
        this.idHoras = idHoras;
    }

    public String getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(String horaInicio) {
        this.horaInicio = horaInicio;
    }

    public String getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(String horaFin) {
        this.horaFin = horaFin;
    }

    @NonNull
    public String getIdHorario() {
        return idHorario;
    }

    public void setIdHorario(@NonNull String idHorario) {
        this.idHorario = idHorario;
    }

    public int getNumDia() {
        return numDia;
    }

    public void setNumDia(int numDia) {
        this.numDia = numDia;
    }

    public String getAsignatura() {
        return asignatura;
    }

    public void setAsignatura(String asignatura) {
        this.asignatura = asignatura;
    }

    public String getAula() {
        return aula;
    }

    public void setAula(String aula) {
        this.aula = aula;
    }

    public int getIdSync() {
        return idSync;
    }

    public void setIdSync(int idSync) {
        this.idSync = idSync;
    }
}

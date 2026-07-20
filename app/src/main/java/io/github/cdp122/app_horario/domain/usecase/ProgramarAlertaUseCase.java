package io.github.cdp122.app_horario.domain.usecase;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import io.github.cdp122.app_horario.domain.model.Horas;
import io.github.cdp122.app_horario.data.services.NotificationReceiver;

public class ProgramarAlertaUseCase {
    private final Context context;

    public ProgramarAlertaUseCase(Context context) {
        this.context = context;
    }

    public void execute(Horas hora) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        
        Intent intent = new Intent(context, NotificationReceiver.class);
        intent.putExtra("id_horas", hora.getIdHoras());
        intent.putExtra("asignatura", hora.getAsignatura());
        intent.putExtra("aula", hora.getAula());
        intent.putExtra("hora_inicio", hora.getHoraInicio());
        intent.putExtra("num_dia", hora.getNumDia());

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                hora.getIdHoras().hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        long triggerTime = calcularTriggerTime(hora.getHoraInicio(), hora.getNumDia());
        
        Log.d("AlertaDebug", "Programando alerta para: " + hora.getAsignatura());
        Log.d("AlertaDebug", "Día (0=Lunes): " + hora.getNumDia() + ", Hora: " + hora.getHoraInicio());
        Log.d("AlertaDebug", "TriggerTime (ms): " + triggerTime);
        Log.d("AlertaDebug", "Fecha calculada: " + new java.util.Date(triggerTime).toString());

        if (triggerTime > 0) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
                        Log.d("AlertaDebug", "Alarma exacta programada exitosamente (Android 12+)");
                    } else {
                        Log.e("AlertaDebug", "NO se pudo programar: Falta permiso de alarmas exactas");
                        // Abrir configuración para que el usuario de permiso
                        Intent intentSettings = new Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                        intentSettings.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        context.startActivity(intentSettings);
                    }
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
                    Log.d("AlertaDebug", "Alarma exacta programada (Android 6-11)");
                } else {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
                }
            } catch (SecurityException e) {
                Log.e("AlertaDebug", "SecurityException al programar alarma: " + e.getMessage());
            }
        }
    }

    public void cancelar(Horas hora) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        
        Intent intent = new Intent(context, NotificationReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                hora.getIdHoras().hashCode(),
                intent,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE
        );

        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent);
            pendingIntent.cancel();
        }
    }

    private long calcularTriggerTime(String horaInicio, int numDia) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            Date date = sdf.parse(horaInicio);
            if (date == null) return 0;

            Calendar timePart = Calendar.getInstance();
            timePart.setTime(date);

            // Mapear numDia (0=Lunes, ..., 6=Domingo) a Calendar.DAY_OF_WEEK
            // Calendar: SUNDAY=1, MONDAY=2, ..., SATURDAY=7
            int calendarDay = (numDia + 1) % 7 + 1;

            // Crear Calendar para HOY con la hora de la clase
            Calendar today = Calendar.getInstance();
            today.set(Calendar.HOUR_OF_DAY, timePart.get(Calendar.HOUR_OF_DAY));
            today.set(Calendar.MINUTE, timePart.get(Calendar.MINUTE));
            today.set(Calendar.SECOND, 0);
            today.set(Calendar.MILLISECOND, 0);

            // Restar 10 minutos para el aviso previo
            today.add(java.util.Calendar.MINUTE, -10);

            // Calcular días hasta el próximo día de la semana objetivo
            int currentDay = today.get(Calendar.DAY_OF_WEEK);
            int daysUntilTarget = calendarDay - currentDay;
            
            // Si el día ya pasó esta semana, o es hoy pero la hora ya pasó, ir a la siguiente semana
            if (daysUntilTarget < 0) {
                daysUntilTarget += 7;
            } else if (daysUntilTarget == 0 && today.before(Calendar.getInstance())) {
                // Es el mismo día pero la hora ya pasó (incluyendo los 5 min de anticipación)
                daysUntilTarget = 7;
            }

            today.add(Calendar.DAY_OF_YEAR, daysUntilTarget);

            return today.getTimeInMillis();
        } catch (ParseException e) {
            e.printStackTrace();
            return 0;
        }
    }
}

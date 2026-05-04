package io.github.cdp122.app_horario.domain.usecase;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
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
        intent.putExtra("asignatura", hora.getAsignatura());
        intent.putExtra("aula", hora.getAula());

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                hora.getIdHoras().hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        long triggerTime = calcularTriggerTime(hora.getHoraInicio());
        
        if (triggerTime > System.currentTimeMillis()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
            }
        }
    }

    private long calcularTriggerTime(String horaInicio) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            Date date = sdf.parse(horaInicio);
            Calendar calendar = Calendar.getInstance();
            Calendar timePart = Calendar.getInstance();
            if (date != null) {
                timePart.setTime(date);
            }

            calendar.set(Calendar.HOUR_OF_DAY, timePart.get(Calendar.HOUR_OF_DAY));
            calendar.set(Calendar.MINUTE, timePart.get(Calendar.MINUTE));
            calendar.set(Calendar.SECOND, 0);
            
            // Restar 5 minutos
            calendar.add(Calendar.MINUTE, -5);

            // Si ya pasó hoy, programar para mañana (opcional según lógica de negocio, 
            // pero para una app de horarios suele ser recurrente o específico del día)
            if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
                calendar.add(Calendar.DAY_OF_YEAR, 1);
            }

            return calendar.getTimeInMillis();
        } catch (ParseException e) {
            e.printStackTrace();
            return 0;
        }
    }
}

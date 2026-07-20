package io.github.cdp122.app_horario.data.services;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import io.github.cdp122.app_horario.R;
import io.github.cdp122.app_horario.ui.horario.horas.HorasActivity;

public class NotificationReceiver extends BroadcastReceiver {
    private static final String CHANNEL_ID = "horario_notifications";
    private static final String CHANNEL_NAME = "Alertas de Clase";

    @Override
    public void onReceive(Context context, Intent intent) {
        String idHoras = intent.getStringExtra("id_horas");
        String asignatura = intent.getStringExtra("asignatura");
        String aula = intent.getStringExtra("aula");

        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notificaciones para avisar sobre la siguiente clase");
            channel.setBypassDnd(true); // Superar modo No Molestar
            notificationManager.createNotificationChannel(channel);
        }

        Intent mainIntent = new Intent(context, HorasActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, mainIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_horario_launcher)
                .setContentTitle("¡Próxima clase!")
                .setContentText("Asignatura '" + asignatura + "' en el aula " + aula)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setVibrate(new long[]{0, 1000, 500, 1000})
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        // Re-programar para la siguiente semana de forma exacta
        if (idHoras != null) {
            Log.d("AlertaDebug", "Reprogramando para la próxima semana...");
            reprogramarAlerta(context, intent, idHoras);
        }

        int notificationId = (idHoras != null) ? idHoras.hashCode() : 1;
        notificationManager.notify(notificationId, builder.build());
        Log.d("AlertaDebug", "Notificación enviada al sistema (ID: " + notificationId + ")");
    }

    private void reprogramarAlerta(Context context, Intent intent, String idHoras) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        // Obtener datos del intent para recalcular
        String asignatura = intent.getStringExtra("asignatura");
        String aula = intent.getStringExtra("aula");
        String horaInicio = intent.getStringExtra("hora_inicio");
        int numDia = intent.getIntExtra("num_dia", -1);
        
        // Si no tenemos los datos necesarios, usar cálculo simple de 7 días
        if (horaInicio == null || numDia == -1) {
            Log.w("AlertaDebug", "Faltan datos para recálculo preciso, usando +7 días");
            long nextTrigger = System.currentTimeMillis() + (AlarmManager.INTERVAL_DAY * 7);
            programarAlarma(context, idHoras.hashCode(), intent, nextTrigger);
            return;
        }

        // Recalcular para el mismo día de la semana, 7 días después
        long nextTrigger = calcularProximaSemana(horaInicio, numDia);
        
        Log.d("AlertaDebug", "Reprogramando para: " + new java.util.Date(nextTrigger).toString());
        programarAlarma(context, idHoras.hashCode(), intent, nextTrigger);
    }

    private long calcularProximaSemana(String horaInicio, int numDia) {
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault());
            java.util.Date date = sdf.parse(horaInicio);
            if (date == null) return System.currentTimeMillis() + (AlarmManager.INTERVAL_DAY * 7);

            java.util.Calendar timePart = java.util.Calendar.getInstance();
            timePart.setTime(date);

            // Mapear numDia a Calendar.DAY_OF_WEEK
            int calendarDay = (numDia + 1) % 7 + 1;

            java.util.Calendar target = java.util.Calendar.getInstance();
            target.set(java.util.Calendar.HOUR_OF_DAY, timePart.get(java.util.Calendar.HOUR_OF_DAY));
            target.set(java.util.Calendar.MINUTE, timePart.get(java.util.Calendar.MINUTE));
            target.set(java.util.Calendar.SECOND, 0);
            target.set(java.util.Calendar.MILLISECOND, 0);
            
            // Restar 10 minutos para el aviso previo
            target.add(java.util.Calendar.MINUTE, -10);

            // Encontrar la próxima ocurrencia (debe ser en 7 días exactos)
            int currentDay = target.get(java.util.Calendar.DAY_OF_WEEK);
            int daysUntilTarget = calendarDay - currentDay;
            
            if (daysUntilTarget <= 0) {
                daysUntilTarget += 7;
            }
            
            target.add(java.util.Calendar.DAY_OF_YEAR, daysUntilTarget);

            return target.getTimeInMillis();
        } catch (java.text.ParseException e) {
            e.printStackTrace();
            return System.currentTimeMillis() + (AlarmManager.INTERVAL_DAY * 7);
        }
    }

    private void programarAlarma(Context context, int requestCode, Intent intent, long triggerTime) {
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
        }
    }
}

package io.github.cdp122.app_horario.data.services;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import io.github.cdp122.app_horario.R;
import io.github.cdp122.app_horario.ui.horario.horas.HorasActivity;

public class NotificationReceiver extends BroadcastReceiver {
    private static final String CHANNEL_ID = "horario_notifications";
    private static final String CHANNEL_NAME = "Alertas de Clase";

    @Override
    public void onReceive(Context context, Intent intent) {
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
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        notificationManager.notify(1, builder.build());
    }
}

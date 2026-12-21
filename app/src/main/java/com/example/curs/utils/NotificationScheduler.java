package com.example.curs.utils;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.example.curs.R;

/**
 * Планировщик локальных уведомлений о вакцинации питомцев.
 * <p>
 * Создаёт канал уведомлений, планирует и отменяет напоминания через
 * AlarmManager, а также отображает уведомления.
 */
public class NotificationScheduler {

    /** Идентификатор канала уведомлений. */
    public static final String CHANNEL_ID = "PET_REMINDERS";

    /**
     * Создаёт канал уведомлений для Android 8.0 и выше.
     *
     * @param context контекст приложения
     */
    public static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID, "Напоминания о питомцах",
                    NotificationManager.IMPORTANCE_HIGH);
            NotificationManager nm = context.getSystemService(NotificationManager.class);
            nm.createNotificationChannel(ch);
        }
    }

    /**
     * Планирует напоминание на указанное время.
     *
     * @param context     контекст приложения
     * @param key         уникальный ключ напоминания
     * @param triggerTime время срабатывания в миллисекундах
     * @param title       заголовок уведомления
     * @param message     текст уведомления
     */
    public static void scheduleReminder(Context context, String key,
                                        long triggerTime, String title, String message) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra("title", title);
        intent.putExtra("message", message);

        int requestCode = key.hashCode();
        PendingIntent pi = PendingIntent.getBroadcast(
                context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        if (am != null) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pi);
        }
    }

    /**
     * Отменяет запланированное напоминание.
     *
     * @param context контекст приложения
     * @param key     уникальный ключ напоминания
     */
    public static void cancelReminder(Context context, String key) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, ReminderReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(
                context, key.hashCode(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        if (am != null) am.cancel(pi);
    }

    /**
     * Показывает уведомление пользователю.
     *
     * @param context контекст приложения
     * @param title   заголовок уведомления
     * @param message текст уведомления
     */
    public static void showNotification(Context context, String title, String message) {
        NotificationCompat.Builder b = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_home)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        nm.notify((int) System.currentTimeMillis(), b.build());
    }
}
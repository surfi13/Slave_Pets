package com.example.curs.utils;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Получатель широковещательных сообщений для отображения напоминаний о вакцинации.
 */
public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String title = intent.getStringExtra("title");
        String message = intent.getStringExtra("message");

        NotificationScheduler.createChannel(context);
        NotificationScheduler.showNotification(context, title, message);
    }
}
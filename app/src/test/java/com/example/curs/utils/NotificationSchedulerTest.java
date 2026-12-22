package com.example.curs.utils;

import static org.junit.Assert.*;

import android.app.AlarmManager;
import android.app.NotificationManager;
import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlarmManager;
import org.robolectric.shadows.ShadowNotificationManager;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class NotificationSchedulerTest {

    @Test
    public void createChannel_createsChannel() {
        Context context = ApplicationProvider.getApplicationContext();
        NotificationScheduler.createChannel(context);

        NotificationManager nm = context.getSystemService(NotificationManager.class);
        assertNotNull(nm.getNotificationChannel(NotificationScheduler.CHANNEL_ID));
    }

    @Test
    public void scheduleReminder_setsAlarm() {
        Context context = ApplicationProvider.getApplicationContext();
        long time = System.currentTimeMillis() + 60_000;

        NotificationScheduler.scheduleReminder(context, "key-1", time,
                "Пора делать прививку!", "Барсик: Бешенство");

        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        ShadowAlarmManager shadow = Shadows.shadowOf(am);
        assertEquals(1, shadow.getScheduledAlarms().size());
        assertEquals(time, shadow.getScheduledAlarms().get(0).triggerAtTime);
    }

    @Test
    public void cancelReminder_removesAlarm() {
        Context context = ApplicationProvider.getApplicationContext();
        long time = System.currentTimeMillis() + 60_000;

        NotificationScheduler.scheduleReminder(context, "key-2", time, "T", "M");
        NotificationScheduler.cancelReminder(context, "key-2");

        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        ShadowAlarmManager shadow = Shadows.shadowOf(am);
        assertEquals(0, shadow.getScheduledAlarms().size());
    }

    @Test
    public void showNotification_postsNotification() {
        Context context = ApplicationProvider.getApplicationContext();
        NotificationScheduler.createChannel(context);
        NotificationScheduler.showNotification(context, "Тест", "Сообщение");

        NotificationManager nm = context.getSystemService(NotificationManager.class);
        ShadowNotificationManager shadow = Shadows.shadowOf(nm);
        assertEquals(1, shadow.getAllNotifications().size());
    }
}
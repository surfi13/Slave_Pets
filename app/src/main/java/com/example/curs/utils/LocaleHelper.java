package com.example.curs.utils;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.util.DisplayMetrics;

import java.util.Locale;

/**
 * Вспомогательный класс для изменения языка приложения.
 * <p>
 * Позволяет установить нужную локаль и обновить конфигурацию ресурсов.
 */
public class LocaleHelper {

    /**
     * Устанавливает язык приложения.
     *
     * @param context контекст приложения
     * @param lang    код языка
     */
    public static void setLocale(Context context, String lang) {
        Locale locale = new Locale(lang);
        Locale.setDefault(locale);
        Resources resources = context.getResources();
        Configuration config = resources.getConfiguration();
        DisplayMetrics dm = resources.getDisplayMetrics();
        config.setLocale(locale);
        resources.updateConfiguration(config, dm);
    }
}
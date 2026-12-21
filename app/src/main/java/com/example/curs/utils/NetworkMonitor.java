package com.example.curs.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.curs.data.repository.PetRepository;

/**
 * Монитор сетевого подключения.
 * <p>
 * Отслеживает появление и пропадание интернета и запускает
 * синхронизацию несохранённых данных при восстановлении сети.
 */
public class NetworkMonitor {

    /** Системный менеджер подключений. */
    private final ConnectivityManager connectivityManager;

    /** Репозиторий питомцев для синхронизации данных. */
    private final PetRepository repository;

    /** Колбэк изменения состояния сети. */
    private final ConnectivityManager.NetworkCallback networkCallback;

    /**
     * Создаёт монитор сети.
     *
     * @param context    контекст приложения
     * @param repository репозиторий питомцев
     */
    public NetworkMonitor(Context context, PetRepository repository) {
        this.connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        this.repository = repository;

        this.networkCallback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(@NonNull Network network) {
                super.onAvailable(network);
                Log.d("Network", "Интернет появился, синхронизируем...");
                repository.syncPendingData();
            }

            @Override
            public void onLost(@NonNull Network network) {
                super.onLost(network);
                Log.d("Network", "Интернет пропал, работаем офлайн");
            }
        };
    }

    /**
     * Запускает отслеживание состояния сети.
     */
    public void startMonitoring() {
        connectivityManager.registerDefaultNetworkCallback(networkCallback);
    }

    /**
     * Останавливает отслеживание состояния сети.
     */
    public void stopMonitoring() {
        connectivityManager.unregisterNetworkCallback(networkCallback);
    }
}
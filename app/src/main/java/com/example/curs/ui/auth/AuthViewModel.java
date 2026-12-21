package com.example.curs.ui.auth;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.curs.data.repository.AuthRepository;
import com.example.curs.data.local.AppDatabase;

/**
 * ViewModel экрана аутентификации.
 * <p>
 * Управляет состоянием загрузки, режимом входа или регистрации,
 * сообщениями об ошибках и результатом успешной аутентификации.
 */
public class AuthViewModel extends AndroidViewModel {

    /** Репозиторий аутентификации. */
    private final AuthRepository authRepository;

    /** Состояние загрузки. */
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    /** Текст ошибки аутентификации. */
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    /** Признак успешной аутентификации. */
    private final MutableLiveData<Boolean> isAuthSuccessful = new MutableLiveData<>(false);

    /** Признак режима регистрации. */
    private final MutableLiveData<Boolean> isRegisterMode = new MutableLiveData<>(false);

    /**
     * Создаёт ViewModel и инициализирует репозиторий.
     *
     * @param application экземпляр приложения
     */
    public AuthViewModel(@NonNull Application application) {
        super(application);
        authRepository = new AuthRepository(application);
    }

    /**
     * Возвращает состояние загрузки.
     *
     * @return {@link LiveData} с признаком загрузки
     */
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    /**
     * Возвращает текст ошибки аутентификации.
     *
     * @return {@link LiveData} с текстом ошибки
     */
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    /**
     * Возвращает признак успешной аутентификации.
     *
     * @return {@link LiveData} с признаком успеха
     */
    public LiveData<Boolean> getIsAuthSuccessful() {
        return isAuthSuccessful;
    }

    /**
     * Возвращает признак режима регистрации.
     *
     * @return {@link LiveData} с признаком режима регистрации
     */
    public LiveData<Boolean> getIsRegisterMode() {
        return isRegisterMode;
    }

    /**
     * Переключает режим между входом и регистрацией.
     */
    public void toggleMode() {
        Boolean currentMode = isRegisterMode.getValue();
        isRegisterMode.setValue(currentMode == null || !currentMode);
    }

    /**
     * Выполняет вход или регистрацию пользователя.
     *
     * @param name     имя пользователя
     * @param email    адрес электронной почты
     * @param password пароль
     */
    public void authenticate(String name, String email, String password) {
        if (email.isEmpty() || password.isEmpty()) {
            errorMessage.setValue("Заполните все поля");
            return;
        }

        isLoading.postValue(true);
        errorMessage.postValue(null);

        AuthRepository.AuthCallback callback = new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess() {
                AppDatabase.reset();
                isLoading.setValue(false);
                isAuthSuccessful.setValue(true);
            }

            @Override
            public void onFailure(String message) {
                new Handler(Looper.getMainLooper()).post(() -> {
                    isLoading.setValue(false);
                    errorMessage.setValue(message);
                });
            }
        };

        if (Boolean.TRUE.equals(isRegisterMode.getValue())) {
            authRepository.register(name, email, password, callback);
        } else {
            authRepository.login(email, password, callback);
        }
    }
}
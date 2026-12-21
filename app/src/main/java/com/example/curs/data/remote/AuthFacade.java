package com.example.curs.data.remote;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.example.curs.data.local.AppDatabase;

/**
 * Фасад для работы с аутентификацией Firebase.
 * <p>
 * Инкапсулирует вход, регистрацию, выход и получение текущего пользователя.
 */
public class AuthFacade {

    /** Экземпляр Firebase Authentication. */
    private final FirebaseAuth mAuth;

    /**
     * Создаёт фасад и получает экземпляр Firebase Authentication.
     */
    public AuthFacade() {
        this.mAuth = FirebaseAuth.getInstance();
    }

    /**
     * Возвращает текущего авторизованного пользователя.
     *
     * @return объект {@link FirebaseUser} или {@code null}, если пользователь не авторизован
     */
    public FirebaseUser getCurrentUser() {
        return mAuth.getCurrentUser();
    }

    /**
     * Выполняет вход пользователя по электронной почте и паролю.
     *
     * @param email    адрес электронной почты
     * @param password пароль
     * @param callback колбэк результата аутентификации
     */
    public void login(String email, String password, AuthCallback callback) {
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        callback.onSuccess();
                    } else {
                        callback.onFailure(task.getException() != null
                                ? task.getException().getMessage()
                                : "Ошибка входа");
                    }
                });
    }

    /**
     * Регистрирует нового пользователя по электронной почте и паролю.
     *
     * @param email    адрес электронной почты
     * @param password пароль
     * @param callback колбэк результата регистрации
     */
    public void register(String email, String password, AuthCallback callback) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        callback.onSuccess();
                    } else {
                        callback.onFailure(task.getException() != null
                                ? task.getException().getMessage()
                                : "Ошибка регистрации");
                    }
                });
    }

    /**
     * Выполняет выход пользователя и сбрасывает локальную базу данных.
     */
    public void logout() {
        mAuth.signOut();
        AppDatabase.reset();
    }

    /**
     * Колбэк для операций аутентификации.
     */
    public interface AuthCallback {

        /**
         * Вызывается при успешной операции.
         */
        void onSuccess();

        /**
         * Вызывается при ошибке операции.
         *
         * @param errorMessage текст ошибки
         */
        void onFailure(String errorMessage);
    }
}
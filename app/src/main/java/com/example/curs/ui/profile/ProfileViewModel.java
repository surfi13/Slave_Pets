package com.example.curs.ui.profile;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.curs.data.remote.AuthFacade;
import com.example.curs.data.local.AppDatabase;
import com.example.curs.data.local.UserDao;
import com.example.curs.data.local.UserEntity;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * ViewModel профиля пользователя.
 * <p>
 * Загружает данные пользователя из локальной базы и Firestore,
 * сохраняет изменения профиля и выполняет выход из аккаунта.
 */
public class ProfileViewModel extends AndroidViewModel {

    /** Фасад для работы с аутентификацией. */
    private final AuthFacade authFacade;

    /** Экземпляр Firestore. */
    private final FirebaseFirestore db;

    /** Пул для выполнения операций с локальной базой в фоне. */
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    /** Данные пользователя. */
    private final MutableLiveData<UserEntity> user = new MutableLiveData<>();

    /** Состояние загрузки. */
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    /** Текст ошибки. */
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    /** Признак успешного сохранения профиля. */
    private final MutableLiveData<Boolean> isSaved = new MutableLiveData<>(false);

    /** Экземпляр приложения. */
    private final Application app;

    /**
     * Создаёт ViewModel и запускает загрузку пользователя.
     *
     * @param application экземпляр приложения
     */
    public ProfileViewModel(@NonNull Application application) {
        super(application);
        this.app = application;
        authFacade = new AuthFacade();
        db = FirebaseFirestore.getInstance();
        loadUser();
    }

    /**
     * Возвращает DAO для работы с пользователями.
     *
     * @return объект {@link UserDao}
     */
    private UserDao userDao() {
        return AppDatabase.getDatabase(app).userDao();
    }

    /**
     * Возвращает данные пользователя.
     *
     * @return {@link LiveData} с объектом {@link UserEntity}
     */
    public LiveData<UserEntity> getUser() {
        return user;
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
     * Возвращает текст ошибки.
     *
     * @return {@link LiveData} с текстом ошибки
     */
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    /**
     * Возвращает признак успешного сохранения профиля.
     *
     * @return {@link LiveData} с признаком сохранения
     */
    public LiveData<Boolean> getIsSaved() {
        return isSaved;
    }

    /**
     * Загружает данные текущего пользователя из локальной базы и Firestore.
     */
    public void loadUser() {
        FirebaseUser fbUser = authFacade.getCurrentUser();
        if (fbUser == null) return;

        String uid = fbUser.getUid();
        String email = fbUser.getEmail();

        executor.execute(() -> {
            UserEntity local = userDao().getUserById(uid);
            if (local == null) {
                local = new UserEntity();
                local.id = uid;
                local.email = email != null ? email : "";
                local.name = "";
                local.isSynced = false;
                userDao().insertUser(local);
            }
            user.postValue(local);

            db.collection("users").document(uid).get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            UserEntity remote = doc.toObject(UserEntity.class);
                            if (remote != null) {
                                remote.isSynced = true;
                                executor.execute(() -> userDao().insertUser(remote));
                                user.postValue(remote);
                            }
                        }
                    });
        });
    }

    /**
     * Сохраняет имя пользователя в локальной базе и Firestore.
     *
     * @param newName новое имя пользователя
     */
    public void saveProfile(String newName) {
        UserEntity current = user.getValue();
        if (current == null) return;

        if (newName == null || newName.trim().isEmpty()) {
            errorMessage.setValue("Имя не может быть пустым");
            return;
        }

        isLoading.setValue(true);

        executor.execute(() -> {
            current.name = newName.trim();
            current.isSynced = false;
            userDao().insertUser(current);

            db.collection("users").document(current.id)
                    .set(current)
                    .addOnSuccessListener(aVoid -> {
                        current.isSynced = true;
                        executor.execute(() -> userDao().insertUser(current));
                        isLoading.postValue(false);
                        isSaved.postValue(true);
                    })
                    .addOnFailureListener(e -> {
                        isLoading.postValue(false);
                        errorMessage.postValue("Нет сети. Имя сохранено локально и синхронизируется позже.");
                    });
        });
    }

    /**
     * Выполняет выход пользователя из аккаунта.
     */
    public void logout() {
        authFacade.logout();
    }
}
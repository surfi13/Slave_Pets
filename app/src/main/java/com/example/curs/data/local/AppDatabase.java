package com.example.curs.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Главный класс локальной базы данных Room для приложения.
 * <p>
 * Содержит таблицы питомцев, пользователей, вакцинаций и справочников.
 * База создаётся отдельно для каждого авторизованного пользователя,
 * чтобы данные разных аккаунтов не смешивались на одном устройстве.
 */
@Database(
        entities = {
                PetEntity.class,
                UserEntity.class,
                VaccinationEntity.class,
                VaccineTypeEntity.class,
                VaccineDrugEntity.class,
                ClinicEntity.class,
                CatalogMetaEntity.class
        },
        version = 9,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    /**
     * Возвращает DAO для работы с питомцами.
     *
     * @return объект {@link PetDao}
     */
    public abstract PetDao petDao();

    /**
     * Возвращает DAO для работы с пользователями.
     *
     * @return объект {@link UserDao}
     */
    public abstract UserDao userDao();

    /**
     * Возвращает DAO для работы с записями медкарты.
     *
     * @return объект {@link VaccinationDao}
     */
    public abstract VaccinationDao vaccinationDao();

    /**
     * Возвращает DAO для работы со справочниками.
     *
     * @return объект {@link CatalogDao}
     */
    public abstract CatalogDao catalogDao();

    /** Единственный экземпляр базы данных. */
    private static volatile AppDatabase INSTANCE;

    /** UID пользователя, для которого в данный момент открыта база. */
    private static String currentUid;

    /**
     * Возвращает экземпляр базы данных для текущего пользователя.
     * <p>
     * Если база ещё не создана или текущий UID изменился, создаётся новая база
     * с именем {@code pet_database_<uid>.db}. При смене пользователя предыдущее
     * соединение закрывается.
     *
     * @param context контекст приложения
     * @return экземпляр {@link AppDatabase}
     */
    public static AppDatabase getDatabase(final Context context) {
        String uid = currentUid();
        if (INSTANCE == null || !uid.equals(currentUid)) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null || !uid.equals(currentUid)) {
                    if (INSTANCE != null) INSTANCE.close();
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "pet_database_" + uid + ".db")
                            .fallbackToDestructiveMigration()
                            .build();
                    currentUid = uid;
                }
            }
        }
        return INSTANCE;
    }

    /**
     * Сбрасывает текущий экземпляр базы данных.
     * <p>
     * Закрывает соединение и обнуляет сохранённый UID. Метод следует
     * вызывать при выходе из аккаунта или смене пользователя.
     */
    public static synchronized void reset() {
        if (INSTANCE != null) {
            INSTANCE.close();
            INSTANCE = null;
        }
        currentUid = null;
    }

    /**
     * Возвращает UID текущего авторизованного пользователя Firebase.
     * Если пользователь не авторизован, возвращается строка {@code "guest"}.
     *
     * @return UID пользователя или {@code "guest"}
     */
    private static String currentUid() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        return user != null ? user.getUid() : "guest";
    }
}
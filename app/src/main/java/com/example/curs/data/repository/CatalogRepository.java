package com.example.curs.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.lifecycle.LiveData;

import com.example.curs.data.local.AppDatabase;
import com.example.curs.data.local.CatalogDao;
import com.example.curs.data.local.CatalogMetaEntity;
import com.example.curs.data.local.ClinicEntity;
import com.example.curs.data.local.VaccineDrugEntity;
import com.example.curs.data.local.VaccineTypeEntity;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Репозиторий справочников типов прививок, препаратов и клиник.
 * <p>
 * Обеспечивает первичную загрузку справочников из Firestore в локальную базу Room
 * и последующее офлайн-чтение данных из Room.
 */
public class CatalogRepository {

    /** Ключ метаданных, обозначающий факт загрузки справочников. */
    public static final String META_LOADED = "catalog_loaded";

    /** Тег для логирования. */
    private static final String TAG = "CatalogRepo";

    /** DAO для работы со справочниками в локальной базе. */
    private final CatalogDao dao;

    /** Экземпляр Firestore. */
    private final FirebaseFirestore db;

    /** Пул для выполнения операций с локальной базой в фоне. */
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    /** Обработчик главного потока для доставки колбэков. */
    private final Handler main = new Handler(Looper.getMainLooper());

    /**
     * Создаёт репозиторий справочников.
     *
     * @param context контекст приложения
     */
    public CatalogRepository(Context context) {
        this.dao = AppDatabase.getDatabase(context).catalogDao();
        this.db = FirebaseFirestore.getInstance();
    }

    /**
     * Возвращает реактивный список типов прививок из локальной базы.
     *
     * @return {@link LiveData} со списком {@link VaccineTypeEntity}
     */
    public LiveData<List<VaccineTypeEntity>> getTypes() {
        return dao.getTypes();
    }

    /**
     * Возвращает реактивный список препаратов для указанного типа прививки.
     *
     * @param typeId идентификатор типа прививки
     * @return {@link LiveData} со списком {@link VaccineDrugEntity}
     */
    public LiveData<List<VaccineDrugEntity>> getDrugsByType(String typeId) {
        return dao.getDrugsByType(typeId);
    }

    /**
     * Возвращает реактивный список клиник из локальной базы.
     *
     * @return {@link LiveData} со списком {@link ClinicEntity}
     */
    public LiveData<List<ClinicEntity>> getClinics() {
        return dao.getClinics();
    }

    /**
     * Загружает справочники с удалённого сервера, если они ещё не были загружены.
     *
     * @param cb колбэк результата загрузки
     */
    public void loadCatalogIfNeeded(OnCatalogCallback cb) {
        executor.execute(() -> {
            Boolean loaded = dao.isLoaded(META_LOADED);
            if (loaded != null && loaded) {
                Log.d(TAG, "catalog already loaded in Room");
                main.post(cb::onSuccess);
                return;
            }
            downloadFromServer(cb);
        });
    }

    /**
     * Принудительно перезагружает справочники с удалённого сервера.
     *
     * @param cb колбэк результата загрузки
     */
    public void forceReload(OnCatalogCallback cb) {
        executor.execute(() -> downloadFromServer(cb));
    }

    /**
     * Проверяет состояние загрузки справочников синхронно в фоновом потоке.
     *
     * @param cb колбэк с результатом проверки
     */
    public void isLoadedSync(OnLoadedCheck cb) {
        executor.execute(() -> {
            Boolean loaded = dao.isLoaded(META_LOADED);
            int typesCount = dao.getTypesSync() != null ? dao.getTypesSync().size() : 0;
            int clinicsCount = dao.getClinicsSync() != null ? dao.getClinicsSync().size() : 0;
            main.post(() -> cb.onResult(loaded != null && loaded, typesCount, clinicsCount));
        });
    }

    /**
     * Загружает справочники из Firestore и сохраняет их в локальную базу.
     *
     * @param cb колбэк результата загрузки
     */
    private void downloadFromServer(OnCatalogCallback cb) {
        Log.d(TAG, "downloadFromServer start");

        db.collection("vaccine_types").get()
                .addOnSuccessListener(typeSnap -> {
                    List<VaccineTypeEntity> types = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : typeSnap) {
                        VaccineTypeEntity t = doc.toObject(VaccineTypeEntity.class);
                        if (t.id == null || t.id.isEmpty()) t.id = doc.getId();
                        types.add(t);
                    }
                    Log.d(TAG, "types from Firestore: " + types.size());

                    db.collection("vaccine_drugs").get()
                            .addOnSuccessListener(drugSnap -> {
                                List<VaccineDrugEntity> drugs = new ArrayList<>();
                                for (QueryDocumentSnapshot doc : drugSnap) {
                                    VaccineDrugEntity d = doc.toObject(VaccineDrugEntity.class);
                                    if (d.id == null || d.id.isEmpty()) d.id = doc.getId();
                                    drugs.add(d);
                                }
                                Log.d(TAG, "drugs from Firestore: " + drugs.size());

                                db.collection("clinics").get()
                                        .addOnSuccessListener(clinicSnap -> {
                                            List<ClinicEntity> clinics = new ArrayList<>();
                                            for (QueryDocumentSnapshot doc : clinicSnap) {
                                                ClinicEntity c = doc.toObject(ClinicEntity.class);
                                                if (c.id == null || c.id.isEmpty()) c.id = doc.getId();
                                                clinics.add(c);
                                            }
                                            Log.d(TAG, "clinics from Firestore: " + clinics.size());

                                            executor.execute(() -> {
                                                dao.clearTypes();
                                                dao.clearDrugs();
                                                dao.clearClinics();

                                                dao.insertTypes(types);
                                                dao.insertDrugs(drugs);
                                                dao.insertClinics(clinics);

                                                dao.setMeta(new CatalogMetaEntity(
                                                        META_LOADED, true, System.currentTimeMillis()));

                                                Log.d(TAG, "inserted into Room: types="
                                                        + types.size() + ", drugs=" + drugs.size()
                                                        + ", clinics=" + clinics.size());
                                                main.post(cb::onSuccess);
                                            });
                                        })
                                        .addOnFailureListener(e -> {
                                            Log.e(TAG, "clinics error: " + e.getMessage());
                                            main.post(() -> cb.onFailure(e.getMessage()));
                                        });
                            })
                            .addOnFailureListener(e -> {
                                Log.e(TAG, "drugs error: " + e.getMessage());
                                main.post(() -> cb.onFailure(e.getMessage()));
                            });
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "types error: " + e.getMessage());
                    main.post(() -> cb.onFailure(e.getMessage()));
                });
    }

    /**
     * Колбэк результата загрузки справочников.
     */
    public interface OnCatalogCallback {

        /**
         * Вызывается при успешной загрузке.
         */
        void onSuccess();

        /**
         * Вызывается при ошибке загрузки.
         *
         * @param error текст ошибки
         */
        void onFailure(String error);
    }

    /**
     * Колбэк проверки состояния загрузки справочников.
     */
    public interface OnLoadedCheck {

        /**
         * Вызывается с результатом проверки.
         *
         * @param loaded       признак завершённой загрузки
         * @param typesCount   количество типов прививок в локальной базе
         * @param clinicsCount количество клиник в локальной базе
         */
        void onResult(boolean loaded, int typesCount, int clinicsCount);
    }
}
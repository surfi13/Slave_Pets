package com.example.curs.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;

import com.example.curs.data.local.AppDatabase;
import com.example.curs.data.local.VaccinationDao;
import com.example.curs.data.local.VaccinationEntity;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Репозиторий медкарты питомца.
 * <p>
 * Обеспечивает локальное хранение вакцинаций в Room, фоновую синхронизацию
 * с Firestore и загрузку удалённых записей в локальную базу.
 */
public class MedicalRepository {

    /** DAO для работы с вакцинациями в локальной базе. */
    private final VaccinationDao dao;

    /** Экземпляр Firestore. */
    private final FirebaseFirestore db;

    /** Пул для выполнения операций с локальной базой в фоне. */
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    /** Обработчик главного потока для доставки колбэков. */
    private final Handler main = new Handler(Looper.getMainLooper());

    /**
     * Создаёт репозиторий медкарты.
     *
     * @param context контекст приложения
     */
    public MedicalRepository(Context context) {
        this.dao = AppDatabase.getDatabase(context).vaccinationDao();
        this.db = FirebaseFirestore.getInstance();
    }

    /**
     * Возвращает реактивный список вакцинаций для указанного питомца.
     *
     * @param petId идентификатор питомца
     * @return {@link LiveData} со списком {@link VaccinationEntity}
     */
    public LiveData<List<VaccinationEntity>> getVaccinations(String petId) {
        return dao.getVaccinationsByPet(petId);
    }

    /**
     * Добавляет новую запись вакцинации.
     * <p>
     * Сначала сохраняет запись в локальную базу, затем синхронизирует её с Firestore.
     *
     * @param v  объект вакцинации
     * @param cb колбэк результата синхронизации
     */
    public void addVaccination(VaccinationEntity v, OnCompleteCallback cb) {
        v.isSynced = false;
        if (v.id == null) v.id = java.util.UUID.randomUUID().toString();
        if (v.petId == null) v.petId = "";
        if (v.name == null) v.name = "";
        if (v.drug == null) v.drug = "";
        if (v.clinic == null) v.clinic = "";
        if (v.notes == null) v.notes = "";

        executor.execute(() -> {
            dao.insertVaccination(v);
            syncToFirebase(v, cb);
        });
    }

    /**
     * Обновляет существующую запись вакцинации.
     *
     * @param v  объект вакцинации с обновлёнными данными
     * @param cb колбэк результата синхронизации
     */
    public void updateVaccination(VaccinationEntity v, OnCompleteCallback cb) {
        v.isSynced = false;
        executor.execute(() -> {
            dao.updateVaccination(v);
            syncToFirebase(v, cb);
        });
    }

    /**
     * Удаляет запись вакцинации из локальной базы и Firestore.
     *
     * @param v  объект вакцинации для удаления
     * @param cb колбэк результата операции
     */
    public void deleteVaccination(VaccinationEntity v, OnCompleteCallback cb) {
        executor.execute(() -> {
            dao.deleteVaccination(v);
            db.collection("pets").document(v.petId)
                    .collection("vaccinations").document(v.id)
                    .delete()
                    .addOnSuccessListener(a -> main.post(cb::onSuccess))
                    .addOnFailureListener(e -> main.post(() -> cb.onFailure(e.getMessage())));
        });
    }

    /**
     * Синхронизирует запись вакцинации с Firestore.
     *
     * @param v  объект вакцинации
     * @param cb колбэк результата синхронизации
     */
    private void syncToFirebase(VaccinationEntity v, OnCompleteCallback cb) {
        db.collection("pets").document(v.petId)
                .collection("vaccinations").document(v.id)
                .set(v)
                .addOnSuccessListener(a -> {
                    v.isSynced = true;
                    executor.execute(() -> dao.updateVaccination(v));
                    main.post(cb::onSuccess);
                })
                .addOnFailureListener(e -> main.post(() -> cb.onFailure(e.getMessage())));
    }

    /**
     * Подписывается на изменения вакцинаций питомца в Firestore и подгружает
     * удалённые записи в локальную базу.
     *
     * @param petId идентификатор питомца
     * @return объект {@link ListenerRegistration} для отписки
     */
    public ListenerRegistration pullFromFirebase(String petId) {
        return db.collection("pets").document(petId)
                .collection("vaccinations")
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) return;
                    List<VaccinationEntity> remote = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : value) {
                        VaccinationEntity x = doc.toObject(VaccinationEntity.class);
                        if (x == null) continue;
                        if (x.id == null || x.id.isEmpty()) x.id = doc.getId();
                        if (x.petId == null) x.petId = petId;
                        if (x.name == null) x.name = "";
                        if (x.drug == null) x.drug = "";
                        if (x.clinic == null) x.clinic = "";
                        if (x.notes == null) x.notes = "";
                        x.isSynced = true;
                        remote.add(x);
                    }
                    executor.execute(() -> {
                        for (VaccinationEntity x : remote) {
                            VaccinationEntity local = dao.getVaccinationById(x.id);
                            if (local == null || !local.isSynced) {
                                dao.insertVaccination(x);
                            }
                        }
                    });
                });
    }

    /**
     * Отправляет в Firestore все несинхронизированные записи вакцинаций.
     */
    public void syncUnsynced() {
        executor.execute(() -> {
            List<VaccinationEntity> unsynced = dao.getUnsyncedVaccinations();
            for (VaccinationEntity v : unsynced) {
                syncToFirebase(v, new OnCompleteCallback() {
                    @Override public void onSuccess() {}
                    @Override public void onFailure(String error) {}
                });
            }
        });
    }

    /**
     * Колбэк результата операции с вакцинацией.
     */
    public interface OnCompleteCallback {

        /**
         * Вызывается при успешной операции.
         */
        void onSuccess();

        /**
         * Вызывается при ошибке операции.
         *
         * @param error текст ошибки
         */
        void onFailure(String error);
    }
}
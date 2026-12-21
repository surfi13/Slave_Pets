package com.example.curs.data.repository;

import android.app.Application;
import android.util.Log;

import androidx.lifecycle.LiveData;

import com.example.curs.data.local.AppDatabase;
import com.example.curs.data.local.PetDao;
import com.example.curs.data.local.PetEntity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Репозиторий питомцев.
 * <p>
 * Обеспечивает локальное хранение питомцев в Room, фоновую синхронизацию
 * с Firestore и загрузку удалённых записей в локальную базу.
 */
public class PetRepository {

    /** Экземпляр приложения. */
    private final Application app;

    /** Экземпляр Firestore. */
    private final FirebaseFirestore db;

    /** Пул для выполнения операций с локальной базой в фоне. */
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    /**
     * Создаёт репозиторий питомцев.
     *
     * @param application экземпляр приложения
     */
    public PetRepository(Application application) {
        this.app = application;
        this.db = FirebaseFirestore.getInstance();
    }

    /**
     * Возвращает DAO для работы с питомцами.
     *
     * @return объект {@link PetDao}
     */
    private PetDao petDao() {
        return AppDatabase.getDatabase(app).petDao();
    }

    /**
     * Возвращает реактивный список всех питомцев из локальной базы.
     *
     * @return {@link LiveData} со списком {@link PetEntity}
     */
    public LiveData<List<PetEntity>> getAllPets() {
        return petDao().getAllPets();
    }

    /**
     * Сохраняет нового питомца в локальную базу и синхронизирует с Firestore.
     *
     * @param pet объект питомца
     */
    public void savePet(PetEntity pet) {
        executor.execute(() -> {
            pet.isSynced = false;
            petDao().insertPet(pet);
            syncPetToFirebase(pet);
        });
    }

    /**
     * Обновляет данные питомца в локальной базе и синхронизирует с Firestore.
     *
     * @param pet объект питомца с обновлёнными данными
     */
    public void updatePet(PetEntity pet) {
        executor.execute(() -> {
            pet.isSynced = false;
            petDao().updatePet(pet);
            syncPetToFirebase(pet);
        });
    }

    /**
     * Удаляет питомца из локальной базы и Firestore.
     *
     * @param pet объект питомца для удаления
     */
    public void deletePet(PetEntity pet) {
        executor.execute(() -> {
            petDao().deletePet(pet);
            db.collection("pets").document(pet.id).delete()
                    .addOnSuccessListener(aVoid -> Log.d("Delete", "Удалено из Firebase"))
                    .addOnFailureListener(e -> Log.e("Delete", "Ошибка удаления: " + e.getMessage()));
        });
    }

    /**
     * Синхронизирует питомца с Firestore.
     *
     * @param pet объект питомца
     */
    private void syncPetToFirebase(PetEntity pet) {
        db.collection("pets").document(pet.id)
                .set(pet)
                .addOnSuccessListener(aVoid -> {
                    executor.execute(() -> {
                        pet.isSynced = true;
                        petDao().updatePet(pet);
                    });
                })
                .addOnFailureListener(e -> Log.e("Sync", "Ошибка сохранения: " + e.getMessage()));
    }

    /**
     * Отправляет в Firestore всех несинхронизированных питомцев.
     */
    public void syncPendingData() {
        executor.execute(() -> {
            List<PetEntity> unsyncedPets = petDao().getUnsyncedPets();
            for (PetEntity pet : unsyncedPets) {
                syncPetToFirebase(pet);
            }
        });
    }

    /**
     * Загружает питомцев текущего пользователя из Firestore в локальную базу.
     */
    public void fetchPetsFromCloud() {
        String userId = FirebaseAuth.getInstance().getUid();
        if (userId == null) return;

        db.collection("pets")
                .whereEqualTo("ownerId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<PetEntity> cloudPets = queryDocumentSnapshots.toObjects(PetEntity.class);
                    executor.execute(() -> {
                        for (PetEntity pet : cloudPets) {
                            pet.isSynced = true;
                            petDao().insertPet(pet);
                        }
                    });
                })
                .addOnFailureListener(e -> Log.e("Sync", "Ошибка скачивания: " + e.getMessage()));
    }

    /**
     * Возвращает питомца по его идентификатору.
     *
     * @param id идентификатор питомца
     * @return объект {@link PetEntity} или {@code null}, если не найден
     */
    public PetEntity getPetById(String id) {
        return petDao().getPetById(id);
    }
}
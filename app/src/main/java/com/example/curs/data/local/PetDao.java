package com.example.curs.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

/**
 * DAO для работы с питомцами, хранящимися в локальной базе данных.
 */
@Dao
public interface PetDao {

    /**
     * Возвращает реактивный список всех питомцев.
     *
     * @return {@link LiveData} со списком {@link PetEntity}
     */
    @Query("SELECT * FROM pets")
    LiveData<List<PetEntity>> getAllPets();

    /**
     * Вставляет питомца в локальную базу или заменяет существующую запись.
     *
     * @param pet объект питомца для сохранения
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertPet(PetEntity pet);

    /**
     * Обновляет существующую запись питомца.
     *
     * @param pet объект питомца с обновлёнными данными
     */
    @Update
    void updatePet(PetEntity pet);

    /**
     * Удаляет питомца из локальной базы.
     *
     * @param pet объект питомца для удаления
     */
    @Delete
    void deletePet(PetEntity pet);

    /**
     * Возвращает список питомцев, которые ещё не синхронизированы с удалённой базой.
     *
     * @return список несинхронизированных {@link PetEntity}
     */
    @Query("SELECT * FROM pets WHERE isSynced = 0")
    List<PetEntity> getUnsyncedPets();

    /**
     * Возвращает питомца по его идентификатору.
     *
     * @param id идентификатор питомца
     * @return объект {@link PetEntity} или {@code null}, если не найден
     */
    @Query("SELECT * FROM pets WHERE id = :id LIMIT 1")
    PetEntity getPetById(String id);
}
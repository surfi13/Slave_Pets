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
 * DAO для работы с записями вакцинаций, хранящимися в локальной базе данных.
 */
@Dao
public interface VaccinationDao {

    /**
     * Возвращает реактивный список вакцинаций для указанного питомца,
     * отсортированный по дате проведения.
     *
     * @param petId идентификатор питомца
     * @return {@link LiveData} со списком {@link VaccinationEntity}
     */
    @Query("SELECT * FROM vaccinations WHERE petId = :petId ORDER BY date DESC")
    LiveData<List<VaccinationEntity>> getVaccinationsByPet(String petId);

    /**
     * Синхронно возвращает список вакцинаций для указанного питомца.
     *
     * @param petId идентификатор питомца
     * @return список {@link VaccinationEntity}
     */
    @Query("SELECT * FROM vaccinations WHERE petId = :petId ORDER BY date DESC")
    List<VaccinationEntity> getVaccinationsByPetSync(String petId);

    /**
     * Вставляет вакцинацию в локальную базу или заменяет существующую запись.
     *
     * @param vaccination объект вакцинации для сохранения
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertVaccination(VaccinationEntity vaccination);

    /**
     * Вставляет список вакцинаций, заменяя существующие записи при совпадении идентификаторов.
     *
     * @param list список вакцинаций для сохранения
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<VaccinationEntity> list);

    /**
     * Обновляет существующую запись вакцинации.
     *
     * @param vaccination объект вакцинации с обновлёнными данными
     */
    @Update
    void updateVaccination(VaccinationEntity vaccination);

    /**
     * Удаляет вакцинацию из локальной базы.
     *
     * @param vaccination объект вакцинации для удаления
     */
    @Delete
    void deleteVaccination(VaccinationEntity vaccination);

    /**
     * Удаляет все записи вакцинаций для указанного питомца.
     *
     * @param petId идентификатор питомца
     */
    @Query("DELETE FROM vaccinations WHERE petId = :petId")
    void deleteByPet(String petId);

    /**
     * Возвращает список вакцинаций, которые ещё не синхронизированы с удалённой базой.
     *
     * @return список несинхронизированных {@link VaccinationEntity}
     */
    @Query("SELECT * FROM vaccinations WHERE isSynced = 0")
    List<VaccinationEntity> getUnsyncedVaccinations();

    /**
     * Возвращает вакцинацию по её идентификатору.
     *
     * @param id идентификатор вакцинации
     * @return объект {@link VaccinationEntity} или {@code null}, если не найден
     */
    @Query("SELECT * FROM vaccinations WHERE id = :id LIMIT 1")
    VaccinationEntity getVaccinationById(String id);
}
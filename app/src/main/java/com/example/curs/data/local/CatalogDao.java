package com.example.curs.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

/**
 * DAO для работы со справочниками и метаданными их загрузки.
 * <p>
 * Справочники хранятся локально в Room после первичной загрузки из Firestore
 * и далее читаются офлайн.
 */
@Dao
public interface CatalogDao {

    /**
     * Возвращает реактивный список всех типов прививок, отсортированный по названию.
     *
     * @return {@link LiveData} со списком {@link VaccineTypeEntity}
     */
    @Query("SELECT * FROM vaccine_types ORDER BY name")
    LiveData<List<VaccineTypeEntity>> getTypes();

    /**
     * Синхронно возвращает список всех типов прививок, отсортированный по названию.
     *
     * @return список {@link VaccineTypeEntity}
     */
    @Query("SELECT * FROM vaccine_types ORDER BY name")
    List<VaccineTypeEntity> getTypesSync();

    /**
     * Вставляет или заменяет список типов прививок.
     *
     * @param list список типов для сохранения
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertTypes(List<VaccineTypeEntity> list);

    /**
     * Удаляет все типы прививок из локальной базы.
     */
    @Query("DELETE FROM vaccine_types")
    void clearTypes();

    /**
     * Возвращает реактивный список препаратов для указанного типа прививки,
     * отсортированный по названию.
     *
     * @param typeId идентификатор типа прививки
     * @return {@link LiveData} со списком {@link VaccineDrugEntity}
     */
    @Query("SELECT * FROM vaccine_drugs WHERE typeId = :typeId ORDER BY name")
    LiveData<List<VaccineDrugEntity>> getDrugsByType(String typeId);

    /**
     * Синхронно возвращает список препаратов для указанного типа прививки.
     *
     * @param typeId идентификатор типа прививки
     * @return список {@link VaccineDrugEntity}
     */
    @Query("SELECT * FROM vaccine_drugs WHERE typeId = :typeId ORDER BY name")
    List<VaccineDrugEntity> getDrugsByTypeSync(String typeId);

    /**
     * Вставляет или заменяет список препаратов.
     *
     * @param list список препаратов для сохранения
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertDrugs(List<VaccineDrugEntity> list);

    /**
     * Удаляет все препараты из локальной базы.
     */
    @Query("DELETE FROM vaccine_drugs")
    void clearDrugs();

    /**
     * Возвращает реактивный список всех клиник, отсортированный по названию.
     *
     * @return {@link LiveData} со списком {@link ClinicEntity}
     */
    @Query("SELECT * FROM clinics ORDER BY name")
    LiveData<List<ClinicEntity>> getClinics();

    /**
     * Синхронно возвращает список всех клиник.
     *
     * @return список {@link ClinicEntity}
     */
    @Query("SELECT * FROM clinics ORDER BY name")
    List<ClinicEntity> getClinicsSync();

    /**
     * Вставляет или заменяет список клиник.
     *
     * @param list список клиник для сохранения
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertClinics(List<ClinicEntity> list);

    /**
     * Удаляет все клиники из локальной базы.
     */
    @Query("DELETE FROM clinics")
    void clearClinics();

    /**
     * Проверяет значение метаданных по ключу, например флаг загрузки справочников.
     *
     * @param key ключ метаданных
     * @return {@code true}, если значение установлено, иначе {@code null} или {@code false}
     */
    @Query("SELECT value FROM catalog_meta WHERE key = :key LIMIT 1")
    Boolean isLoaded(String key);

    /**
     * Сохраняет или заменяет запись метаданных.
     *
     * @param meta объект метаданных
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void setMeta(CatalogMetaEntity meta);
}
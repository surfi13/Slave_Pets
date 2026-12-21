package com.example.curs.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Сущность метаданных справочников, хранимая в локальной базе данных Room.
 * <p>
 * Используется для хранения служебных флагов, например признака того,
 * что справочники уже были загружены с удалённого сервера в локальную базу.
 */
@Entity(tableName = "catalog_meta")
public class CatalogMetaEntity {

    /** Уникальный ключ метаданных. */
    @PrimaryKey
    @NonNull
    public String key;

    /** Значение метаданных. */
    public boolean value;

    /** Время последнего обновления записи в миллисекундах. */
    public long updatedAt;

    /**
     * Создаёт запись метаданных.
     *
     * @param key       уникальный ключ метаданных
     * @param value     значение метаданных
     * @param updatedAt время последнего обновления в миллисекундах
     */
    public CatalogMetaEntity(@NonNull String key, boolean value, long updatedAt) {
        this.key = key;
        this.value = value;
        this.updatedAt = updatedAt;
    }
}
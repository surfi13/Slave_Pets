package com.example.curs.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Сущность вакцинации, хранимая в локальной базе данных.
 */
@Entity(tableName = "vaccinations")
public class VaccinationEntity {

    /** Уникальный идентификатор вакцинации. */
    @PrimaryKey
    @NonNull
    public String id = "";

    /** Идентификатор питомца, к которому относится вакцинация. */
    public String petId;

    /** Идентификатор типа прививки. */
    public String typeId;

    /** Название типа прививки. */
    public String name;

    /** Идентификатор препарата. */
    public String drugId;

    /** Название препарата. */
    public String drug;

    /** Идентификатор клиники. */
    public String clinicId;

    /** Название клиники. */
    public String clinic;

    /** Заметки к вакцинации. */
    public String notes;

    /** Дата проведения вакцинации в миллисекундах. */
    public long date;

    /** Дата ревакцинации в миллисекундах. */
    public long nextDate;

    /** Признак успешной синхронизации записи с удалённой базой. */
    public boolean isSynced;

    /**
     * Создаёт пустую запись вакцинации.
     */
    public VaccinationEntity() {
    }
}
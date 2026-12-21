package com.example.curs.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Сущность типа прививки, хранимая в локальной базе данных.
 */
@Entity(tableName = "vaccine_types")
public class VaccineTypeEntity {

    /** Уникальный идентификатор типа прививки. */
    @PrimaryKey
    @NonNull
    public String id;

    /** Название типа прививки. */
    public String name;

    /** Количество месяцев до следующей ревакцинации. */
    public int revaccinationMonths;
}
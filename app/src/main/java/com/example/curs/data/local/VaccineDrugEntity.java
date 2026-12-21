package com.example.curs.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Сущность препарата для вакцинации, хранимая в локальной базе данных.
 * <p>
 * Связана с типом прививки через поле {@code typeId}.
 */
@Entity(tableName = "vaccine_drugs")
public class VaccineDrugEntity {

    /** Уникальный идентификатор препарата. */
    @PrimaryKey
    @NonNull
    public String id;

    /** Название препарата. */
    public String name;

    /** Идентификатор типа прививки, к которому относится препарат. */
    public String typeId;
}
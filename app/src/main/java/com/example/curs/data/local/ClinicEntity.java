package com.example.curs.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Сущность клиники, хранимая в локальной базе данных.
 * <p>
 * Используется как элемент справочника клиник при выборе места проведения
 * вакцинации в медкарте питомца.
 */
@Entity(tableName = "clinics")
public class ClinicEntity {

    /** Уникальный идентификатор клиники. */
    @PrimaryKey
    @NonNull
    public String id;

    /** Название клиники. */
    public String name;
}
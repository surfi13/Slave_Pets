package com.example.curs.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Сущность питомца, хранимая в локальной базе данных.
 */
@Entity(tableName = "pets")
public class PetEntity {

    /** Уникальный идентификатор питомца. */
    @PrimaryKey
    @NonNull
    public String id;

    /** Имя питомца. */
    public String name;

    /** Идентификатор владельца питомца. */
    public String ownerId;

    /** Вид животного. */
    public String species;

    /** Порода животного. */
    public String breed;

    /** Дата рождения питомца в миллисекундах. */
    public long birthDate;

    /** Ссылка на фотографию питомца. */
    public String photoUrl;

    /** Признак успешной синхронизации записи с удалённой базой. */
    public boolean isSynced;
}
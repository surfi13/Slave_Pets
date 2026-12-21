package com.example.curs.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Сущность пользователя, хранимая в локальной базе данных.
 */
@Entity(tableName = "users")
public class UserEntity {

    /** Уникальный идентификатор пользователя. */
    @PrimaryKey
    @NonNull
    public String id;

    /** Имя пользователя. */
    public String name;

    /** Адрес электронной почты пользователя. */
    public String email;

    /** Хеш пароля пользователя. */
    public String passwordHash;

    /** Признак успешной синхронизации записи с удалённой базой. */
    public boolean isSynced;
}
package com.example.curs.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

/**
 * DAO для работы с пользователями, хранящимися в локальной базе данных.
 */
@Dao
public interface UserDao {

    /**
     * Вставляет пользователя в локальную базу или заменяет существующую запись.
     *
     * @param user объект пользователя для сохранения
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUser(UserEntity user);

    /**
     * Возвращает пользователя по адресу электронной почты.
     *
     * @param email адрес электронной почты пользователя
     * @return объект {@link UserEntity} или {@code null}, если не найден
     */
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    UserEntity getUserByEmail(String email);

    /**
     * Возвращает пользователя по его идентификатору.
     *
     * @param id идентификатор пользователя
     * @return объект {@link UserEntity} или {@code null}, если не найден
     */
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    UserEntity getUserById(String id);

    /**
     * Возвращает список пользователей, которые ещё не синхронизированы с удалённой базой.
     *
     * @return список несинхронизированных {@link UserEntity}
     */
    @Query("SELECT * FROM users WHERE isSynced = 0")
    java.util.List<UserEntity> getUnsyncedUsers();

    /**
     * Отмечает пользователя как синхронизированного с удалённой базой.
     *
     * @param id идентификатор пользователя
     */
    @Query("UPDATE users SET isSynced = 1 WHERE id = :id")
    void markAsSynced(String id);
}
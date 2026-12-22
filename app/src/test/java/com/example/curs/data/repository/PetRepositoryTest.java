package com.example.curs.data.repository;

import static org.junit.Assert.*;

import android.app.Application;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;

import com.example.curs.data.local.AppDatabase;
import com.example.curs.data.local.PetEntity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * Модульный тест репозитория питомцев.
 * Проверяет, что savePet сохраняет питомца в Room и ставит isSynced=false.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class PetRepositoryTest {

    private Application app;
    private PetRepository repo;
    private AppDatabase db;

    @Before
    public void setUp() {
        app = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(app, AppDatabase.class)
                .allowMainThreadQueries()
                .build();
        repo = new PetRepository(app);
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void savePet_setsIsSyncedFalse() {
        PetEntity pet = new PetEntity();
        pet.id = "p1";
        pet.name = "Барсик";
        pet.species = "Кошка";
        pet.ownerId = "u1";

        repo.savePet(pet);

        PetEntity stored = AppDatabase.getDatabase(app).petDao().getPetById("p1");
        assertNotNull(stored);
        assertFalse(stored.isSynced);
    }
}
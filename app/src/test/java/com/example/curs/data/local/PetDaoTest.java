package com.example.curs.data.local;

import static org.junit.Assert.*;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class PetDaoTest {

    private AppDatabase db;
    private PetDao dao;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase.class)
                .allowMainThreadQueries()
                .build();
        dao = db.petDao();
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void insertAndGetPetById() {
        PetEntity pet = new PetEntity();
        pet.id = "p1";
        pet.name = "Барсик";
        pet.species = "Кошка";
        pet.breed = "Британская";
        pet.ownerId = "u1";
        pet.isSynced = false;

        dao.insertPet(pet);

        PetEntity loaded = dao.getPetById("p1");
        assertNotNull(loaded);
        assertEquals("Барсик", loaded.name);
        assertEquals("Кошка", loaded.species);
        assertFalse(loaded.isSynced);
    }

    @Test
    public void getUnsyncedPets_returnsOnlyUnsynced() {
        PetEntity a = new PetEntity();
        a.id = "a"; a.name = "A"; a.isSynced = false;
        PetEntity b = new PetEntity();
        b.id = "b"; b.name = "B"; b.isSynced = true;

        dao.insertPet(a);
        dao.insertPet(b);

        List<PetEntity> unsynced = dao.getUnsyncedPets();
        assertEquals(1, unsynced.size());
        assertEquals("a", unsynced.get(0).id);
    }

    @Test
    public void updatePet_changesName() {
        PetEntity pet = new PetEntity();
        pet.id = "p2";
        pet.name = "Старое";
        dao.insertPet(pet);

        pet.name = "Новое";
        dao.updatePet(pet);

        assertEquals("Новое", dao.getPetById("p2").name);
    }

    @Test
    public void deletePet_removesFromDb() {
        PetEntity pet = new PetEntity();
        pet.id = "p3";
        pet.name = "Мурка";
        dao.insertPet(pet);

        dao.deletePet(pet);

        assertNull(dao.getPetById("p3"));
    }
}
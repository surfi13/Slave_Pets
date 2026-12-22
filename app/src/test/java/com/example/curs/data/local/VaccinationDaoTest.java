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
public class VaccinationDaoTest {

    private AppDatabase db;
    private VaccinationDao dao;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase.class)
                .allowMainThreadQueries()
                .build();
        dao = db.vaccinationDao();
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void insertVaccination_andGetById() {
        VaccinationEntity v = new VaccinationEntity();
        v.id = "v1";
        v.petId = "p1";
        v.typeId = "rabies";
        v.name = "Бешенство";
        v.drugId = "rabies_1";
        v.drug = "Нобивак Rabies";
        v.clinicId = "clinic_1";
        v.clinic = "Ветклиника №1";
        v.date = 1_700_000_000_000L;
        v.nextDate = 1_730_000_000_000L;
        v.isSynced = false;

        dao.insertVaccination(v);

        VaccinationEntity loaded = dao.getVaccinationById("v1");
        assertNotNull(loaded);
        assertEquals("Бешенство", loaded.name);
        assertEquals("Нобивак Rabies", loaded.drug);
    }

    @Test
    public void getUnsyncedVaccinations_returnsOnlyUnsynced() {
        VaccinationEntity a = new VaccinationEntity();
        a.id = "a"; a.petId = "p1"; a.isSynced = false;
        VaccinationEntity b = new VaccinationEntity();
        b.id = "b"; b.petId = "p1"; b.isSynced = true;

        dao.insertVaccination(a);
        dao.insertVaccination(b);

        List<VaccinationEntity> unsynced = dao.getUnsyncedVaccinations();
        assertEquals(1, unsynced.size());
        assertEquals("a", unsynced.get(0).id);
    }

    @Test
    public void updateVaccination_changesNextDate() {
        VaccinationEntity v = new VaccinationEntity();
        v.id = "v2";
        v.petId = "p1";
        v.nextDate = 1000L;
        dao.insertVaccination(v);

        v.nextDate = 2000L;
        dao.updateVaccination(v);

        assertEquals(2000L, dao.getVaccinationById("v2").nextDate);
    }

    @Test
    public void deleteVaccination_removesFromDb() {
        VaccinationEntity v = new VaccinationEntity();
        v.id = "v3";
        v.petId = "p1";
        dao.insertVaccination(v);

        dao.deleteVaccination(v);

        assertNull(dao.getVaccinationById("v3"));
    }
}
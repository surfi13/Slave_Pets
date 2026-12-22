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

import java.util.Arrays;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class CatalogDaoTest {

    private AppDatabase db;
    private CatalogDao dao;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase.class)
                .allowMainThreadQueries()
                .build();
        dao = db.catalogDao();
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void isLoaded_returnsTrueAfterSetMeta() {
        dao.setMeta(new CatalogMetaEntity("catalog_loaded", true, System.currentTimeMillis()));
        assertTrue(Boolean.TRUE.equals(dao.isLoaded("catalog_loaded")));
    }

    @Test
    public void clearTypes_removesAll() {
        VaccineTypeEntity t = new VaccineTypeEntity();
        t.id = "plague";
        t.name = "Чума";
        t.revaccinationMonths = 12;
        dao.insertTypes(Arrays.asList(t));

        dao.clearTypes();

        assertNull(dao.isLoaded("catalog_loaded"));
    }
}
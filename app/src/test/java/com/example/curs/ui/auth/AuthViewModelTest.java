package com.example.curs.ui.auth;

import static org.junit.Assert.*;

import android.app.Application;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.test.core.app.ApplicationProvider;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class AuthViewModelTest {

    @Rule
    public InstantTaskExecutorRule rule = new InstantTaskExecutorRule();

    @Test
    public void authenticate_emptyFields_setsError() {
        Application app = ApplicationProvider.getApplicationContext();
        AuthViewModel vm = new AuthViewModel(app);

        vm.authenticate("Пользователь", "", "");

        assertEquals("Заполните все поля", vm.getErrorMessage().getValue());
    }

    @Test
    public void toggleMode_changesRegisterFlag() {
        Application app = ApplicationProvider.getApplicationContext();
        AuthViewModel vm = new AuthViewModel(app);

        vm.toggleMode();
        assertTrue(Boolean.TRUE.equals(vm.getIsRegisterMode().getValue()));

        vm.toggleMode();
        assertFalse(Boolean.TRUE.equals(vm.getIsRegisterMode().getValue()));
    }
}
package com.example.curs.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.curs.R;
import com.example.curs.ui.auth.AuthActivity;
import com.example.curs.ui.settings.SettingsActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Фрагмент профиля пользователя.
 * <p>
 * Отображает электронную почту и предоставляет доступ к смене пароля,
 * настройкам и выходу из аккаунта.
 */
public class ProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextInputEditText etEmail = view.findViewById(R.id.etEmail);
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (etEmail != null && user != null) {
            etEmail.setText(user.getEmail() != null ? user.getEmail() : "");
        }

        MaterialButton btnChangePassword = view.findViewById(R.id.btnChangePassword);
        if (btnChangePassword != null) {
            btnChangePassword.setOnClickListener(v ->
                    Toast.makeText(getContext(), "Смена пароля", Toast.LENGTH_SHORT).show());
        }

        MaterialButton btnSettings = view.findViewById(R.id.btnSettings);
        if (btnSettings != null) {
            btnSettings.setOnClickListener(v ->
                    startActivity(new Intent(getContext(), SettingsActivity.class)));
        }

        MaterialButton btnLogout = view.findViewById(R.id.btnLogout);
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                FirebaseAuth.getInstance().signOut();
                if (getActivity() != null) {
                    startActivity(new Intent(getActivity(), AuthActivity.class));
                    getActivity().finish();
                }
            });
        }
    }
}
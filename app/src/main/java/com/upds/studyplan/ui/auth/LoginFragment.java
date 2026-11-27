package com.upds.studyplan.ui.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.google.android.material.snackbar.Snackbar;
import com.upds.studyplan.R;
import com.upds.studyplan.databinding.FragmentLoginBinding;

/**
 * Pantalla de bienvenida e inicio de sesión (Google, Apple/iCloud o Modo Local).
 * // Implementa HU-00A: Inicio de Sesión Federado y Modo Local
 */
public class LoginFragment extends Fragment {

    private FragmentLoginBinding binding;
    private AuthViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentLoginBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        aplicarInsetsInferiores(view);
        configurarEventos();
        observarViewModel(view);
    }

    private void aplicarInsetsInferiores(@NonNull View rootView) {
        final int padLeft = rootView.getPaddingLeft();
        final int padTop = rootView.getPaddingTop();
        final int padRight = rootView.getPaddingRight();
        final int padBottom = rootView.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(padLeft, padTop, padRight, padBottom + systemBars.bottom);
            return insets;
        });
    }

    private void configurarEventos() {
        binding.btnLoginGoogle.setOnClickListener(v -> viewModel.iniciarConGoogle());
        binding.btnLoginApple.setOnClickListener(v -> viewModel.iniciarConApple());
        binding.btnContinuarLocal.setOnClickListener(v -> viewModel.iniciarModoLocal());
    }

    private void observarViewModel(@NonNull View rootView) {
        viewModel.getCargando().observe(getViewLifecycleOwner(), cargando -> {
            boolean activo = Boolean.TRUE.equals(cargando);
            binding.progressAuth.setVisibility(activo ? View.VISIBLE : View.GONE);
            binding.btnContinuarLocal.setEnabled(!activo);
            binding.btnLoginGoogle.setEnabled(!activo);
            binding.btnLoginApple.setEnabled(!activo);
        });

        viewModel.getMensajeEstado().observe(getViewLifecycleOwner(), mensaje -> {
            if (mensaje != null && !mensaje.isEmpty()) {
                Snackbar.make(rootView, mensaje, Snackbar.LENGTH_LONG).show();
                viewModel.limpiarMensajeEstado();
            }
        });

        viewModel.getAutenticacionExitosa().observe(getViewLifecycleOwner(), exitosa -> {
            if (Boolean.TRUE.equals(exitosa)) {
                viewModel.consumirAutenticacionExitosa();
                NavController navController = Navigation.findNavController(rootView);
                if (navController.getCurrentDestination() != null
                        && navController.getCurrentDestination().getId() == R.id.loginFragment) {
                    navController.navigate(R.id.action_login_to_home);
                }
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

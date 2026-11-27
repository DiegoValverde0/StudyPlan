package com.upds.studyplan.ui.estadisticas;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.upds.studyplan.R;
import com.upds.studyplan.databinding.DialogLogroBinding;

/**
 * Diálogo modal de motivación y celebración al cumplir la meta semanal de estudio.
 * // Implementa HU-16: Pantalla / Diálogo de Motivación (Logros)
 */
public class LogroDialogFragment extends DialogFragment {

    public static final String TAG = "LogroDialogFragment";
    public static final String REQUEST_KEY_VOLVER_INICIO = "logro_request_volver_inicio";
    private static final String ARG_MENSAJE = "arg_mensaje";

    private DialogLogroBinding binding;

    @NonNull
    public static LogroDialogFragment newInstance(@Nullable String mensaje) {
        LogroDialogFragment fragment = new LogroDialogFragment();
        Bundle args = new Bundle();
        args.putString(ARG_MENSAJE, mensaje);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = DialogLogroBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String mensaje = getArguments() != null ? getArguments().getString(ARG_MENSAJE) : null;
        if (mensaje != null && !mensaje.trim().isEmpty()) {
            binding.tvMensajeLogro.setText(mensaje);
        } else {
            binding.tvMensajeLogro.setText(R.string.logro_mensaje_default);
        }

        binding.btnVolverInicio.setOnClickListener(v -> {
            getParentFragmentManager().setFragmentResult(REQUEST_KEY_VOLVER_INICIO, Bundle.EMPTY);
            dismiss();
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null && dialog.getWindow() != null) {
            Window window = dialog.getWindow();
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = (int) (requireContext().getResources().getDisplayMetrics().widthPixels * 0.88);
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

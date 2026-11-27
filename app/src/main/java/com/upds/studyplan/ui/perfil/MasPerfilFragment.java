package com.upds.studyplan.ui.perfil;

import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.upds.studyplan.R;
import com.upds.studyplan.data.entity.Estudiante;
import com.upds.studyplan.data.entity.Materia;
import com.upds.studyplan.data.entity.MetaSemanal;
import com.upds.studyplan.databinding.DialogMateriaBinding;
import com.upds.studyplan.databinding.FragmentMasPerfilBinding;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Pantalla de Perfil, Cuenta, Sincronización, Meta Semanal, Gestión de Materias y Cierre de Sesión.
 * // Implementa HU-00B, HU-00C (QA-00C) y administración local de materias/metas
 */
public class MasPerfilFragment extends Fragment {

    private FragmentMasPerfilBinding binding;
    private MasPerfilViewModel viewModel;
    private MateriaAdapter materiaAdapter;

    @Nullable
    private Estudiante estudianteActual;
    private double metaHorasActual = MetaSemanal.HORAS_OBJETIVO_DEFAULT;
    private final List<Materia> materiasActuales = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentMasPerfilBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(MasPerfilViewModel.class);

        configurarListaMaterias();
        configurarAcciones();
        observarViewModel(view);
    }

    private void configurarListaMaterias() {
        materiaAdapter = new MateriaAdapter(new MateriaAdapter.OnMateriaActionListener() {
            @Override
            public void onEditar(@NonNull Materia materia) {
                mostrarDialogoMateria(materia);
            }

            @Override
            public void onEliminar(@NonNull Materia materia) {
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(R.string.eliminar)
                        .setMessage(getString(R.string.confirmar_eliminar_materia, materia.getNombre()))
                        .setNegativeButton(R.string.cancelar, null)
                        .setPositiveButton(R.string.eliminar, (dialog, which) ->
                                viewModel.eliminarMateria(materia)
                        )
                        .show();
            }
        });
        binding.rvMateriasPerfil.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvMateriasPerfil.setAdapter(materiaAdapter);
    }

    private void configurarAcciones() {
        binding.btnEditarNombrePerfil.setOnClickListener(v -> mostrarDialogoEditarNombre());

        binding.btnSincronizarAhora.setOnClickListener(v -> {
            if (estudianteActual != null) {
                viewModel.sincronizarAhora(estudianteActual.getIdEstudiante());
            }
        });

        binding.btnVincularCuenta.setOnClickListener(v -> viewModel.solicitarVincularCuenta());

        binding.btnEditarMetaSemanal.setOnClickListener(v -> mostrarDialogoEditarMeta());

        binding.btnNuevaMateria.setOnClickListener(v -> mostrarDialogoMateria(null));

        // HU-00C / QA-00C: Solicitar confirmación advirtiendo cambios pendientes antes de cerrar sesión
        binding.btnCerrarSesion.setOnClickListener(v ->
                viewModel.consultarPendientesSync(this::mostrarDialogoConfirmarLogout)
        );
    }

    private void observarViewModel(@NonNull View rootView) {
        viewModel.getEstudianteActivo().observe(getViewLifecycleOwner(), estudiante -> {
            estudianteActual = estudiante;
            if (estudiante == null) {
                return;
            }
            binding.tvPerfilNombre.setText(estudiante.getNombre());

            String correo = estudiante.getCorreo();
            binding.tvPerfilCorreo.setText(
                    correo != null && !correo.trim().isEmpty()
                            ? correo
                            : getString(R.string.modo_local_subtitulo)
            );

            String avatar = estudiante.getAvatarUri();
            if (avatar != null && !avatar.trim().isEmpty()) {
                binding.ivPerfilAvatar.setImageURI(Uri.parse(avatar));
            } else {
                binding.ivPerfilAvatar.setImageResource(R.drawable.ic_default_avatar);
            }

            boolean esLocal = Estudiante.PROVEEDOR_LOCAL.equals(estudiante.getProveedorAuth());
            if (Estudiante.PROVEEDOR_GOOGLE.equals(estudiante.getProveedorAuth())) {
                binding.chipProveedorAuth.setText(R.string.proveedor_google);
            } else if (Estudiante.PROVEEDOR_APPLE.equals(estudiante.getProveedorAuth())) {
                binding.chipProveedorAuth.setText(R.string.proveedor_apple);
            } else {
                binding.chipProveedorAuth.setText(R.string.proveedor_local);
            }

            binding.btnVincularCuenta.setVisibility(esLocal ? View.VISIBLE : View.GONE);
            binding.btnSincronizarAhora.setVisibility(esLocal ? View.GONE : View.VISIBLE);

            if (estudiante.getUltimaSincronizacion() > 0L) {
                String fechaSync = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                        .format(new Date(estudiante.getUltimaSincronizacion()));
                binding.tvUltimaSincronizacion.setText(getString(R.string.sincronizado_en, fechaSync));
            } else {
                binding.tvUltimaSincronizacion.setText(R.string.sin_sincronizacion_aun);
            }
        });

        viewModel.getMetaSemanalActiva().observe(getViewLifecycleOwner(), meta -> {
            metaHorasActual = (meta != null && meta.getHorasObjetivo() > 0)
                    ? meta.getHorasObjetivo()
                    : MetaSemanal.HORAS_OBJETIVO_DEFAULT;
            binding.tvMetaSemanalActualPerfil.setText(
                    getString(R.string.meta_horas_semana_formato, metaHorasActual)
            );
        });

        viewModel.getMaterias().observe(getViewLifecycleOwner(), materias -> {
            materiasActuales.clear();
            if (materias != null) {
                materiasActuales.addAll(materias);
            }
            materiaAdapter.submitList(materias);
        });

        viewModel.getMensajeUi().observe(getViewLifecycleOwner(), mensaje -> {
            if (mensaje != null && !mensaje.isEmpty()) {
                Snackbar.make(rootView, mensaje, Snackbar.LENGTH_LONG).show();
                viewModel.limpiarMensajeUi();
            }
        });

        viewModel.getSesionCerrada().observe(getViewLifecycleOwner(), cerrada -> {
            if (Boolean.TRUE.equals(cerrada) && isAdded()) {
                viewModel.consumirSesionCerrada();
                NavController navController = Navigation.findNavController(rootView);
                if (navController.getCurrentDestination() != null
                        && navController.getCurrentDestination().getId() == R.id.nav_mas) {
                    navController.navigate(R.id.action_mas_to_login);
                }
            }
        });
    }

    private void mostrarDialogoEditarNombre() {
        if (estudianteActual == null) {
            return;
        }
        EditText input = crearInputDialogo(estudianteActual.getNombre(), InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.editar_nombre_perfil)
                .setView(envolverConPadding(input))
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.guardar, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String nuevo = input.getText().toString().trim();
            if (nuevo.isEmpty()) {
                input.setError(getString(R.string.error_nombre_perfil));
                return;
            }
            if (estudianteActual != null) {
                viewModel.actualizarNombre(estudianteActual, nuevo);
            }
            dialog.dismiss();
        }));
        dialog.show();
    }

    private void mostrarDialogoEditarMeta() {
        if (estudianteActual == null) {
            return;
        }
        EditText input = crearInputDialogo(
                String.format(Locale.US, "%.1f", metaHorasActual),
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL
        );
        input.setHint(R.string.horas_objetivo_hint);

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.editar_meta_semanal)
                .setView(envolverConPadding(input))
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.guardar, null)
                .create();

        int idEstudiante = estudianteActual.getIdEstudiante();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            try {
                double horas = Double.parseDouble(input.getText().toString().trim().replace(',', '.'));
                if (horas <= 0.0 || horas > 168.0) {
                    input.setError(getString(R.string.error_meta_invalida));
                    return;
                }
                viewModel.actualizarMetaSemanal(idEstudiante, horas);
                dialog.dismiss();
            } catch (NumberFormatException e) {
                input.setError(getString(R.string.error_meta_invalida));
            }
        }));
        dialog.show();
    }

    private void mostrarDialogoMateria(@Nullable Materia materiaEditar) {
        if (estudianteActual == null) {
            return;
        }
        DialogMateriaBinding dialogBinding = DialogMateriaBinding.inflate(getLayoutInflater());
        if (materiaEditar != null) {
            dialogBinding.etNombreMateria.setText(materiaEditar.getNombre());
            seleccionarChipColor(dialogBinding, materiaEditar.getColorEtiqueta());
            seleccionarChipIcono(dialogBinding, materiaEditar.getIconoNombre());
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(materiaEditar == null ? R.string.nueva_materia : R.string.editar_materia)
                .setView(dialogBinding.getRoot())
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.guardar, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String nombre = dialogBinding.etNombreMateria.getText() != null
                    ? dialogBinding.etNombreMateria.getText().toString().trim()
                    : "";
            if (nombre.isEmpty()) {
                dialogBinding.tilNombreMateria.setError(getString(R.string.error_nombre_materia));
                return;
            }
            if (existeMateriaConNombre(nombre, materiaEditar != null ? materiaEditar.getIdMateria() : -1)) {
                dialogBinding.tilNombreMateria.setError(getString(R.string.error_materia_duplicada));
                return;
            }
            dialogBinding.tilNombreMateria.setError(null);
            String colorHex = obtenerColorSeleccionado(dialogBinding);
            String iconoNombre = obtenerIconoSeleccionado(dialogBinding);

            if (materiaEditar == null) {
                viewModel.crearMateria(estudianteActual.getIdEstudiante(), nombre, colorHex, iconoNombre);
            } else {
                viewModel.actualizarMateria(materiaEditar, nombre, colorHex, iconoNombre);
            }
            dialog.dismiss();
        }));
        dialog.show();
    }

    private boolean existeMateriaConNombre(@NonNull String nombre, int idExcluir) {
        for (Materia existente : materiasActuales) {
            if (existente.getIdMateria() != idExcluir
                    && existente.getNombre().trim().equalsIgnoreCase(nombre)) {
                return true;
            }
        }
        return false;
    }

    private void mostrarDialogoConfirmarLogout(int cambiosPendientes) {
        if (!isAdded()) {
            return;
        }
        String mensaje = cambiosPendientes > 0
                ? getResources().getQuantityString(
                        R.plurals.confirmar_cerrar_sesion_pendientes,
                        cambiosPendientes,
                        cambiosPendientes
                )
                : getString(R.string.confirmar_cerrar_sesion_msg);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.confirmar_cerrar_sesion_titulo)
                .setMessage(mensaje)
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.cerrar_sesion, (dialog, which) ->
                        viewModel.confirmarCerrarSesion()
                )
                .show();
    }

    private EditText crearInputDialogo(@NonNull String textoInicial, int inputType) {
        EditText editText = new EditText(requireContext());
        editText.setText(textoInicial);
        editText.setInputType(inputType);
        int minHeightPx = (int) (48 * getResources().getDisplayMetrics().density);
        editText.setMinHeight(minHeightPx);
        return editText;
    }

    private View envolverConPadding(@NonNull View inner) {
        FrameLayout container = new FrameLayout(requireContext());
        int padH = (int) (20 * getResources().getDisplayMetrics().density);
        int padV = (int) (12 * getResources().getDisplayMetrics().density);
        container.setPadding(padH, padV, padH, padV);
        container.addView(inner);
        return container;
    }

    @NonNull
    private String obtenerColorSeleccionado(@NonNull DialogMateriaBinding db) {
        int id = db.chipGroupColorMateria.getCheckedChipId();
        if (id == R.id.chipColorNaranja) return "#E67E22";
        if (id == R.id.chipColorVerde) return "#2ECC71";
        if (id == R.id.chipColorPurpura) return "#9B59B6";
        if (id == R.id.chipColorRojo) return "#E74C3C";
        if (id == R.id.chipColorTurquesa) return "#1ABC9C";
        return "#3498DB";
    }

    private void seleccionarChipColor(@NonNull DialogMateriaBinding db, @NonNull String hex) {
        switch (hex.toUpperCase(Locale.US)) {
            case "#E67E22":
                db.chipColorNaranja.setChecked(true);
                break;
            case "#2ECC71":
                db.chipColorVerde.setChecked(true);
                break;
            case "#9B59B6":
                db.chipColorPurpura.setChecked(true);
                break;
            case "#E74C3C":
                db.chipColorRojo.setChecked(true);
                break;
            case "#1ABC9C":
                db.chipColorTurquesa.setChecked(true);
                break;
            default:
                db.chipColorAzul.setChecked(true);
                break;
        }
    }

    @NonNull
    private String obtenerIconoSeleccionado(@NonNull DialogMateriaBinding db) {
        int id = db.chipGroupIconoMateria.getCheckedChipId();
        if (id == R.id.chipIconoCalculo) return "ic_calculate";
        if (id == R.id.chipIconoCiencia) return "ic_science";
        if (id == R.id.chipIconoCodigo) return "ic_code";
        return "ic_book";
    }

    private void seleccionarChipIcono(@NonNull DialogMateriaBinding db, @NonNull String icono) {
        switch (icono) {
            case "ic_calculate":
                db.chipIconoCalculo.setChecked(true);
                break;
            case "ic_science":
                db.chipIconoCiencia.setChecked(true);
                break;
            case "ic_code":
                db.chipIconoCodigo.setChecked(true);
                break;
            default:
                db.chipIconoLibro.setChecked(true);
                break;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

package com.upds.studyplan.ui.registro;

import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Filter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.google.android.material.chip.Chip;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;
import com.upds.studyplan.R;
import com.upds.studyplan.data.entity.Materia;
import com.upds.studyplan.data.entity.SesionEstudio;
import com.upds.studyplan.databinding.FragmentRegistroSesionBinding;
import com.upds.studyplan.ui.estadisticas.LogroDialogFragment;
import com.upds.studyplan.utils.DateUtils;
import com.upds.studyplan.utils.TimeValidator;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla de creación y edición de sesiones de estudio con selectores Material 3 y validación MVVM.
 * // Implementa HU-05, HU-06, HU-07, HU-08, HU-09 y disparo de HU-16
 */
public class RegistroSesionFragment extends Fragment {

    private FragmentRegistroSesionBinding binding;
    private RegistroViewModel viewModel;
    private final List<Materia> listaMaterias = new ArrayList<>();
    private boolean sesionCargadaEnUi = false;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentRegistroSesionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(RegistroViewModel.class);

        int idSesionArg = getArguments() != null ? getArguments().getInt("id_sesion", -1) : -1;
        String fechaInicialArg = getArguments() != null ? getArguments().getString("fecha_inicial") : null;
        if (idSesionArg <= 0 && fechaInicialArg != null && !fechaInicialArg.trim().isEmpty()) {
            viewModel.setFechaSeleccionada(fechaInicialArg.trim());
        }

        aplicarInsetsBarraInferior();
        registrarListenerLogro(view);
        configurarToolbar(view, idSesionArg > 0);
        configurarValoresInicialesUi();
        configurarSelectoresFechaHora();
        configurarChipsEstado();
        configurarBotones();
        observarViewModel(view, idSesionArg);
    }

    private void aplicarInsetsBarraInferior() {
        final int padLeft = binding.containerBotonGuardar.getPaddingLeft();
        final int padTop = binding.containerBotonGuardar.getPaddingTop();
        final int padRight = binding.containerBotonGuardar.getPaddingRight();
        final int padBottom = binding.containerBotonGuardar.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(binding.containerBotonGuardar, (v, insets) -> {
            Insets barsAndIme = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime()
            );
            v.setPadding(padLeft, padTop, padRight, padBottom + barsAndIme.bottom);
            return insets;
        });
    }

    private void registrarListenerLogro(@NonNull View rootView) {
        getParentFragmentManager().setFragmentResultListener(
                LogroDialogFragment.REQUEST_KEY_VOLVER_INICIO,
                getViewLifecycleOwner(),
                (requestKey, result) -> {
                    if (isAdded()) {
                        Navigation.findNavController(rootView).popBackStack(R.id.nav_inicio, false);
                    }
                }
        );
    }

    private void configurarToolbar(@NonNull View rootView, boolean esEdicion) {
        binding.toolbarRegistro.setTitle(
                esEdicion ? R.string.titulo_editar_sesion : R.string.titulo_nueva_sesion
        );
        binding.toolbarRegistro.setNavigationOnClickListener(v ->
                Navigation.findNavController(rootView).navigateUp()
        );
        binding.btnEliminarSesion.setVisibility(esEdicion ? View.VISIBLE : View.GONE);
    }

    private void configurarValoresInicialesUi() {
        binding.etFecha.setText(viewModel.getFechaSeleccionada());
        binding.etHoraInicio.setText(viewModel.getHoraInicioSeleccionada());
        binding.etHoraFin.setText(viewModel.getHoraFinSeleccionada());
        actualizarEstilosChips(viewModel.getEstadoSeleccionado());
    }

    /**
     * Configura MaterialDatePicker (UTC-safe) y MaterialTimePicker 24h.
     * // Implementa HU-06
     */
    private void configurarSelectoresFechaHora() {
        View.OnClickListener abrirFecha = v -> mostrarDatePicker();
        binding.etFecha.setOnClickListener(abrirFecha);
        binding.tilFecha.setEndIconOnClickListener(abrirFecha);

        binding.etHoraInicio.setOnClickListener(v -> mostrarTimePicker(true));
        binding.etHoraFin.setOnClickListener(v -> mostrarTimePicker(false));
    }

    private void mostrarDatePicker() {
        long seleccionInicialMillis;
        try {
            LocalDate actual = LocalDate.parse(viewModel.getFechaSeleccionada());
            seleccionInicialMillis = actual.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        } catch (Exception e) {
            seleccionInicialMillis = MaterialDatePicker.todayInUtcMilliseconds();
        }

        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.label_fecha)
                .setSelection(seleccionInicialMillis)
                .build();

        datePicker.addOnPositiveButtonClickListener(selection -> {
            LocalDate fecha = Instant.ofEpochMilli(selection)
                    .atZone(ZoneOffset.UTC)
                    .toLocalDate();
            String fechaIso = DateUtils.formatearIso(fecha);
            viewModel.setFechaSeleccionada(fechaIso);
            binding.etFecha.setText(fechaIso);
        });

        datePicker.show(getParentFragmentManager(), "MaterialDatePicker");
    }

    private void mostrarTimePicker(boolean esInicio) {
        String horaActual = esInicio
                ? viewModel.getHoraInicioSeleccionada()
                : viewModel.getHoraFinSeleccionada();
        int minutosTotales = TimeValidator.parsearAMinutos(horaActual);
        int horaDefecto = minutosTotales >= 0 ? minutosTotales / 60 : (esInicio ? 10 : 11);
        int minutoDefecto = minutosTotales >= 0 ? minutosTotales % 60 : 0;

        MaterialTimePicker timePicker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setHour(horaDefecto)
                .setMinute(minutoDefecto)
                .setTitleText(esInicio ? R.string.label_hora_inicio : R.string.label_hora_fin)
                .build();

        timePicker.addOnPositiveButtonClickListener(v -> {
            String horaFormateada = TimeValidator.formatearHora24(
                    timePicker.getHour(),
                    timePicker.getMinute()
            );
            if (esInicio) {
                viewModel.setHoraInicioSeleccionada(horaFormateada);
                binding.etHoraInicio.setText(horaFormateada);
            } else {
                viewModel.setHoraFinSeleccionada(horaFormateada);
                binding.etHoraFin.setText(horaFormateada);
            }
        });

        timePicker.show(getParentFragmentManager(), esInicio ? "TimePickerInicio" : "TimePickerFin");
    }

    /**
     * Configura el ChipGroup de selección única para el estado de la sesión.
     * // Implementa HU-07
     */
    private void configurarChipsEstado() {
        binding.chipGroupEstado.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            int checkedId = checkedIds.get(0);
            String estado;
            if (checkedId == R.id.chipCompletada) {
                estado = SesionEstudio.ESTADO_COMPLETADA;
            } else if (checkedId == R.id.chipReprogramada) {
                estado = SesionEstudio.ESTADO_REPROGRAMADA;
            } else {
                estado = SesionEstudio.ESTADO_PENDIENTE;
            }
            viewModel.setEstadoSeleccionado(estado);
            actualizarEstilosChips(estado);
        });
    }

    private void actualizarEstilosChips(@NonNull String estadoActivo) {
        aplicarEstiloChip(
                binding.chipPendiente,
                SesionEstudio.ESTADO_PENDIENTE.equals(estadoActivo),
                R.color.statusPendiente
        );
        aplicarEstiloChip(
                binding.chipCompletada,
                SesionEstudio.ESTADO_COMPLETADA.equals(estadoActivo),
                R.color.statusCompletada
        );
        aplicarEstiloChip(
                binding.chipReprogramada,
                SesionEstudio.ESTADO_REPROGRAMADA.equals(estadoActivo),
                R.color.statusReprogramada
        );
    }

    private void aplicarEstiloChip(@NonNull Chip chip, boolean seleccionado, int colorResId) {
        int fondo = ContextCompat.getColor(
                requireContext(),
                seleccionado ? colorResId : R.color.colorSurface
        );
        int texto = ContextCompat.getColor(
                requireContext(),
                seleccionado ? R.color.white : R.color.colorOnSurface
        );
        chip.setChipBackgroundColor(ColorStateList.valueOf(fondo));
        chip.setTextColor(texto);
        chip.setCheckedIconTint(ColorStateList.valueOf(texto));
    }

    private void configurarBotones() {
        binding.btnGuardarSesion.setOnClickListener(v -> {
            String notas = binding.etNotas.getText() != null
                    ? binding.etNotas.getText().toString()
                    : null;
            viewModel.guardarSesion(notas);
        });

        binding.btnEliminarSesion.setOnClickListener(v ->
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(R.string.eliminar_sesion)
                        .setMessage(R.string.confirmar_eliminar_sesion)
                        .setNegativeButton(R.string.cancelar, null)
                        .setPositiveButton(R.string.eliminar, (dialog, which) ->
                                viewModel.eliminarSesionActual()
                        )
                        .show()
        );
    }

    private void observarViewModel(@NonNull View rootView, int idSesionArg) {
        // HU-05: Poblar lista desplegable de materias desde Room sin filtrado restrictivo
        viewModel.getMaterias().observe(getViewLifecycleOwner(), materias -> {
            listaMaterias.clear();
            if (materias != null) {
                listaMaterias.addAll(materias);
            }
            NoFilterMateriaAdapter adapter = new NoFilterMateriaAdapter(
                    requireContext(),
                    android.R.layout.simple_dropdown_item_1line,
                    listaMaterias
            );
            binding.actvMateria.setAdapter(adapter);
            binding.actvMateria.setOnItemClickListener((parent, v, position, id) -> {
                if (position >= 0 && position < listaMaterias.size()) {
                    viewModel.setIdMateriaSeleccionada(listaMaterias.get(position).getIdMateria());
                }
            });
            sincronizarMateriaSeleccionadaEnDropdown();
        });

        // Cargar sesión existente si es edición
        if (idSesionArg > 0) {
            viewModel.getSesionPorId(idSesionArg).observe(getViewLifecycleOwner(), sesion -> {
                if (sesion != null && !sesionCargadaEnUi) {
                    sesionCargadaEnUi = true;
                    viewModel.cargarDatosSesionExistente(sesion);
                    binding.etFecha.setText(sesion.getFecha());
                    binding.etHoraInicio.setText(sesion.getHoraInicio());
                    binding.etHoraFin.setText(sesion.getHoraFin());
                    binding.etNotas.setText(sesion.getNotas() != null ? sesion.getNotas() : "");
                    seleccionarChipPorEstado(sesion.getEstado());
                    sincronizarMateriaSeleccionadaEnDropdown();
                }
            });
        }

        // QA-01: Error de materia obligatoria
        viewModel.getErrorMateria().observe(getViewLifecycleOwner(), error ->
                binding.tilMateria.setError(error)
        );

        // QA-02: Error de hora_fin <= hora_inicio e inhabilitación del botón Guardar
        viewModel.getErrorHoraFin().observe(getViewLifecycleOwner(), error ->
                binding.tilHoraFin.setError(error)
        );

        viewModel.getRangoHorarioValido().observe(getViewLifecycleOwner(), valido ->
                actualizarEstadoBotonGuardar()
        );

        viewModel.getGuardando().observe(getViewLifecycleOwner(), guardando ->
                actualizarEstadoBotonGuardar()
        );

        // HU-09 y HU-16: Navegación tras guardado o despliegue de diálogo de logro
        viewModel.getResultadoGuardado().observe(getViewLifecycleOwner(), resultado -> {
            if (resultado == null || !resultado.exitoso) {
                return;
            }
            viewModel.consumirResultadoGuardado();
            NavController navController = Navigation.findNavController(rootView);
            if (resultado.logroAlcanzado) {
                if (getParentFragmentManager().findFragmentByTag(LogroDialogFragment.TAG) == null) {
                    LogroDialogFragment dialog = LogroDialogFragment.newInstance(
                            getString(R.string.logro_mensaje_default)
                    );
                    dialog.setCancelable(false);
                    dialog.show(getParentFragmentManager(), LogroDialogFragment.TAG);
                }
            } else {
                navController.navigateUp();
            }
        });

        viewModel.getSesionEliminada().observe(getViewLifecycleOwner(), eliminada -> {
            if (Boolean.TRUE.equals(eliminada)) {
                viewModel.consumirSesionEliminada();
                Navigation.findNavController(rootView).navigateUp();
            }
        });
    }

    private void actualizarEstadoBotonGuardar() {
        if (binding == null) {
            return;
        }
        boolean rangoValido = Boolean.TRUE.equals(viewModel.getRangoHorarioValido().getValue());
        boolean estaGuardando = Boolean.TRUE.equals(viewModel.getGuardando().getValue());
        boolean habilitado = rangoValido && !estaGuardando;
        binding.btnGuardarSesion.setEnabled(habilitado);
        binding.btnGuardarSesion.setAlpha(habilitado ? 1.0f : 0.5f);
    }

    private void seleccionarChipPorEstado(@NonNull String estado) {
        if (SesionEstudio.ESTADO_COMPLETADA.equals(estado)) {
            binding.chipCompletada.setChecked(true);
        } else if (SesionEstudio.ESTADO_REPROGRAMADA.equals(estado)) {
            binding.chipReprogramada.setChecked(true);
        } else {
            binding.chipPendiente.setChecked(true);
        }
        actualizarEstilosChips(estado);
    }

    private void sincronizarMateriaSeleccionadaEnDropdown() {
        int idObjetivo = viewModel.getIdMateriaSeleccionada();
        if (idObjetivo <= 0) {
            return;
        }
        for (Materia materia : listaMaterias) {
            if (materia.getIdMateria() == idObjetivo) {
                binding.actvMateria.setText(materia.getNombre(), false);
                break;
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    /**
     * Adaptador sin filtrado para ExposedDropdownMenu: siempre muestra todas las materias
     * aunque ya exista una materia seleccionada en el campo.
     */
    private static class NoFilterMateriaAdapter extends ArrayAdapter<Materia> {

        private final List<Materia> items;
        private final Filter noFilter = new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                FilterResults results = new FilterResults();
                results.values = items;
                results.count = items.size();
                return results;
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                notifyDataSetChanged();
            }

            @Override
            public CharSequence convertResultToString(Object resultValue) {
                return resultValue instanceof Materia ? ((Materia) resultValue).getNombre() : "";
            }
        };

        NoFilterMateriaAdapter(@NonNull Context context, int resource, @NonNull List<Materia> items) {
            super(context, resource, items);
            this.items = items;
        }

        @NonNull
        @Override
        public Filter getFilter() {
            return noFilter;
        }
    }
}

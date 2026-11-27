package com.upds.studyplan.ui.calendario;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.upds.studyplan.R;
import com.upds.studyplan.databinding.FragmentCalendarioBinding;
import com.upds.studyplan.ui.home.SesionAdapter;
import com.upds.studyplan.utils.DateUtils;

/**
 * Pantalla de Calendario mensual interactivo con marcadores de días ocupados y detalle diario.
 * // Implementa HU-10, HU-11 y HU-12 (incluyendo QA-04)
 */
public class CalendarioFragment extends Fragment {

    private FragmentCalendarioBinding binding;
    private CalendarioViewModel viewModel;
    private CalendarioAdapter calendarioAdapter;
    private SesionAdapter sesionAdapter;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentCalendarioBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(CalendarioViewModel.class);

        configurarCuadriculaCalendario();
        configurarListaSesionesDia();
        configurarControlesNavegacion();
        observarViewModel();
    }

    private void configurarCuadriculaCalendario() {
        calendarioAdapter = new CalendarioAdapter(fechaIso -> viewModel.seleccionarFecha(fechaIso));
        binding.rvCalendarioGrid.setLayoutManager(new GridLayoutManager(requireContext(), 7));
        binding.rvCalendarioGrid.setAdapter(calendarioAdapter);
    }

    private void configurarListaSesionesDia() {
        sesionAdapter = new SesionAdapter(item -> {
            Bundle args = new Bundle();
            args.putInt("id_sesion", item.getSesion().getIdSesion());
            navegarARegistro(args);
        });
        binding.rvSesionesDiaSeleccionado.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSesionesDiaSeleccionado.setAdapter(sesionAdapter);
    }

    private void configurarControlesNavegacion() {
        binding.btnMesAnterior.setOnClickListener(v -> viewModel.irMesAnterior());
        binding.btnMesSiguiente.setOnClickListener(v -> viewModel.irMesSiguiente());
        binding.btnAgregarSesionDia.setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putInt("id_sesion", -1);
            String fechaSel = viewModel.getFechaSeleccionada().getValue();
            if (fechaSel != null) {
                args.putString("fecha_inicial", fechaSel);
            }
            navegarARegistro(args);
        });
    }

    private void navegarARegistro(@NonNull Bundle args) {
        if (binding == null) {
            return;
        }
        NavController navController = Navigation.findNavController(binding.getRoot());
        if (navController.getCurrentDestination() != null
                && navController.getCurrentDestination().getId() == R.id.nav_calendario) {
            navController.navigate(R.id.action_calendario_to_registro, args);
        }
    }

    private void observarViewModel() {
        // HU-10: Mes y año actual + celdas del mes
        viewModel.getMesActivo().observe(getViewLifecycleOwner(), yearMonth -> {
            if (yearMonth != null) {
                binding.tvMesAnioActual.setText(DateUtils.formatearMesAnioEs(yearMonth));
                calendarioAdapter.actualizarMes(CalendarioViewModel.generarCeldasMes(yearMonth));
            }
        });

        // HU-11: Marcadores de días ocupados en el mes
        viewModel.getFechasConSesionesMes().observe(getViewLifecycleOwner(), fechas ->
                calendarioAdapter.actualizarFechasConSesiones(fechas)
        );

        // HU-12: Día seleccionado
        viewModel.getFechaSeleccionada().observe(getViewLifecycleOwner(), fechaIso -> {
            if (fechaIso != null) {
                calendarioAdapter.actualizarFechaSeleccionada(fechaIso);
                binding.tvTituloDiaSeleccionado.setText(
                        getString(R.string.sesiones_del_dia, fechaIso)
                );
            }
        });

        // HU-12 / QA-04: Lista de sesiones del día o estado vacío explícito
        viewModel.getSesionesDiaSeleccionado().observe(getViewLifecycleOwner(), sesiones -> {
            boolean vacia = sesiones == null || sesiones.isEmpty();
            binding.rvSesionesDiaSeleccionado.setVisibility(vacia ? View.GONE : View.VISIBLE);
            binding.tvEmptyDiaSeleccionado.setVisibility(vacia ? View.VISIBLE : View.GONE);
            sesionAdapter.submitList(sesiones);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

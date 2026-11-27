package com.upds.studyplan.ui.home;

import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.upds.studyplan.R;
import com.upds.studyplan.data.entity.MetaSemanal;
import com.upds.studyplan.data.entity.SesionEstudio;
import com.upds.studyplan.data.entity.model.SesionConMateria;
import com.upds.studyplan.databinding.FragmentHomeBinding;
import com.upds.studyplan.utils.ColorUtils;
import com.upds.studyplan.utils.DateUtils;

import java.time.LocalDate;

/**
 * Pantalla Principal (Dashboard) que muestra saludo, progreso semanal, próxima sesión y agenda hoy.
 * // Implementa HU-01, HU-02 y HU-03
 */
public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private HomeViewModel viewModel;
    private SesionAdapter sesionAdapter;

    private double horasCompletadasActuales = 0.0;
    private double horasObjetivoActuales = MetaSemanal.HORAS_OBJETIVO_DEFAULT;
    private Integer idProximaSesion = null;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);

        configurarListaSesiones();
        configurarAcciones();
        observarViewModel();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.refrescarDashboard();
        }
    }

    private void configurarListaSesiones() {
        sesionAdapter = new SesionAdapter(item ->
                abrirRegistroSesion(item.getSesion().getIdSesion())
        );
        binding.rvSesionesHoy.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSesionesHoy.setAdapter(sesionAdapter);
    }

    private void configurarAcciones() {
        binding.btnNuevaSesion.setOnClickListener(v -> abrirRegistroSesion(-1));

        binding.cardProximaSesion.setOnClickListener(v -> {
            if (idProximaSesion != null) {
                abrirRegistroSesion(idProximaSesion);
            }
        });

        binding.ivAvatarUsuario.setOnClickListener(v -> {
            BottomNavigationView bottomNav = requireActivity().findViewById(R.id.bottom_navigation);
            if (bottomNav != null) {
                bottomNav.setSelectedItemId(R.id.nav_mas);
            }
        });
    }

    private void observarViewModel() {
        // HU-01 / HU-00A: Saludo y avatar del estudiante
        viewModel.getEstudianteActivo().observe(getViewLifecycleOwner(), estudiante -> {
            if (estudiante != null) {
                binding.tvSaludoUsuario.setText(
                        getString(R.string.saludo_usuario, estudiante.getNombre())
                );
                String avatarUri = estudiante.getAvatarUri();
                if (avatarUri != null && !avatarUri.trim().isEmpty()) {
                    binding.ivAvatarUsuario.setImageURI(Uri.parse(avatarUri));
                } else {
                    binding.ivAvatarUsuario.setImageResource(R.drawable.ic_default_avatar);
                }
            } else {
                binding.tvSaludoUsuario.setText(
                        getString(R.string.saludo_usuario, getString(R.string.estudiante_local_default))
                );
            }
        });

        // HU-01: Meta semanal objetivo
        viewModel.getMetaSemanalActiva().observe(getViewLifecycleOwner(), meta -> {
            if (meta != null && meta.getHorasObjetivo() > 0) {
                horasObjetivoActuales = meta.getHorasObjetivo();
            } else {
                horasObjetivoActuales = MetaSemanal.HORAS_OBJETIVO_DEFAULT;
            }
            actualizarBarraMetaSemanal();
        });

        // HU-01: Horas completadas de la semana activa
        viewModel.getHorasCompletadasSemana().observe(getViewLifecycleOwner(), horas -> {
            horasCompletadasActuales = horas != null ? horas : 0.0;
            actualizarBarraMetaSemanal();
        });

        // HU-02: Próxima sesión pendiente
        viewModel.getProximaSesion().observe(getViewLifecycleOwner(), this::renderizarProximaSesion);

        // HU-03: Lista de sesiones de hoy
        viewModel.getSesionesHoy().observe(getViewLifecycleOwner(), sesiones -> {
            boolean vacia = sesiones == null || sesiones.isEmpty();
            binding.rvSesionesHoy.setVisibility(vacia ? View.GONE : View.VISIBLE);
            binding.tvEmptySesionesHoy.setVisibility(vacia ? View.VISIBLE : View.GONE);
            sesionAdapter.submitList(sesiones);
        });
    }

    /**
     * Actualiza la barra de progreso semanal acotándola a 100% y pintándola en verde al cumplirla.
     * // Implementa HU-01 / QA-05
     */
    private void actualizarBarraMetaSemanal() {
        int porcentaje = HomeViewModel.calcularPorcentajeProgreso(
                horasCompletadasActuales,
                horasObjetivoActuales
        );
        binding.progressMetaSemanal.setProgressCompat(porcentaje, true);
        binding.tvProgresoHoras.setText(
                HomeViewModel.formatearProgresoHoras(horasCompletadasActuales, horasObjetivoActuales)
        );

        int colorIndicador = ContextCompat.getColor(
                requireContext(),
                porcentaje >= 100 ? R.color.statusCompletada : R.color.colorSecondary
        );
        binding.progressMetaSemanal.setIndicatorColor(colorIndicador);
        binding.tvProgresoHoras.setTextColor(colorIndicador);
    }

    /**
     * Renderiza la tarjeta de próxima sesión o su estado vacío.
     * // Implementa HU-02
     */
    private void renderizarProximaSesion(@Nullable SesionConMateria proxima) {
        if (proxima == null) {
            idProximaSesion = null;
            binding.layoutProximaContenido.setVisibility(View.GONE);
            binding.tvEmptyProximaSesion.setVisibility(View.VISIBLE);
            return;
        }

        SesionEstudio sesion = proxima.getSesion();
        idProximaSesion = sesion.getIdSesion();

        int colorMateria = ColorUtils.parseColorSeguro(proxima.getColorEtiqueta());
        binding.ivProximaIcono.setBackgroundTintList(ColorStateList.valueOf(colorMateria));
        binding.ivProximaIcono.setImageResource(
                ColorUtils.resolverIconoMateria(proxima.getIconoNombre())
        );
        binding.viewProximaBadgeColor.setBackgroundTintList(ColorStateList.valueOf(colorMateria));

        binding.tvProximaMateria.setText(proxima.getNombreMateria());
        String etiquetaFecha = formatearEtiquetaFecha(sesion.getFecha());
        String horarioTexto = etiquetaFecha + ", " + sesion.getHoraInicio() + " - " + sesion.getHoraFin();
        binding.tvProximaHorario.setText(horarioTexto);

        binding.tvEmptyProximaSesion.setVisibility(View.GONE);
        binding.layoutProximaContenido.setVisibility(View.VISIBLE);
    }

    @NonNull
    private String formatearEtiquetaFecha(@NonNull String fechaIso) {
        String hoy = DateUtils.hoyIso();
        if (hoy.equals(fechaIso)) {
            return getString(R.string.hoy_label);
        }
        String manana = DateUtils.formatearIso(LocalDate.now().plusDays(1));
        if (manana.equals(fechaIso)) {
            return getString(R.string.manana_label);
        }
        return fechaIso;
    }

    private void abrirRegistroSesion(int idSesion) {
        if (binding == null) {
            return;
        }
        NavController navController = Navigation.findNavController(binding.getRoot());
        if (navController.getCurrentDestination() == null
                || navController.getCurrentDestination().getId() != R.id.nav_inicio) {
            return;
        }
        Bundle args = new Bundle();
        args.putInt("id_sesion", idSesion);
        navController.navigate(R.id.action_home_to_registro, args);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

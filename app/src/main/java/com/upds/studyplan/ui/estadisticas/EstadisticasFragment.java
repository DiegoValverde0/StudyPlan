package com.upds.studyplan.ui.estadisticas;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.upds.studyplan.R;
import com.upds.studyplan.data.entity.MetaSemanal;
import com.upds.studyplan.data.entity.model.HorasPorMateria;
import com.upds.studyplan.databinding.FragmentEstadisticasBinding;
import com.upds.studyplan.ui.home.HomeViewModel;
import com.upds.studyplan.utils.ColorUtils;
import com.upds.studyplan.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Pantalla de Estadísticas con horas totales, tendencia comparativa, meta semanal y gráfico Donut.
 * // Implementa HU-13, HU-14 y HU-15 (QA-06)
 */
public class EstadisticasFragment extends Fragment {

    private FragmentEstadisticasBinding binding;
    private EstadisticasViewModel viewModel;
    private LeyendaMateriaAdapter leyendaAdapter;

    private double horasSemanaActual = 0.0;
    private double horasSemanaAnterior = 0.0;
    private double horasObjetivoSemana = MetaSemanal.HORAS_OBJETIVO_DEFAULT;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentEstadisticasBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(EstadisticasViewModel.class);

        configurarLeyenda();
        configurarFiltroPeriodo();
        observarViewModel();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.refrescarPeriodo();
        }
    }

    private void configurarLeyenda() {
        leyendaAdapter = new LeyendaMateriaAdapter();
        binding.rvLeyendaMaterias.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvLeyendaMaterias.setAdapter(leyendaAdapter);
    }

    private void configurarFiltroPeriodo() {
        binding.chipGroupPeriodoEstadisticas.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            boolean esSemana = checkedIds.get(0) == R.id.chipEstaSemana;
            viewModel.setSoloSemanaActual(esSemana);
        });
    }

    private void observarViewModel() {
        // HU-13 & HU-14: Horas completadas semana actual
        viewModel.getHorasSemanaActual().observe(getViewLifecycleOwner(), horas -> {
            horasSemanaActual = horas != null ? horas : 0.0;
            actualizarResumenYTendencia();
            actualizarBarraMeta();
        });

        // HU-13: Horas completadas semana previa
        viewModel.getHorasSemanaAnterior().observe(getViewLifecycleOwner(), horas -> {
            horasSemanaAnterior = horas != null ? horas : 0.0;
            actualizarResumenYTendencia();
        });

        // HU-14: Meta semanal sincronizada con HomeFragment
        viewModel.getMetaSemanalActiva().observe(getViewLifecycleOwner(), meta -> {
            if (meta != null && meta.getHorasObjetivo() > 0) {
                horasObjetivoSemana = meta.getHorasObjetivo();
            } else {
                horasObjetivoSemana = MetaSemanal.HORAS_OBJETIVO_DEFAULT;
            }
            actualizarBarraMeta();
        });

        // HU-15: Distribución por materia (Donut + Leyenda)
        viewModel.getHorasPorMateria().observe(getViewLifecycleOwner(), this::renderizarGraficoDonut);
    }

    private void actualizarResumenYTendencia() {
        binding.tvHorasTotales.setText(String.format(Locale.US, "%.1f h", horasSemanaActual));

        double variacion = DateUtils.calcularVariacionPorcentual(
                horasSemanaActual,
                horasSemanaAnterior
        );
        long redondeado = Math.round(Math.abs(variacion));

        if (variacion > 0.05) {
            binding.tvTendenciaSemanal.setText(getString(R.string.tendencia_subida, (int) redondeado));
            binding.tvTendenciaSemanal.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.colorTendenciaPositiva)
            );
        } else if (variacion < -0.05) {
            binding.tvTendenciaSemanal.setText(getString(R.string.tendencia_bajada, (int) redondeado));
            binding.tvTendenciaSemanal.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.colorTendenciaNegativa)
            );
        } else {
            binding.tvTendenciaSemanal.setText(getString(R.string.tendencia_estable));
            binding.tvTendenciaSemanal.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.colorTextSecondary)
            );
        }
    }

    private void actualizarBarraMeta() {
        int porcentaje = HomeViewModel.calcularPorcentajeProgreso(
                horasSemanaActual,
                horasObjetivoSemana
        );
        binding.progressMetaEstadisticas.setProgressCompat(porcentaje, true);
        binding.tvProgresoMetaEstadisticas.setText(
                HomeViewModel.formatearProgresoHoras(horasSemanaActual, horasObjetivoSemana)
        );
        int color = ContextCompat.getColor(
                requireContext(),
                porcentaje >= 100 ? R.color.statusCompletada : R.color.colorSecondary
        );
        binding.progressMetaEstadisticas.setIndicatorColor(color);
        binding.tvProgresoMetaEstadisticas.setTextColor(color);
    }

    private void renderizarGraficoDonut(@Nullable List<HorasPorMateria> datos) {
        List<EstadisticasViewModel.SegmentoMateria> segmentos =
                EstadisticasViewModel.agruparDistribucionMaterias(
                        datos,
                        getString(R.string.categoria_otras)
                );

        if (segmentos.isEmpty()) {
            binding.pieChartMaterias.setVisibility(View.GONE);
            binding.rvLeyendaMaterias.setVisibility(View.GONE);
            binding.tvEmptyGraficoMaterias.setVisibility(View.VISIBLE);
            leyendaAdapter.actualizarSegmentos(segmentos);
            return;
        }

        binding.tvEmptyGraficoMaterias.setVisibility(View.GONE);
        binding.pieChartMaterias.setVisibility(View.VISIBLE);
        binding.rvLeyendaMaterias.setVisibility(View.VISIBLE);

        List<DonutChartView.Slice> slices = new ArrayList<>(segmentos.size());
        double sumaHoras = 0.0;

        for (EstadisticasViewModel.SegmentoMateria seg : segmentos) {
            slices.add(new DonutChartView.Slice(
                    (float) seg.horas,
                    ColorUtils.parseColorSeguro(seg.colorHex),
                    seg.nombre
            ));
            sumaHoras += seg.horas;
        }

        binding.pieChartMaterias.setDatos(slices, String.format(Locale.US, "%.1f h", sumaHoras));
        leyendaAdapter.actualizarSegmentos(segmentos);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

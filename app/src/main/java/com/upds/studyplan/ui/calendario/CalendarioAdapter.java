package com.upds.studyplan.ui.calendario;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.upds.studyplan.R;
import com.upds.studyplan.databinding.ItemDiaCalendarioBinding;
import com.upds.studyplan.utils.DateUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Adaptador de cuadrícula de 7 columnas (Lunes - Domingo) para el calendario mensual con DiffUtil.
 * // Implementa HU-10, HU-11 (marcador de días ocupados) y HU-12 (selección de día)
 */
public class CalendarioAdapter extends ListAdapter<CalendarioAdapter.DiaCell, CalendarioAdapter.DiaViewHolder> {

    public interface OnDiaClickListener {
        void onDiaClick(@NonNull String fechaIso);
    }

    /**
     * Modelo inmutable de celda de calendario para actualizaciones incrementales con DiffUtil.
     */
    public static final class DiaCell {
        final int indice;
        @Nullable
        final LocalDate fecha;
        @Nullable
        final String fechaIso;
        final boolean esSeleccionado;
        final boolean esHoy;
        final boolean tieneSesiones;

        DiaCell(
                int indice,
                @Nullable LocalDate fecha,
                @Nullable String fechaIso,
                boolean esSeleccionado,
                boolean esHoy,
                boolean tieneSesiones
        ) {
            this.indice = indice;
            this.fecha = fecha;
            this.fechaIso = fechaIso;
            this.esSeleccionado = esSeleccionado;
            this.esHoy = esHoy;
            this.tieneSesiones = tieneSesiones;
        }
    }

    private static final DiffUtil.ItemCallback<DiaCell> DIFF_CALLBACK = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull DiaCell oldItem, @NonNull DiaCell newItem) {
            if (oldItem.fechaIso != null && newItem.fechaIso != null) {
                return oldItem.fechaIso.equals(newItem.fechaIso);
            }
            return oldItem.fechaIso == null && newItem.fechaIso == null && oldItem.indice == newItem.indice;
        }

        @Override
        public boolean areContentsTheSame(@NonNull DiaCell oldItem, @NonNull DiaCell newItem) {
            return Objects.equals(oldItem.fechaIso, newItem.fechaIso)
                    && oldItem.esSeleccionado == newItem.esSeleccionado
                    && oldItem.esHoy == newItem.esHoy
                    && oldItem.tieneSesiones == newItem.tieneSesiones;
        }
    };

    private final List<LocalDate> celdasMes = new ArrayList<>();
    private final Set<String> fechasConSesiones = new HashSet<>();
    private final OnDiaClickListener listener;
    private String fechaSeleccionadaIso = DateUtils.hoyIso();

    public CalendarioAdapter(@NonNull OnDiaClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    public void actualizarMes(@NonNull List<LocalDate> nuevasCeldas) {
        celdasMes.clear();
        celdasMes.addAll(nuevasCeldas);
        publicarCeldas();
    }

    public void actualizarFechasConSesiones(@Nullable List<String> fechas) {
        fechasConSesiones.clear();
        if (fechas != null) {
            fechasConSesiones.addAll(fechas);
        }
        publicarCeldas();
    }

    public void actualizarFechaSeleccionada(@NonNull String nuevaFechaIso) {
        this.fechaSeleccionadaIso = nuevaFechaIso;
        publicarCeldas();
    }

    private void publicarCeldas() {
        String hoyIso = DateUtils.hoyIso();
        List<DiaCell> nuevas = new ArrayList<>(celdasMes.size());
        for (int i = 0; i < celdasMes.size(); i++) {
            LocalDate fecha = celdasMes.get(i);
            if (fecha == null) {
                nuevas.add(new DiaCell(i, null, null, false, false, false));
            } else {
                String fechaIso = DateUtils.formatearIso(fecha);
                nuevas.add(new DiaCell(
                        i,
                        fecha,
                        fechaIso,
                        fechaIso.equals(fechaSeleccionadaIso),
                        fechaIso.equals(hoyIso),
                        fechasConSesiones.contains(fechaIso)
                ));
            }
        }
        submitList(nuevas);
    }

    @NonNull
    @Override
    public DiaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemDiaCalendarioBinding binding = ItemDiaCalendarioBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new DiaViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull DiaViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    public class DiaViewHolder extends RecyclerView.ViewHolder {

        private final ItemDiaCalendarioBinding binding;

        DiaViewHolder(@NonNull ItemDiaCalendarioBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull DiaCell cell) {
            if (cell.fecha == null || cell.fechaIso == null) {
                binding.tvNumeroDia.setText("");
                binding.tvNumeroDia.setBackground(null);
                binding.dotIndicadorSesion.setVisibility(View.INVISIBLE);
                binding.getRoot().setOnClickListener(null);
                binding.getRoot().setClickable(false);
                return;
            }

            binding.tvNumeroDia.setText(String.valueOf(cell.fecha.getDayOfMonth()));

            if (cell.esSeleccionado) {
                binding.tvNumeroDia.setBackgroundResource(R.drawable.bg_dia_seleccionado);
                binding.tvNumeroDia.setTextColor(
                        ContextCompat.getColor(binding.getRoot().getContext(), R.color.white)
                );
            } else if (cell.esHoy) {
                binding.tvNumeroDia.setBackgroundResource(R.drawable.bg_dia_hoy);
                binding.tvNumeroDia.setTextColor(
                        ContextCompat.getColor(binding.getRoot().getContext(), R.color.colorSecondary)
                );
            } else {
                binding.tvNumeroDia.setBackground(null);
                binding.tvNumeroDia.setTextColor(
                        ContextCompat.getColor(binding.getRoot().getContext(), R.color.colorOnSurface)
                );
            }

            binding.dotIndicadorSesion.setVisibility(cell.tieneSesiones ? View.VISIBLE : View.INVISIBLE);
            binding.getRoot().setClickable(true);
            binding.getRoot().setOnClickListener(v -> listener.onDiaClick(cell.fechaIso));
        }
    }
}

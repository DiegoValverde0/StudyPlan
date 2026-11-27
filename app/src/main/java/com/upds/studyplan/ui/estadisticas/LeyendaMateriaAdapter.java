package com.upds.studyplan.ui.estadisticas;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.upds.studyplan.databinding.ItemLeyendaMateriaBinding;
import com.upds.studyplan.utils.ColorUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adaptador para la leyenda del gráfico Donut mostrando color hex, materia, horas y porcentaje.
 * // Implementa HU-15: Gráfico de Distribución por Materia
 */
public class LeyendaMateriaAdapter
        extends ListAdapter<EstadisticasViewModel.SegmentoMateria, LeyendaMateriaAdapter.LeyendaViewHolder> {

    private static final DiffUtil.ItemCallback<EstadisticasViewModel.SegmentoMateria> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<>() {
                @Override
                public boolean areItemsTheSame(
                        @NonNull EstadisticasViewModel.SegmentoMateria oldItem,
                        @NonNull EstadisticasViewModel.SegmentoMateria newItem
                ) {
                    return oldItem.nombre.equals(newItem.nombre);
                }

                @Override
                public boolean areContentsTheSame(
                        @NonNull EstadisticasViewModel.SegmentoMateria oldItem,
                        @NonNull EstadisticasViewModel.SegmentoMateria newItem
                ) {
                    return oldItem.nombre.equals(newItem.nombre)
                            && oldItem.colorHex.equals(newItem.colorHex)
                            && Double.compare(oldItem.horas, newItem.horas) == 0
                            && Double.compare(oldItem.porcentaje, newItem.porcentaje) == 0;
                }
            };

    public LeyendaMateriaAdapter() {
        super(DIFF_CALLBACK);
    }

    public void actualizarSegmentos(@NonNull List<EstadisticasViewModel.SegmentoMateria> nuevos) {
        submitList(new ArrayList<>(nuevos));
    }

    @NonNull
    @Override
    public LeyendaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemLeyendaMateriaBinding binding = ItemLeyendaMateriaBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new LeyendaViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull LeyendaViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    public static class LeyendaViewHolder extends RecyclerView.ViewHolder {

        private final ItemLeyendaMateriaBinding binding;

        LeyendaViewHolder(@NonNull ItemLeyendaMateriaBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull EstadisticasViewModel.SegmentoMateria segmento) {
            binding.viewColorLeyenda.setBackgroundColor(
                    ColorUtils.parseColorSeguro(segmento.colorHex)
            );
            binding.tvNombreLeyenda.setText(segmento.nombre);
            binding.tvHorasLeyenda.setText(String.format(Locale.US, "%.1f h", segmento.horas));
            binding.tvPorcentajeLeyenda.setText(
                    String.format(Locale.US, "%d%%", Math.round(segmento.porcentaje))
            );
        }
    }
}

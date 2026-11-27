package com.upds.studyplan.ui.home;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.upds.studyplan.R;
import com.upds.studyplan.data.entity.SesionEstudio;
import com.upds.studyplan.data.entity.model.SesionConMateria;
import com.upds.studyplan.databinding.ItemSesionEstudioBinding;
import com.upds.studyplan.utils.ColorUtils;

import java.util.Objects;

/**
 * Adaptador reutilizable de tarjetas de sesiones de estudio para Dashboard y Calendario.
 * // Implementa HU-03 (Sesiones de Hoy) y HU-12 (Sesiones por Día Seleccionado)
 */
public class SesionAdapter extends ListAdapter<SesionConMateria, SesionAdapter.SesionViewHolder> {

    public interface OnSesionClickListener {
        void onSesionClick(@NonNull SesionConMateria sesionConMateria);
    }

    private final OnSesionClickListener clickListener;

    public SesionAdapter(@NonNull OnSesionClickListener clickListener) {
        super(DIFF_CALLBACK);
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public SesionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSesionEstudioBinding binding = ItemSesionEstudioBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new SesionViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SesionViewHolder holder, int position) {
        holder.bind(getItem(position), clickListener);
    }

    public static class SesionViewHolder extends RecyclerView.ViewHolder {

        private final ItemSesionEstudioBinding binding;

        SesionViewHolder(@NonNull ItemSesionEstudioBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull SesionConMateria item, @NonNull OnSesionClickListener listener) {
            int colorMateria = ColorUtils.parseColorSeguro(item.getColorEtiqueta());
            binding.viewColorMateria.setBackgroundColor(colorMateria);
            binding.ivItemIconoMateria.setBackgroundTintList(ColorStateList.valueOf(colorMateria));
            binding.ivItemIconoMateria.setImageResource(
                    ColorUtils.resolverIconoMateria(item.getIconoNombre())
            );
            binding.tvItemNombreMateria.setText(item.getNombreMateria());

            SesionEstudio sesion = item.getSesion();
            String horario = sesion.getHoraInicio() + " - " + sesion.getHoraFin();
            binding.tvItemHorario.setText(horario);

            binding.ivItemEstado.setImageResource(resolverIconoEstado(sesion.getEstado()));
            binding.ivItemEstado.setContentDescription(sesion.getEstado());

            binding.getRoot().setOnClickListener(v -> listener.onSesionClick(item));
        }

        private int resolverIconoEstado(@NonNull String estado) {
            switch (estado) {
                case SesionEstudio.ESTADO_COMPLETADA:
                    return R.drawable.ic_check_circle;
                case SesionEstudio.ESTADO_REPROGRAMADA:
                    return R.drawable.ic_update;
                case SesionEstudio.ESTADO_PENDIENTE:
                default:
                    return R.drawable.ic_schedule;
            }
        }
    }

    private static final DiffUtil.ItemCallback<SesionConMateria> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<>() {
                @Override
                public boolean areItemsTheSame(
                        @NonNull SesionConMateria oldItem,
                        @NonNull SesionConMateria newItem
                ) {
                    return oldItem.getSesion().getIdSesion() == newItem.getSesion().getIdSesion();
                }

                @Override
                public boolean areContentsTheSame(
                        @NonNull SesionConMateria oldItem,
                        @NonNull SesionConMateria newItem
                ) {
                    SesionEstudio a = oldItem.getSesion();
                    SesionEstudio b = newItem.getSesion();
                    return a.getIdMateria() == b.getIdMateria()
                            && Objects.equals(a.getFecha(), b.getFecha())
                            && Objects.equals(a.getHoraInicio(), b.getHoraInicio())
                            && Objects.equals(a.getHoraFin(), b.getHoraFin())
                            && Objects.equals(a.getEstado(), b.getEstado())
                            && Objects.equals(oldItem.getNombreMateria(), newItem.getNombreMateria())
                            && Objects.equals(oldItem.getColorEtiqueta(), newItem.getColorEtiqueta())
                            && Objects.equals(oldItem.getIconoNombre(), newItem.getIconoNombre());
                }
            };
}

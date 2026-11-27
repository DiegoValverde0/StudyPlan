package com.upds.studyplan.ui.perfil;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.upds.studyplan.data.entity.Materia;
import com.upds.studyplan.databinding.ItemMateriaBinding;
import com.upds.studyplan.utils.ColorUtils;

import java.util.Objects;

/**
 * Adaptador para listar y gestionar (editar/eliminar) materias académicas en MasPerfilFragment.
 */
public class MateriaAdapter extends ListAdapter<Materia, MateriaAdapter.MateriaViewHolder> {

    public interface OnMateriaActionListener {
        void onEditar(@NonNull Materia materia);

        void onEliminar(@NonNull Materia materia);
    }

    private final OnMateriaActionListener listener;

    public MateriaAdapter(@NonNull OnMateriaActionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public MateriaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMateriaBinding binding = ItemMateriaBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new MateriaViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MateriaViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    public static class MateriaViewHolder extends RecyclerView.ViewHolder {

        private final ItemMateriaBinding binding;

        MateriaViewHolder(@NonNull ItemMateriaBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull Materia materia, @NonNull OnMateriaActionListener listener) {
            int color = ColorUtils.parseColorSeguro(materia.getColorEtiqueta());
            binding.ivMateriaIcono.setBackgroundTintList(ColorStateList.valueOf(color));
            binding.ivMateriaIcono.setImageResource(
                    ColorUtils.resolverIconoMateria(materia.getIconoNombre())
            );
            binding.tvMateriaNombre.setText(materia.getNombre());

            binding.btnEditarMateria.setOnClickListener(v -> listener.onEditar(materia));
            binding.btnEliminarMateria.setOnClickListener(v -> listener.onEliminar(materia));
        }
    }

    private static final DiffUtil.ItemCallback<Materia> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<>() {
                @Override
                public boolean areItemsTheSame(@NonNull Materia oldItem, @NonNull Materia newItem) {
                    return oldItem.getIdMateria() == newItem.getIdMateria();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Materia oldItem, @NonNull Materia newItem) {
                    return Objects.equals(oldItem.getNombre(), newItem.getNombre())
                            && Objects.equals(oldItem.getColorEtiqueta(), newItem.getColorEtiqueta())
                            && Objects.equals(oldItem.getIconoNombre(), newItem.getIconoNombre());
                }
            };
}

package com.upds.studyplan.utils;

import android.graphics.Color;

import androidx.annotation.ColorInt;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.upds.studyplan.R;

/**
 * Utilidad para parseo seguro de colores hexadecimales y resolución dinámica de íconos de materias.
 * // Implementa HU-02, HU-03, HU-12 y HU-15
 */
public final class ColorUtils {

    private static final int DEFAULT_SUBJECT_COLOR = Color.parseColor("#3498DB");

    private ColorUtils() {
        // Clase utilitaria no instanciable
    }

    /**
     * Parsea un código hexadecimal sin lanzar excepciones ante cadenas malformadas.
     */
    @ColorInt
    public static int parseColorSeguro(@Nullable String hexColor) {
        return parseColorSeguro(hexColor, DEFAULT_SUBJECT_COLOR);
    }

    @ColorInt
    public static int parseColorSeguro(@Nullable String hexColor, @ColorInt int fallbackColor) {
        if (hexColor == null || hexColor.trim().isEmpty()) {
            return fallbackColor;
        }
        try {
            return Color.parseColor(hexColor.trim());
        } catch (IllegalArgumentException e) {
            return fallbackColor;
        }
    }

    /**
     * Resuelve el recurso drawable a partir de materia.icono_nombre con respaldo a ic_book.
     */
    @DrawableRes
    public static int resolverIconoMateria(@Nullable String iconoNombre) {
        if (iconoNombre == null || iconoNombre.trim().isEmpty()) {
            return R.drawable.ic_book;
        }
        switch (iconoNombre.trim()) {
            case "ic_calculate":
                return R.drawable.ic_calculate;
            case "ic_science":
                return R.drawable.ic_science;
            case "ic_code":
                return R.drawable.ic_code;
            case "ic_book":
            default:
                return R.drawable.ic_book;
        }
    }
}

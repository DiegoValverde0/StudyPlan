package com.upds.studyplan.ui.estadisticas;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.upds.studyplan.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Componente nativo ligero de gráfico Donut sobre Canvas sin dependencias de terceros.
 * Dibuja segmentos proporcionales con hueco central del 55% y texto total centrado.
 * // Implementa HU-15: Gráfico de Distribución por Materia
 */
public class DonutChartView extends View {

    private static final float HOLE_RATIO = 0.55f;
    private static final float SLICE_GAP_DEGREES = 2.5f;

    /**
     * Modelo inmutable para un segmento del gráfico Donut.
     */
    public static final class Slice {
        public final float valor;
        @ColorInt
        public final int color;
        @NonNull
        public final String etiqueta;

        public Slice(float valor, @ColorInt int color, @NonNull String etiqueta) {
            this.valor = valor;
            this.color = color;
            this.etiqueta = etiqueta;
        }
    }

    private final List<Slice> slices = new ArrayList<>();
    private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint centerTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF arcBounds = new RectF();

    private float totalValor = 0f;
    @NonNull
    private String textoCentro = "";

    public DonutChartView(@NonNull Context context) {
        super(context);
        inicializar(context);
    }

    public DonutChartView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        inicializar(context);
    }

    public DonutChartView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        inicializar(context);
    }

    private void inicializar(@NonNull Context context) {
        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeCap(Paint.Cap.BUTT);

        centerTextPaint.setStyle(Paint.Style.FILL);
        centerTextPaint.setTextAlign(Paint.Align.CENTER);
        centerTextPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        centerTextPaint.setColor(ContextCompat.getColor(context, R.color.colorPrimary));
        centerTextPaint.setTextSize(
                TypedValue.applyDimension(
                        TypedValue.COMPLEX_UNIT_SP,
                        16f,
                        context.getResources().getDisplayMetrics()
                )
        );
    }

    /**
     * Actualiza los segmentos proporcionales y el texto central del gráfico Donut.
     */
    public void setDatos(@NonNull List<Slice> nuevosSlices, @NonNull String nuevoTextoCentro) {
        slices.clear();
        totalValor = 0f;
        StringBuilder descripcion = new StringBuilder(nuevoTextoCentro);
        for (Slice slice : nuevosSlices) {
            if (slice.valor > 0f) {
                slices.add(slice);
                totalValor += slice.valor;
                descripcion.append(", ").append(slice.etiqueta);
            }
        }
        this.textoCentro = nuevoTextoCentro;
        setContentDescription(descripcion.toString());
        invalidate();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        if (slices.isEmpty() || totalValor <= 0f) {
            return;
        }

        int anchoDisponible = getWidth() - getPaddingLeft() - getPaddingRight();
        int altoDisponible = getHeight() - getPaddingTop() - getPaddingBottom();
        float diametro = Math.min(anchoDisponible, altoDisponible);
        if (diametro <= 0f) {
            return;
        }

        float cx = getPaddingLeft() + anchoDisponible / 2f;
        float cy = getPaddingTop() + altoDisponible / 2f;

        float radioExterior = diametro / 2f;
        float radioInterior = radioExterior * HOLE_RATIO;
        float grosorAnillo = radioExterior - radioInterior;
        float radioMedio = radioInterior + (grosorAnillo / 2f);

        arcPaint.setStrokeWidth(grosorAnillo);
        arcBounds.set(cx - radioMedio, cy - radioMedio, cx + radioMedio, cy + radioMedio);

        float startAngle = -90f;
        boolean conSeparacion = slices.size() > 1;

        for (Slice slice : slices) {
            float sweepFull = (slice.valor / totalValor) * 360f;
            float sweepDraw = conSeparacion
                    ? Math.max(0.5f, sweepFull - SLICE_GAP_DEGREES)
                    : 360f;

            arcPaint.setColor(slice.color);
            canvas.drawArc(arcBounds, startAngle, sweepDraw, false, arcPaint);
            startAngle += sweepFull;
        }

        if (!textoCentro.isEmpty()) {
            Paint.FontMetrics fm = centerTextPaint.getFontMetrics();
            float baselineY = cy - (fm.ascent + fm.descent) / 2f;
            canvas.drawText(textoCentro, cx, baselineY, centerTextPaint);
        }
    }
}

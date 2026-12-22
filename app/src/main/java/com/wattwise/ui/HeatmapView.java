package com.wattwise.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom view that draws a monthly usage heatmap.
 * One small square per day, coloured from low (green) to high (red).
 * Days with no readings are shown in grey.
 */
public class HeatmapView extends View {

    private final List<Double> dayUnits = new ArrayList<>();
    private double maxUnits = 0;

    private Paint squarePaint;
    private Paint emptyPaint;

    public HeatmapView(Context context) {
        super(context);
        init();
    }

    public HeatmapView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public HeatmapView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        squarePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        emptyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        emptyPaint.setColor(Color.parseColor("#333333"));
    }

    public void setData(List<Double> units) {
        dayUnits.clear();
        dayUnits.addAll(units);
        maxUnits = 0;
        for (double u : units) {
            if (u > maxUnits) maxUnits = u;
        }
        invalidate();
    }

    /**
     * Picks a colour for the given day's usage.
     * Returns grey if there is no reading (0 units).
     */
    private int getColorForUnits(double units) {
        if (units <= 0) {
            return Color.parseColor("#4A4A4A"); // Grey for no data
        }
        if (maxUnits <= 0) {
            return Color.parseColor("#C0DD97");
        }
        double ratio = units / maxUnits;
        if (ratio <= 0.2) return Color.parseColor("#C0DD97");
        if (ratio <= 0.4) return Color.parseColor("#97C459");
        if (ratio <= 0.6) return Color.parseColor("#FAC775");
        if (ratio <= 0.8) return Color.parseColor("#EF9F27");
        return Color.parseColor("#F09595");
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        int totalSquares = Math.max(dayUnits.size(), 31);
        int columns = 7;
        int rows = (int) Math.ceil(totalSquares / (double) columns);

        float padding = 4f;
        float availableWidth = getWidth() - padding * (columns + 1);
        float availableHeight = getHeight() - padding * (rows + 1);

        float cellSize = Math.min(availableWidth / columns, availableHeight / rows);

        for (int i = 0; i < totalSquares; i++) {
            int row = i / columns;
            int col = i % columns;
            float left = padding + col * (cellSize + padding);
            float top = padding + row * (cellSize + padding);

            RectF rect = new RectF(left, top, left + cellSize, top + cellSize);

            if (i < dayUnits.size()) {
                squarePaint.setColor(getColorForUnits(dayUnits.get(i)));
                canvas.drawRoundRect(rect, 4f, 4f, squarePaint);
            } else {
                canvas.drawRoundRect(rect, 4f, 4f, emptyPaint);
            }
        }
    }
}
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

import com.wattwise.util.Constants;

/**
 * Custom view that draws a circular budget usage ring.
 * Colour: green up to 70%, amber 70-90%, red above 90%.
 */
public class BudgetRingView extends View {

    private Paint backgroundPaint;
    private Paint progressPaint;
    private Paint textPaint;
    private Paint subTextPaint;
    private RectF rectF;

    private float percent = 0f;

    public BudgetRingView(Context context) {
        super(context);
        init();
    }

    public BudgetRingView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public BudgetRingView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        backgroundPaint.setStyle(Paint.Style.STROKE);
        backgroundPaint.setStrokeWidth(14f);
        backgroundPaint.setColor(Color.parseColor("#4A4A4A"));

        progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setStrokeWidth(14f);
        progressPaint.setStrokeCap(Paint.Cap.ROUND);
        progressPaint.setColor(Color.parseColor("#639922"));

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);

        subTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        subTextPaint.setColor(Color.parseColor("#B0B0B0"));
        subTextPaint.setTextAlign(Paint.Align.CENTER);

        rectF = new RectF();
    }

    public void setPercent(float percent) {
        this.percent = Math.max(0f, Math.min(100f, percent));
        progressPaint.setColor(getStatusColor(getStatus(this.percent)));
        invalidate();
    }

    private int getStatus(float p) {
        if (p <= Constants.BUDGET_GREEN_MAX) return 0;
        if (p <= Constants.BUDGET_AMBER_MAX) return 1;
        return 2;
    }

    private int getStatusColor(int status) {
        switch (status) {
            case 0:
                return Color.parseColor("#639922");
            case 1:
                return Color.parseColor("#EF9F27");
            default:
                return Color.parseColor("#E53935");
        }
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();
        float size = Math.min(width, height);
        float stroke = 14f;
        float padding = stroke / 2f + 2f;

        rectF.set(padding, padding, size - padding, size - padding);

        canvas.drawArc(rectF, 0, 360, false, backgroundPaint);

        float sweep = (percent / 100f) * 360f;
        canvas.drawArc(rectF, -90, sweep, false, progressPaint);

        textPaint.setTextSize(size * 0.16f);
        subTextPaint.setTextSize(size * 0.07f);

        float centerX = size / 2f;
        float centerY = size / 2f;

        canvas.drawText(Math.round(percent) + "%", centerX,
                centerY + textPaint.getTextSize() / 3f, textPaint);
        canvas.drawText("of budget", centerX,
                centerY + textPaint.getTextSize() / 2f + subTextPaint.getTextSize(), subTextPaint);
    }
}
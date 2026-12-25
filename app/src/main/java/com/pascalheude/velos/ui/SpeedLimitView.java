package com.pascalheude.velos.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import com.pascalheude.velos.R;

public final class SpeedLimitView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int speed;

    public SpeedLimitView(Context context) {
        super(context);
        initialize();
    }

    public SpeedLimitView(Context context, AttributeSet attrs) {
        super(context, attrs);
        initialize();
    }

    public SpeedLimitView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initialize();
    }

    private void initialize() {
        updateContentDescription();
    }

    // REQ_APP_2.2.3_004
    public void setSpeed(int speed) {
        this.speed = speed;
        updateContentDescription();
        invalidate();
    }

    private void updateContentDescription() {
        setContentDescription(getContext().getString(R.string.overlay_speed_description, speed));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float centerX = getWidth() / 2.0f;
        float centerY = getHeight() / 2.0f;
        float radius = Math.min(getWidth(), getHeight()) / 2.0f - 4;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.WHITE);
        canvas.drawCircle(centerX, centerY, radius, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(4);
        paint.setColor(getResources().getColor(R.color.speed_red));
        canvas.drawCircle(centerX, centerY, radius - 2, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.BLACK);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setFakeBoldText(true);
        paint.setTextSize(radius * 0.72f);
        String text = String.valueOf(speed);
        Paint.FontMetrics metrics = paint.getFontMetrics();
        float baseline = centerY - (metrics.ascent + metrics.descent) / 2;
        canvas.drawText(text, centerX, baseline, paint);
    }
}

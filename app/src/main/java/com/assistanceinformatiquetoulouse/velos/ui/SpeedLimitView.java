package com.assistanceinformatiquetoulouse.velos.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.assistanceinformatiquetoulouse.velos.R;

public final class SpeedLimitView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Bitmap pictogram;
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

        int resourceId = getPictogramResource(speed);
        pictogram = resourceId == 0
                ? null
                : BitmapFactory.decodeResource(getResources(), resourceId);

        invalidate();
    }

    private void updateContentDescription() {
        setContentDescription(getContext().getString(R.string.overlay_speed_description, speed));
    }

    private int getPictogramResource(int speed) {
        switch (speed) {
            case 30:
                return R.drawable.picto_vitesse_30;
            case 50:
                return R.drawable.picto_vitesse_50;
            case 70:
                return R.drawable.picto_vitesse_70;
            case 80:
                return R.drawable.picto_vitesse_80;
            case 90:
                return R.drawable.picto_vitesse_90;
            case 110:
                return R.drawable.picto_vitesse_110;
            case 130:
                return R.drawable.picto_vitesse_130;
            default:
                return 0;
        }
    }

    private void drawPictogram(Canvas canvas) {
        if (getWidth() == 0 || getHeight() == 0) {
            return;
        }

        float scale = Math.min(
                (float) getWidth() / pictogram.getWidth(),
                (float) getHeight() / pictogram.getHeight()
        );

        int width = Math.round(pictogram.getWidth() * scale);
        int height = Math.round(pictogram.getHeight() * scale);

        int left = (getWidth() - width) / 2;
        int top = (getHeight() - height) / 2;

        Rect destination = new Rect(
                left,
                top,
                left + width,
                top + height
        );

        canvas.drawBitmap(pictogram, null, destination, paint);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        if (pictogram != null) {
            drawPictogram(canvas);
        } else {
            float centerX = getWidth() / 2.0f;
            float centerY = getHeight() / 2.0f;
            float radius = Math.min(getWidth(), getHeight()) / 2.0f - 4;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.WHITE);
            canvas.drawCircle(centerX, centerY, radius, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(4);
            // paint.setColor(getResources().getColor(R.color.speed_red));
            paint.setColor(ContextCompat.getColor(getContext(), R.color.speed_red));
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
}

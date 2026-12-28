package com.assistanceinformatiquetoulouse.velos.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import com.assistanceinformatiquetoulouse.velos.R;

public final class RadarTypeIconView extends View {
    private static final int[] COLORS = {
            Color.rgb(69, 90, 100), Color.rgb(84, 110, 122), Color.rgb(0, 121, 140),
            Color.rgb(0, 137, 123), Color.rgb(46, 125, 50), Color.rgb(127, 127, 127),
            Color.rgb(97, 97, 97), Color.rgb(211, 47, 47), Color.rgb(239, 108, 0),
            Color.rgb(245, 127, 23), Color.rgb(106, 27, 154), Color.rgb(94, 53, 177),
            Color.rgb(57, 73, 171), Color.rgb(21, 101, 192)
    };

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int radarType;
    private Bitmap pictogram;

    public RadarTypeIconView(Context context) {
        super(context);
        initialize();
    }

    public RadarTypeIconView(Context context, AttributeSet attrs) {
        super(context, attrs);
        initialize();
    }

    public RadarTypeIconView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initialize();
    }

    private void initialize() {
        updateContentDescription();
    }

    // REQ_APP_2.2.3_004
    public void setRadarType(int radarType) {
        this.radarType = radarType;
        updateContentDescription();

        int resourceId = getPictogramResource(radarType);
        pictogram = resourceId == 0
                ? null
                : BitmapFactory.decodeResource(getResources(), resourceId);

        invalidate();
    }

    private void updateContentDescription() {
        setContentDescription(getContext().getString(R.string.overlay_type_description, radarType));
    }

    private int getPictogramResource(int radarType) {
        switch (radarType) {
            case 0:
                return R.drawable.picto_radar_0;
            case 1:
                return R.drawable.picto_radar_1;
            case 2:
                return R.drawable.picto_radar_2;
            case 3:
                return R.drawable.picto_radar_3;
            case 4:
                return R.drawable.picto_radar_4;
            case 5:
                return R.drawable.picto_radar_5;
            case 6:
                return R.drawable.picto_radar_6;
            case 7:
                return R.drawable.picto_radar_7;
            case 8:
                return R.drawable.picto_radar_8;
            case 9:
                return R.drawable.picto_radar_9;
            case 10:
                return R.drawable.picto_radar_10;
            case 11:
                return R.drawable.picto_radar_11;
            case 12:
                return R.drawable.picto_radar_12;
            case 13:
                return R.drawable.picto_radar_13;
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
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (pictogram != null) {
            drawPictogram(canvas);
        } else {
            int color = COLORS[Math.max(0, Math.min(COLORS.length - 1, radarType))];
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(color);
            canvas.drawRoundRect(new RectF(2, 2, getWidth() - 2, getHeight() - 2),
                    12, 12, paint);
            paint.setColor(Color.WHITE);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setFakeBoldText(true);
            paint.setTextSize(getHeight() * 0.42f);
            String text = String.valueOf(radarType);
            Paint.FontMetrics metrics = paint.getFontMetrics();
            float baseline = getHeight() / 2.0f - (metrics.ascent + metrics.descent) / 2;
            canvas.drawText(text, getWidth() / 2.0f, baseline, paint);
        }
    }
}

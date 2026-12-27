package com.assistanceinformatiquetoulouse.velos.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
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
        invalidate();
    }

    private void updateContentDescription() {
        setContentDescription(getContext().getString(R.string.overlay_type_description, radarType));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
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

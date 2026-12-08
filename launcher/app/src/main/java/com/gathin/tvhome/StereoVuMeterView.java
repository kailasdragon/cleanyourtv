package com.gathin.tvhome;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.media.audiofx.Visualizer;
import android.view.View;

@SuppressWarnings({"MissingPermission", "deprecation"})
public class StereoVuMeterView extends View {
    private Visualizer visualizer;
    private float leftLevel = 0f, rightLevel = 0f, leftPeak = 0f, rightPeak = 0f;
    private int peakHoldL = 0, peakHoldR = 0;
    private final int segments = 24;
    private final RectF rect = new RectF();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public StereoVuMeterView(Context context) {
        super(context);
        labelPaint.setColor(Color.argb(175, 215, 225, 240));
        labelPaint.setTextSize(22f);
        labelPaint.setFakeBoldText(true);
    }

    public void startAudio() {
        if (visualizer != null) return;
        try {
            Visualizer v = new Visualizer(0);
            v.setCaptureSize(Visualizer.getCaptureSizeRange()[0]);
            v.setDataCaptureListener(new Visualizer.OnDataCaptureListener() {
                @Override
                public void onWaveFormDataCapture(Visualizer vis, byte[] waveform, int rate) {
                    if (waveform == null || waveform.length == 0) return;
                    float sumL = 0f, sumR = 0f;
                    int half = waveform.length / 2;
                    for (int i = 0; i < half; i++) {
                        float s = Math.abs((waveform[i] & 0xFF) - 128) / 128f;
                        if (s > sumL) sumL = s;
                    }
                    for (int i = half; i < waveform.length; i++) {
                        float s = Math.abs((waveform[i] & 0xFF) - 128) / 128f;
                        if (s > sumR) sumR = s;
                    }
                    float tL = Math.min(1f, sumL * 1.45f);
                    float tR = Math.min(1f, sumR * 1.45f);
                    leftLevel = tL > leftLevel ? tL : leftLevel * 0.78f;
                    rightLevel = tR > rightLevel ? tR : rightLevel * 0.78f;

                    if (leftLevel >= leftPeak) { leftPeak = leftLevel; peakHoldL = 18; }
                    else if (peakHoldL > 0) peakHoldL--;
                    else leftPeak = Math.max(0f, leftPeak - 0.03f);

                    if (rightLevel >= rightPeak) { rightPeak = rightLevel; peakHoldR = 18; }
                    else if (peakHoldR > 0) peakHoldR--;
                    else rightPeak = Math.max(0f, rightPeak - 0.03f);

                    postInvalidateOnAnimation();
                }
                @Override
                public void onFftDataCapture(Visualizer vis, byte[] fft, int rate) {}
            }, Visualizer.getMaxCaptureRate() / 2, true, false);
            v.setEnabled(true);
            visualizer = v;
        } catch (Throwable ignored) {}
    }

    public void stopAudio() {
        try {
            if (visualizer != null) {
                visualizer.setEnabled(false);
                visualizer.release();
            }
        } catch (Throwable ignored) {}
        visualizer = null;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth(), h = getHeight();
        if (w <= 0f || h <= 0f) return;
        float padX = w * 0.14f;
        float barAreaW = w - padX * 2f - 44f;
        float segGap = 6f;
        float segW = (barAreaW - segGap * (segments - 1)) / segments;
        float barH = 14f;
        float topY = h * 0.30f;
        float botY = topY + barH + 12f;

        canvas.drawText("L", padX, topY + barH - 1f, labelPaint);
        canvas.drawText("R", padX, botY + barH - 1f, labelPaint);
        drawChannel(canvas, padX + 36f, topY, segW, barH, segGap, leftLevel, leftPeak);
        drawChannel(canvas, padX + 36f, botY, segW, barH, segGap, rightLevel, rightPeak);
    }

    private void drawChannel(Canvas canvas, float startX, float y, float segW, float segH, float gap, float level, float peak) {
        int activeCount = (int) (level * segments);
        int peakIdx = (int) (peak * (segments - 1));
        for (int i = 0; i < segments; i++) {
            float x = startX + i * (segW + gap);
            rect.set(x, y, x + segW, y + segH);
            boolean isLit = i < activeCount || (peak > 0.03f && i == peakIdx);
            if (i >= 20) paint.setColor(isLit ? Color.rgb(255, 68, 68) : Color.argb(40, 255, 68, 68));
            else if (i >= 15) paint.setColor(isLit ? Color.rgb(255, 184, 46) : Color.argb(40, 255, 184, 46));
            else paint.setColor(isLit ? Color.rgb(46, 229, 130) : Color.argb(40, 46, 229, 130));
            canvas.drawRoundRect(rect, 4f, 4f, paint);
        }
    }
}

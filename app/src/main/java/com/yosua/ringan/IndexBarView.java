package com.yosua.ringan;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;

public class IndexBarView extends View {
    public interface Listener {
        void onLetter(char c);
    }

    public static final String LETTERS = "#ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private final Paint normal = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint activePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Listener listener;
    private char active = 0;

    public IndexBarView(Context context) {
        super(context);
        float sp = getResources().getDisplayMetrics().scaledDensity;
        normal.setTextSize(10 * sp);
        normal.setColor(0x80FFFFFF);
        normal.setTextAlign(Paint.Align.CENTER);
        activePaint.setTextSize(11 * sp);
        activePaint.setColor(Color.WHITE);
        activePaint.setTypeface(Typeface.DEFAULT_BOLD);
        activePaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setListener(Listener l) {
        listener = l;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int n = LETTERS.length();
        float h = getHeight();
        if (h <= 0) return;
        float step = h / (float) n;
        float cx = getWidth() / 2f;
        for (int i = 0; i < n; i++) {
            char c = LETTERS.charAt(i);
            Paint p = (c == active) ? activePaint : normal;
            Paint.FontMetrics fm = p.getFontMetrics();
            float y = i * step + step / 2f - (fm.ascent + fm.descent) / 2f;
            canvas.drawText(String.valueOf(c), cx, y, p);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int action = e.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
            int n = LETTERS.length();
            float y = Math.max(0, Math.min(getHeight() - 1, e.getY()));
            int i = (int) (y / getHeight() * n);
            if (i >= n) i = n - 1;
            char c = LETTERS.charAt(i);
            if (c != active) {
                active = c;
                invalidate();
                performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                if (listener != null) listener.onLetter(c);
            }
            return true;
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            active = 0;
            invalidate();
            return true;
        }
        return super.onTouchEvent(e);
    }
}

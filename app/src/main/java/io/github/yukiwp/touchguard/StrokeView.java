package io.github.yukiwp.touchguard;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;

final class StrokeView extends View {
    interface Listener { void onStroke(float[] points); }
    private final Listener listener;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final ArrayList<Float> points = new ArrayList<>();
    private boolean tracking, cancelled;
    StrokeView(Context context, Listener listener) {
        super(context); this.listener = listener;
        paint.setColor(0xff38bdf8); paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(5 * getResources().getDisplayMetrics().density);
        paint.setStrokeCap(Paint.Cap.ROUND); paint.setStrokeJoin(Paint.Join.ROUND);
        setContentDescription(context.getString(R.string.stroke_area));
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }
    void reset() { tracking = false; cancelled = false; points.clear(); path.reset(); invalidate(); }
    private void append(float x, float y) {
        if (points.size() >= 8190) { cancelled = true; path.reset(); points.clear(); return; }
        points.add(x); points.add(y); path.lineTo(x, y);
    }
    @Override protected void onDraw(Canvas canvas) { super.onDraw(canvas); canvas.drawPath(path, paint); }
    @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) { reset(); }
    @Override public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                reset(); tracking = true;
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                points.add(event.getX()); points.add(event.getY()); path.moveTo(event.getX(), event.getY());
                break;
            case MotionEvent.ACTION_POINTER_DOWN:
                cancelled = true; points.clear(); path.reset(); break;
            case MotionEvent.ACTION_MOVE:
                if (tracking && !cancelled && event.getPointerCount() == 1) {
                    for (int i = 0; i < event.getHistorySize() && !cancelled; i++) append(event.getHistoricalX(i), event.getHistoricalY(i));
                    if (!cancelled) append(event.getX(), event.getY());
                }
                break;
            case MotionEvent.ACTION_UP:
                if (tracking && !cancelled) {
                    append(event.getX(), event.getY());
                    if (!cancelled) {
                        float[] stroke = new float[points.size()];
                        for (int i = 0; i < stroke.length; i++) stroke[i] = points.get(i);
                        reset(); listener.onStroke(stroke);
                    }
                }
                reset(); if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false); performClick(); break;
            case MotionEvent.ACTION_CANCEL:
                reset(); if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false); break;
            default: break;
        }
        invalidate();
        return true;
    }
    @Override public boolean performClick() { super.performClick(); return true; }
}

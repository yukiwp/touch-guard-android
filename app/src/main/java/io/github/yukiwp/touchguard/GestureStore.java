package io.github.yukiwp.touchguard;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONException;

final class GestureStore {
    private GestureStore() {}
    static float[] load(Context context) {
        try {
            JSONArray array = new JSONArray(context.getSharedPreferences("gesture", Context.MODE_PRIVATE).getString("stroke", "[]"));
            if (array.length() > 8192) return null;
            float[] points = new float[array.length()];
            for (int i = 0; i < points.length; i++) points[i] = (float) array.getDouble(i);
            return GestureMatcher.valid(points) ? points : null;
        } catch (JSONException e) { return null; }
    }
    static boolean save(Context context, float[] points) {
        if (!GestureMatcher.valid(points)) return false;
        JSONArray array = new JSONArray();
        try { for (float point : points) array.put((double) point); }
        catch (JSONException e) { return false; }
        return context.getSharedPreferences("gesture", Context.MODE_PRIVATE).edit().putString("stroke", array.toString()).commit();
    }
}

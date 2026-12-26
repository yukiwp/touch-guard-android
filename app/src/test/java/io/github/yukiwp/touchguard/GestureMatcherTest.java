package io.github.yukiwp.touchguard;
import org.junit.Test;
import static org.junit.Assert.*;

public class GestureMatcherTest {
    private final float[] line = {0,0, 50,0, 100,0};
    @Test public void matchesTranslatedScaledLine() { assertTrue(GestureMatcher.matches(line, new float[]{200,300, 250,300, 600,300})); }
    @Test public void matchesDifferentSamplingSpeed() { assertTrue(GestureMatcher.matches(line, new float[]{0,0, 1,0, 2,0, 90,0, 100,0})); }
    @Test public void rejectsReverseDirection() { assertFalse(GestureMatcher.matches(line, new float[]{100,0, 0,0})); }
    @Test public void rejectsDifferentOrientation() { assertFalse(GestureMatcher.matches(line, new float[]{0,0, 0,100})); }
    @Test public void rejectsDifferentShape() { assertFalse(GestureMatcher.matches(line, new float[]{0,0, 0,100, 100,100})); }
    @Test public void acceptsVeryShortSimpleStroke() { assertTrue(GestureMatcher.valid(new float[]{0,0, 0.01f,0})); }
    @Test public void ignoresRepeatedPoints() { assertTrue(GestureMatcher.matches(line, new float[]{0,0, 0,0, 100,0, 100,0})); }
    @Test public void rejectsTapAndMalformedInput() {
        assertFalse(GestureMatcher.valid(new float[]{1,1, 1,1}));
        assertFalse(GestureMatcher.valid(new float[]{1,1,2}));
        assertFalse(GestureMatcher.valid(new float[]{Float.NaN,0,1,1}));
        assertFalse(GestureMatcher.matches(null,line));
    }
    @Test public void acceptsTranslatedScaledCorner() {
        assertTrue(GestureMatcher.matches(new float[]{0,0,0,100,100,100}, new float[]{10,20,10,220,210,220}));
    }
    @Test public void rejectsUnboundedInput() { assertFalse(GestureMatcher.valid(new float[8194])); }
}

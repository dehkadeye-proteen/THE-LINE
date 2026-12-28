package com.theline.engine;

import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class LineStrokeTest {
    @Test public void preservesEndpointsAndProducesLength() {
        LineStroke stroke = LineStroke.create(List.of(
                new LineStroke.Point(0, 0),
                new LineStroke.Point(1, 0),
                new LineStroke.Point(2, 0)), 0.25f, 0.01f, 64);
        assertEquals(0f, stroke.points().get(0).x(), 0.0001f);
        assertEquals(2f, stroke.points().get(stroke.pointCount() - 1).x(), 0.0001f);
        assertEquals(2f, stroke.length(), 0.001f);
        assertTrue(stroke.isUsable(1f));
    }

    @Test public void boundsPointCount() {
        java.util.ArrayList<LineStroke.Point> raw = new java.util.ArrayList<>();
        for (int i = 0; i < 1000; i++) raw.add(new LineStroke.Point(i * 0.01f, (float)Math.sin(i)));
        LineStroke stroke = LineStroke.create(raw, 0.01f, 0f, 80);
        assertTrue(stroke.pointCount() <= 80);
    }

    @Test public void rejectsNonFiniteCoordinates() {
        try {
            new LineStroke.Point(Float.NaN, 0f);
            fail("NaN must be rejected");
        } catch (IllegalArgumentException expected) { }
    }
}

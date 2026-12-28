package com.theline.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Immutable, bounded geometry for a player-drawn line.
 *
 * Coordinates are game-world units. This class deliberately knows nothing
 * about rendering or physics: both systems consume the same canonical points.
 */
public final class LineStroke {
    public record Point(float x, float y) {
        public Point {
            if (!Float.isFinite(x) || !Float.isFinite(y)) {
                throw new IllegalArgumentException("Stroke coordinates must be finite");
            }
        }
        public float distance(Point other) {
            return (float) Math.hypot(other.x - x, other.y - y);
        }
        public Point interpolate(Point other, float t) {
            return new Point(x + (other.x - x) * t, y + (other.y - y) * t);
        }
    }

    public static final int DEFAULT_MAX_POINTS = 256;
    private final List<Point> points;
    private final float length;

    private LineStroke(List<Point> points) {
        this.points = Collections.unmodifiableList(new ArrayList<>(points));
        float total = 0f;
        for (int i = 1; i < points.size(); i++) total += points.get(i - 1).distance(points.get(i));
        this.length = total;
    }

    /**
     * Builds a stroke by spacing samples evenly, then simplifying them.
     * Returns an empty stroke for fewer than two usable points.
     */
    public static LineStroke create(List<Point> raw, float sampleSpacing,
                                    float simplifyTolerance, int maxPoints) {
        if (raw == null) throw new IllegalArgumentException("raw points are required");
        if (!(sampleSpacing > 0f) || !(simplifyTolerance >= 0f) || maxPoints < 2) {
            throw new IllegalArgumentException("Invalid stroke sampling configuration");
        }
        if (raw.size() < 2) return new LineStroke(List.of());

        List<Point> sampled = resample(raw, sampleSpacing);
        List<Point> simplified = simplify(sampled, simplifyTolerance);
        if (simplified.size() > maxPoints) simplified = reduceEvenly(simplified, maxPoints);
        return new LineStroke(simplified);
    }

    private static List<Point> resample(List<Point> raw, float spacing) {
        List<Point> out = new ArrayList<>();
        Point first = raw.get(0);
        out.add(first);
        float carry = 0f;
        Point anchor = first;
        for (int i = 1; i < raw.size(); i++) {
            Point end = raw.get(i);
            float segment = anchor.distance(end);
            if (segment < 1e-6f) continue;
            float travelled = spacing - carry;
            while (travelled <= segment) {
                Point next = anchor.interpolate(end, travelled / segment);
                out.add(next);
                anchor = next;
                segment = anchor.distance(end);
                travelled = spacing;
            }
            carry += anchor.distance(end);
            anchor = end;
            if (carry >= spacing) carry %= spacing;
        }
        Point last = raw.get(raw.size() - 1);
        if (out.get(out.size() - 1).distance(last) > 1e-5f) out.add(last);
        return out;
    }

    private static List<Point> simplify(List<Point> input, float tolerance) {
        if (input.size() <= 2 || tolerance == 0f) return input;
        boolean[] keep = new boolean[input.size()];
        keep[0] = true;
        keep[input.size() - 1] = true;
        simplifyRange(input, 0, input.size() - 1, tolerance * tolerance, keep);
        List<Point> result = new ArrayList<>();
        for (int i = 0; i < input.size(); i++) if (keep[i]) result.add(input.get(i));
        return result;
    }

    private static void simplifyRange(List<Point> p, int start, int end,
                                      float toleranceSquared, boolean[] keep) {
        Point a = p.get(start), b = p.get(end);
        float max = toleranceSquared;
        int selected = -1;
        for (int i = start + 1; i < end; i++) {
            float d = distanceToSegmentSquared(p.get(i), a, b);
            if (d > max) { max = d; selected = i; }
        }
        if (selected >= 0) {
            keep[selected] = true;
            simplifyRange(p, start, selected, toleranceSquared, keep);
            simplifyRange(p, selected, end, toleranceSquared, keep);
        }
    }

    private static float distanceToSegmentSquared(Point p, Point a, Point b) {
        float dx = b.x - a.x, dy = b.y - a.y;
        float denominator = dx * dx + dy * dy;
        if (denominator < 1e-12f) {
            float x = p.x - a.x, y = p.y - a.y;
            return x * x + y * y;
        }
        float t = Math.max(0f, Math.min(1f, ((p.x - a.x) * dx + (p.y - a.y) * dy) / denominator));
        float x = p.x - (a.x + t * dx), y = p.y - (a.y + t * dy);
        return x * x + y * y;
    }

    private static List<Point> reduceEvenly(List<Point> input, int max) {
        List<Point> result = new ArrayList<>(max);
        for (int i = 0; i < max; i++) {
            int index = Math.round(i * (input.size() - 1f) / (max - 1f));
            result.add(input.get(index));
        }
        return result;
    }

    public List<Point> points() { return points; }
    public int pointCount() { return points.size(); }
    public float length() { return length; }
    public boolean isUsable(float minimumLength) {
        return points.size() >= 2 && length >= minimumLength;
    }
}

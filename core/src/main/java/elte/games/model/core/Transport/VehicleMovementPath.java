package elte.games.model.core.Transport;

import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Distance-parameterized centerline for vehicle movement.
 *
 * <p>The path is built in grid space from road/bridge tile centers. Straight
 * sections are lines, while 90-degree corners are rounded with one quadratic
 * curve so position and tangent come from the same source.</p>
 */
public class VehicleMovementPath {
    static final float TURN_RADIUS_GRID = 0.38f;
    private static final float TURN_SPEED_SCALE = 0.56f;
    private static final float STRAIGHT_SPEED_SCALE = 1.0f;
    private static final int CURVE_LENGTH_SAMPLES = 16;
    private static final float EPSILON = 0.0001f;

    private final List<PathSegment> segments;
    private final List<Waypoint> waypoints;
    private final float length;
    private final Vector2 fallbackPosition;
    private final Vector2 fallbackTangent;

    private VehicleMovementPath(
        List<PathSegment> segments,
        List<Waypoint> waypoints,
        float length,
        Vector2 fallbackPosition,
        Vector2 fallbackTangent
    ) {
        this.segments = segments;
        this.waypoints = waypoints;
        this.length = length;
        this.fallbackPosition = fallbackPosition.cpy();
        this.fallbackTangent = fallbackTangent.cpy();
    }

    public static VehicleMovementPath fromTilePath(int startX, int startY, List<Vector2> remainingPath) {
        List<Vector2> points = new ArrayList<>();
        points.add(new Vector2(startX, startY));
        if (remainingPath != null) {
            for (Vector2 point : remainingPath) {
                points.add(new Vector2(Math.round(point.x), Math.round(point.y)));
            }
        }

        Vector2 fallbackTangent = points.size() > 1
            ? direction(points.get(0), points.get(1))
            : new Vector2(0f, 1f);

        if (points.size() <= 1) {
            List<Waypoint> singleWaypoint = Collections.singletonList(new Waypoint(startX, startY, 0f));
            return new VehicleMovementPath(
                Collections.emptyList(),
                singleWaypoint,
                0f,
                points.get(0),
                fallbackTangent
            );
        }

        List<PathSegment> segments = new ArrayList<>();
        List<Waypoint> waypoints = new ArrayList<>();
        waypoints.add(new Waypoint(Math.round(points.get(0).x), Math.round(points.get(0).y), 0f));

        float totalLength = 0f;
        Vector2 cursor = points.get(0).cpy();

        for (int i = 1; i < points.size(); i++) {
            Vector2 previous = points.get(i - 1);
            Vector2 current = points.get(i);
            boolean currentIsTurn = i < points.size() - 1 && isTurn(previous, current, points.get(i + 1));

            if (currentIsTurn) {
                Vector2 incoming = direction(previous, current);
                Vector2 outgoing = direction(current, points.get(i + 1));
                Vector2 entry = current.cpy().mulAdd(incoming, -TURN_RADIUS_GRID);
                Vector2 exit = current.cpy().mulAdd(outgoing, TURN_RADIUS_GRID);

                totalLength = addLineIfNeeded(segments, cursor, entry, totalLength);
                QuadraticSegment turnSegment = new QuadraticSegment(entry, current, exit);
                segments.add(turnSegment.withStartDistance(totalLength));
                waypoints.add(new Waypoint(Math.round(current.x), Math.round(current.y),
                    totalLength + turnSegment.getLength() * 0.5f));
                totalLength += turnSegment.getLength();
                cursor = exit;
            } else {
                totalLength = addLineIfNeeded(segments, cursor, current, totalLength);
                waypoints.add(new Waypoint(Math.round(current.x), Math.round(current.y), totalLength));
                cursor = current.cpy();
            }
        }

        return new VehicleMovementPath(segments, waypoints, totalLength, points.get(0), fallbackTangent);
    }

    public float getLength() {
        return length;
    }

    public int getWaypointCount() {
        return waypoints.size();
    }

    public Waypoint getWaypoint(int index) {
        return waypoints.get(index);
    }

    public Sample sample(float distance) {
        if (segments.isEmpty()) {
            return new Sample(fallbackPosition, fallbackTangent, STRAIGHT_SPEED_SCALE);
        }

        float clampedDistance = clamp(distance, 0f, length);
        for (PathSegment segment : segments) {
            if (clampedDistance <= segment.getEndDistance() + EPSILON) {
                return segment.sample(clampedDistance - segment.getStartDistance());
            }
        }

        return segments.get(segments.size() - 1).sample(segments.get(segments.size() - 1).getLength());
    }

    public float getMinimumSpeedScale(float distance, float lookAheadDistance) {
        float endDistance = clamp(distance + Math.max(0f, lookAheadDistance), 0f, length);
        float minScale = sample(distance).speedScale;

        for (PathSegment segment : segments) {
            if (segment.getEndDistance() < distance || segment.getStartDistance() > endDistance) {
                continue;
            }
            minScale = Math.min(minScale, segment.getSpeedScale());
        }

        return minScale;
    }

    private static float addLineIfNeeded(
        List<PathSegment> segments,
        Vector2 start,
        Vector2 end,
        float currentLength
    ) {
        if (start.dst2(end) <= EPSILON) {
            return currentLength;
        }

        LineSegment segment = new LineSegment(start, end);
        segments.add(segment.withStartDistance(currentLength));
        return currentLength + segment.getLength();
    }

    private static boolean isTurn(Vector2 previous, Vector2 current, Vector2 next) {
        Vector2 incoming = direction(previous, current);
        Vector2 outgoing = direction(current, next);
        return !incoming.isZero(EPSILON) && !outgoing.isZero(EPSILON)
            && Math.abs(incoming.dot(outgoing)) < 0.5f;
    }

    private static Vector2 direction(Vector2 from, Vector2 to) {
        Vector2 direction = to.cpy().sub(from);
        if (direction.isZero(EPSILON)) {
            return new Vector2();
        }
        return direction.nor();
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    public static class Sample {
        private final Vector2 position;
        private final Vector2 tangent;
        private final float speedScale;

        private Sample(Vector2 position, Vector2 tangent, float speedScale) {
            this.position = position.cpy();
            this.tangent = tangent.cpy();
            this.speedScale = speedScale;
        }

        public Vector2 getPosition() {
            return position.cpy();
        }

        public Vector2 getTangent() {
            return tangent.cpy();
        }

        public float getSpeedScale() {
            return speedScale;
        }
    }

    public static class Waypoint {
        private final int x;
        private final int y;
        private final float distance;

        private Waypoint(int x, int y, float distance) {
            this.x = x;
            this.y = y;
            this.distance = distance;
        }

        public int getX() {
            return x;
        }

        public int getY() {
            return y;
        }

        public float getDistance() {
            return distance;
        }
    }

    private abstract static class PathSegment {
        private final Vector2 start;
        private final Vector2 end;
        private final float length;
        private final float speedScale;
        private float startDistance;

        private PathSegment(Vector2 start, Vector2 end, float length, float speedScale) {
            this.start = start.cpy();
            this.end = end.cpy();
            this.length = length;
            this.speedScale = speedScale;
        }

        PathSegment withStartDistance(float startDistance) {
            this.startDistance = startDistance;
            return this;
        }

        float getStartDistance() {
            return startDistance;
        }

        float getEndDistance() {
            return startDistance + length;
        }

        float getLength() {
            return length;
        }

        float getSpeedScale() {
            return speedScale;
        }

        Vector2 getStart() {
            return start.cpy();
        }

        Vector2 getEnd() {
            return end.cpy();
        }

        abstract Sample sample(float localDistance);
    }

    private static class LineSegment extends PathSegment {
        private final Vector2 tangent;

        private LineSegment(Vector2 start, Vector2 end) {
            super(start, end, start.dst(end), STRAIGHT_SPEED_SCALE);
            this.tangent = end.cpy().sub(start).nor();
        }

        @Override
        Sample sample(float localDistance) {
            float t = getLength() <= EPSILON ? 0f : clamp(localDistance / getLength(), 0f, 1f);
            Vector2 position = getStart().lerp(getEnd(), t);
            return new Sample(position, tangent, getSpeedScale());
        }
    }

    private static class QuadraticSegment extends PathSegment {
        private final Vector2 control;

        private QuadraticSegment(Vector2 start, Vector2 control, Vector2 end) {
            super(start, end, approximateLength(start, control, end), TURN_SPEED_SCALE);
            this.control = control.cpy();
        }

        @Override
        Sample sample(float localDistance) {
            float targetDistance = clamp(localDistance, 0f, getLength());
            Vector2 previous = getStart();
            float walked = 0f;

            for (int i = 1; i <= CURVE_LENGTH_SAMPLES; i++) {
                float t = i / (float) CURVE_LENGTH_SAMPLES;
                Vector2 current = quadratic(getStart(), control, getEnd(), t);
                float segmentLength = previous.dst(current);

                if (walked + segmentLength >= targetDistance) {
                    float segmentProgress = segmentLength <= EPSILON ? 0f : (targetDistance - walked) / segmentLength;
                    float resolvedT = (i - 1 + segmentProgress) / CURVE_LENGTH_SAMPLES;
                    return new Sample(
                        quadratic(getStart(), control, getEnd(), resolvedT),
                        quadraticTangent(getStart(), control, getEnd(), resolvedT),
                        getSpeedScale()
                    );
                }

                walked += segmentLength;
                previous = current;
            }

            return new Sample(getEnd(), quadraticTangent(getStart(), control, getEnd(), 1f), getSpeedScale());
        }

        private static float approximateLength(Vector2 start, Vector2 control, Vector2 end) {
            Vector2 previous = start;
            float length = 0f;

            for (int i = 1; i <= CURVE_LENGTH_SAMPLES; i++) {
                float t = i / (float) CURVE_LENGTH_SAMPLES;
                Vector2 current = quadratic(start, control, end, t);
                length += previous.dst(current);
                previous = current;
            }

            return length;
        }

        private static Vector2 quadratic(Vector2 start, Vector2 control, Vector2 end, float t) {
            float u = 1f - t;
            return new Vector2(
                u * u * start.x + 2f * u * t * control.x + t * t * end.x,
                u * u * start.y + 2f * u * t * control.y + t * t * end.y
            );
        }

        private static Vector2 quadraticTangent(Vector2 start, Vector2 control, Vector2 end, float t) {
            Vector2 tangent = new Vector2(
                2f * (1f - t) * (control.x - start.x) + 2f * t * (end.x - control.x),
                2f * (1f - t) * (control.y - start.y) + 2f * t * (end.y - control.y)
            );
            if (tangent.isZero(EPSILON)) {
                return direction(start, end);
            }
            return tangent.nor();
        }
    }
}

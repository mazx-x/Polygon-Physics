package Math.Physics.Collisions;

import GameComponents.Polygon;
import Math.Vector2.Vector2;

public class SAT {

    // Represents the 1D projection of a shape onto an axis
    private static class Projection {
        float min;
        float max;

        public Projection(float min, float max) {
            this.min = min;
            this.max = max;
        }

        public boolean overlaps(Projection other) {
            return this.max > other.min && other.max > this.min;
        }

        public float getOverlap(Projection other) {
            return Math.min(this.max, other.max) - Math.max(this.min, other.min);
        }
    }

    // Projects the vertices of a polygon onto a given axis
    private static Projection project(Vector2[] vertices, Vector2 axis) {
        float min = axis.dot(vertices[0]);
        float max = min;

        for (int i = 1; i < vertices.length; i++) {
            float p = axis.dot(vertices[i]);
            if (p < min) {
                min = p;
            } else if (p > max) {
                max = p;
            }
        }
        return new Projection(min, max);
    }

    // Main SAT collision detection function. Returns the Minimum Translation Vector (MTV) or null if no collision.
    public static Vector2 getCollisionMtv(Polygon p1, Polygon p2) {
        float overlap = Float.POSITIVE_INFINITY;
        Vector2 smallestAxis = null;

        // Combine axes from both polygons
        Vector2[] allAxes = new Vector2[p1.axes.length + p2.axes.length];
        System.arraycopy(p1.axes, 0, allAxes, 0, p1.axes.length);
        System.arraycopy(p2.axes, 0, allAxes, p1.axes.length, p2.axes.length);

        for (Vector2 axis : allAxes) {
            Projection proj1 = project(p1.getVertices(), axis);
            Projection proj2 = project(p2.getVertices(), axis);

            if (!proj1.overlaps(proj2)) {
                // Found a separating axis, no collision
                return null;
            } else {
                // Overlap found, find the minimum
                float o = proj1.getOverlap(proj2);
                if (o < overlap) {
                    overlap = o;
                    smallestAxis = axis;
                }
            }
        }

        // If we're here, a collision occurred.
        // The Minimum Translation Vector (MTV) is the smallestAxis scaled by the overlap.
        Vector2 mtv = smallestAxis.mul(overlap);

        // Ensure the MTV is pointing away from p1
        Vector2 center1 = p1.pos;
        Vector2 center2 = p2.pos;
        Vector2 direction = center2.sub(center1);
        if (direction.dot(mtv) < 0) {
            mtv = mtv.mul(-1);
        }

        return mtv;
    }

    // Helper to get vertices from an AABB or Player
    public static Vector2[] getRectVertices(Vector2 pos, int width, int height) {
        return new Vector2[]{
                new Vector2(pos.x, pos.y),
                new Vector2(pos.x + width, pos.y),
                new Vector2(pos.x + width, pos.y + height),
                new Vector2(pos.x, pos.y + height)
        };
    }
}
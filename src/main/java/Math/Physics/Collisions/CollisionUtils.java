package Math.Physics.Collisions;

import Math.Vector2.Vector2;

public class CollisionUtils {
    public static boolean isPointInCircle(Vector2 point, Vector2 circleCenter, float circleRadius){
        float distance = point.sub(circleCenter).mag();
        return distance <= circleRadius;
    }

    public static boolean isPointInBox(Vector2 point, Vector2 boxCenter, float boxWidth, float boxHeight){
        float distanceX = Math.abs(point.x - boxCenter.x);
        float distanceY = Math.abs(point.y - boxCenter.y);

        return distanceX <= boxWidth / 2 && distanceY <= boxHeight / 2;
    }

    public static boolean isPointInPolygon(Vector2 point, Vector2[] vertices) {
        boolean isInside = false;
        int n = vertices.length;
        for (int i = 0, j = n - 1; i < n; j = i++) {
            Vector2 vi = vertices[i];
            Vector2 vj = vertices[j];

            if (((vi.y > point.y) != (vj.y > point.y)) &&
                    (point.x < (vj.x - vi.x) * (point.y - vi.y) / (vj.y - vi.y) + vi.x)) {
                isInside = !isInside;
            }
        }
        return isInside;
    }
}

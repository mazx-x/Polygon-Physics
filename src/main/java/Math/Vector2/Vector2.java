package Math.Vector2;

import java.awt.*;

public class Vector2 {
    public float x;
    public float y;

    public Vector2(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public Vector2(Vector2 vec) {
        x = vec.x;
        y = vec.y;
    }

    public Vector2 add(Vector2 other){
        return new Vector2(this.x + other.x,this.y + other.y);
    }

    public Vector2 sub(Vector2 other){
        return new Vector2(this.x - other.x,this.y - other.y);
    }

    public Vector2 mul(float scaler){
        return new Vector2(this.x * scaler,this.y * scaler);
    }

    public float mag(){
        return (float) Math.sqrt(x * x + y * y);
    }

    public Vector2 normal() {
        return new Vector2(-this.y, this.x).unit();
    }

    public Vector2 unit() {
        float magnitude = this.mag();
        if (magnitude == 0) {
            return new Vector2(0, 0);
        } else {
            return new Vector2(this.x / magnitude, this.y / magnitude);
        }
    }

    public static float dot(Vector2 v1, Vector2 v2) {
        return v1.x * v2.x + v1.y * v2.y;
    }

    public float dot(Vector2 v1) {
        return this.x * v1.x + this.y * v1.y;
    }

    public static double angleAB(Vector2 a,Vector2 b){
        return Math.acos(Vector2.dot(a,b)/ (a.mag() / b.mag()));
    }

    public void drawVector(Graphics2D g2d, double startX, double startY, double n, Color color) {
        g2d.setColor(color);
        // Draw line from (startX, startY) to (startX + vector.x * n, startY + vector.y * n)
        g2d.drawLine(
                (int) startX,
                (int) startY,
                (int) (startX + this.x * n),
                (int) (startY + this.y * n)
        );
    }

    @Override
    public String toString() {
        return "Vector2{" +
                "x=" + x +
                ", y=" + y +
                '}';
    }
}

package GameComponents;

import GameLauncher.Game;
import Inputs.KeyBoardInputHandler;
import Math.Vector2.Vector2;

import java.awt.*;
import java.awt.event.KeyEvent;

public class Polygon extends GameObject implements Controllable {
    public Vector2[] vertices;
    public Vector2[] axes;
    public boolean isPlayer = false;
    public boolean isStatic = false;
    private KeyBoardInputHandler keyHandler;
    private Game game;


    public Polygon(Vector2[] vertices, KeyBoardInputHandler keyHandler, Game game) {
        super(0, 0); // Position will be determined by vertices
        this.vertices = vertices;
        this.axes = calculateAxes(vertices);
        this.pos = calculateCentroid(vertices);
        this.keyHandler = keyHandler;
        this.game = game;
    }

    public Polygon(Vector2[] vertices, Game game) {
        super(0, 0); // Position will be determined by vertices
        this.vertices = vertices;
        this.axes = calculateAxes(vertices);
        this.pos = calculateCentroid(vertices);
        this.keyHandler = null;
        this.game = game;
    }

    public Vector2 calculateCentroid(Vector2[] vertices) {
        float totalX = 0;
        float totalY = 0;
        for (Vector2 vertex : vertices) {
            totalX += vertex.x;
            totalY += vertex.y;
        }
        return new Vector2(totalX / vertices.length, totalY / vertices.length);
    }

    private Vector2[] calculateAxes(Vector2[] vertices) {
        Vector2[] axes = new Vector2[vertices.length];
        for (int i = 0; i < vertices.length; i++) {
            Vector2 p1 = vertices[i];
            Vector2 p2 = vertices[i + 1 == vertices.length ? 0 : i + 1];
            Vector2 edge = p1.sub(p2);
            Vector2 normal = edge.normal();
            axes[i] = normal.unit();
        }
        return axes;
    }

    @Override
    public void draw(Graphics2D g2d) {
        g2d.setColor(Color.CYAN);
        java.awt.Polygon p = new java.awt.Polygon();
        for (Vector2 vertex : vertices) {
            p.addPoint((int) vertex.x, (int) vertex.y);
        }
        g2d.draw(p);
    }

    @Override
    public void update(double dt) {
        if (isPlayer) {
            move(dt);
        }
    }

    public Vector2[] getVertices() {
        return vertices;
    }

    public void move(Vector2 v) {
        for (int i = 0; i < vertices.length; i++) {
            vertices[i] = vertices[i].add(v);
        }
        // Recalculate position and axes after moving
        this.pos = calculateCentroid(vertices);
        this.axes = calculateAxes(vertices);
    }


    @Override
    public void move(double dt) {
        if (keyHandler == null) {
            return;
        }
        acc.x = 0;
        acc.y = 0;

        // Accumulate acceleration based on key presses
        if (keyHandler.isKeyDown(KeyEvent.VK_W)){
            acc.y += -acceleration;
        }
        if (keyHandler.isKeyDown(KeyEvent.VK_S)) {
            acc.y += acceleration;
        }
        if (keyHandler.isKeyDown(KeyEvent.VK_A)) {
            acc.x += -acceleration;
        }
        if (keyHandler.isKeyDown(KeyEvent.VK_D)) {
            acc.x += acceleration;
        }

        // Call applyPhysics
        applyPhysics();
    }

    @Override
    public void applyPhysics() {
        acc = acc.unit().mul(acceleration);
        vel = vel.add(acc);
        vel = vel.mul(1 - friction);
        this.move(vel);
    }
}
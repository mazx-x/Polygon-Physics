package GameComponents.Balls;

import GameComponents.Controllable;
import GameComponents.Polygon;
import GameLauncher.Game;
import Inputs.KeyBoardInputHandler;
import Inputs.MouseInputHandler;
import Math.Vector2.Vector2;

import java.awt.*;
import java.awt.event.KeyEvent;

public class Circle extends Polygon implements Controllable {
    public float r;
    public float d;

    public boolean isPlayer = false;

    public boolean isStatic = false;

    private KeyBoardInputHandler keyHandler;
    private Game game;



    public Circle(float x, float y, float r, KeyBoardInputHandler keyHandler, Game game) {
        super(generateBallVertices(x, y, r, 16),keyHandler,game); // Approximate with 16 vertices
        this.r = r;
        this.d = r * 2;
        this.keyHandler = keyHandler;
        this.game = game;
    }

    private static Vector2[] generateBallVertices(float cx, float cy, float r, int segments) {
        Vector2[] vertices = new Vector2[segments];
        for (int i = 0; i < segments; i++) {
            double angle = 2 * Math.PI * i / segments;
            float x = cx + (float) (r * Math.cos(angle));
            float y = cy + (float) (r * Math.sin(angle));
            vertices[i] = new Vector2(x, y);
        }
        return vertices;
    }


    public void move(double dt){
        if (keyHandler == null){
            return;
        }

        // Reset acceleration at the start
        acc.x = 0;
        acc.y = 0;

        // Accumulate acceleration based on key presses
        if (keyHandler.isKeyDown(KeyEvent.VK_W)){
            acc.y += -acceleration;
        }
        if (keyHandler.isKeyDown(KeyEvent.VK_S)){
            acc.y += acceleration;
        }
        if (keyHandler.isKeyDown(KeyEvent.VK_A)){
            acc.x += -acceleration;
        }
        if (keyHandler.isKeyDown(KeyEvent.VK_D)){
            acc.x += acceleration;
        }

        // Call updatePos
        applyPhysics();
    }

    @Override
    public void applyPhysics(){
        acc = acc.unit().mul(acceleration);
        vel = vel.add(acc);
        vel = vel.mul(1 - friction);
        super.move(vel); // Explicitly call Polygon's move method
    }

    public void moveTo(Vector2 pos){
        this.pos.x = pos.x;
        this.pos.y = pos.y;
    }

    @Override
    public void draw(Graphics2D g2d) {
        g2d.setColor(Color.RED);
        g2d.fillOval((int) (pos.x - r) , (int) (pos.y - r), (int) d, (int) d);
    }
    public void drawBall(Graphics2D g2d, Color color) {
        g2d.setColor(color);
        g2d.fillOval((int) (pos.x - r) , (int) (pos.y - r), (int) d, (int) d);
    }

    public void lineToMouse(Graphics2D g2d, MouseInputHandler mouseInputHandler){
        g2d.setColor(Color.WHITE);
        g2d.drawLine((int) pos.x, (int) pos.y, mouseInputHandler.mx, mouseInputHandler.my);
    }

    public void drawDebugBall(Graphics2D g2d) {
        // Draw velocity vector (n=10, color=GREEN) using the helper
        vel.drawVector(g2d, pos.x, pos.y, 20, Color.GREEN);

        // Draw acceleration vector (n=5, color=BLUE) using the helper
        acc.unit().drawVector(g2d,pos.x, pos.y, 20, Color.BLUE);
    }

    public void drawDebugVec(Graphics2D g2d,Vector2 drawPos){
        // Draw the placeholder circle at drawPos
        g2d.setColor(Color.RED);
        g2d.drawOval((int) (drawPos.x - r) , (int) (drawPos.y - r), (int) d, (int) d);

        vel.drawVector(g2d,1200,600, 18, Color.GREEN);

        acc.unit().drawVector(g2d,1200,600, 18, Color.BLUE);


        acc.normal().drawVector(g2d,1200,600, 18, Color.PINK);
    }

    @Override
    public void update(double dt) {
        if (isStatic) {
            return;
        }
        if (isPlayer) {
            move(dt);
        }

    }

}

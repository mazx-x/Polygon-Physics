package GameComponents.Player;

import GameComponents.Controllable;
import GameComponents.Polygon;
import GameLauncher.Game;
import Inputs.KeyBoardInputHandler;
import Inputs.MouseInputHandler;
import Math.Vector2.Vector2;

import java.awt.*;
import java.awt.event.KeyEvent;

public class Player extends Polygon implements Controllable {
    private MouseInputHandler mouseHandler;
    private KeyBoardInputHandler keyHandler;
    private Game game;

    public boolean isPlayer = false;

    public int width = 20;
    public int height = 20;

    boolean n = false;

    public Player(float x, float y, KeyBoardInputHandler keyHandler, MouseInputHandler mouseHandler, Game game) {
        super(new Vector2[]{ new Vector2(x,y), new Vector2(x+20, y), new Vector2(x+20, y+20), new Vector2(x, y+20) }, keyHandler, game);
        this.keyHandler = keyHandler;
        this.mouseHandler = mouseHandler;
        this.game = game;
    }

    public Player(float x,float y , int width, int height,KeyBoardInputHandler keyHandler, Game game) {
        super(new Vector2[]{ new Vector2(x,y), new Vector2(x+width, y),
                new Vector2(x+width, y+height),
                new Vector2(x, y+height) }, keyHandler, game
        );
        this.keyHandler = keyHandler;
        this.width = width;
        this.height = height;
        this.game = game;
    }

    public void draw(Graphics2D g2d) {
        draw(g2d, Color.RED);
    }
    public void draw(Graphics2D g2d,Color color) {
        g2d.setColor(color);
        // Draw the rectangle centered on the polygon's centroid (pos)
        g2d.fillRect((int) (pos.x - width / 2.0f), (int) (pos.y - height / 2.0f), width, height);
    }


    public void update(double dt) {
        // Only move if this instance is the one currently selected in the Game class
        if (isPlayer) {
            move(dt);
        }
    }


    public void move(double dt){

        // Reset acceleration at the start
        acc.x = 0;
        acc.y = 0;

        if (keyHandler == null){
            return;
        }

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
        if (keyHandler.isKeyDown(KeyEvent.VK_SPACE)){
            n = !n;
        }

        // Call updatePos
        applyPhysics();
    }

    @Override
    public void applyPhysics(){
        // If 'n' is true, teleport to mouse and stop all movement.
        if (n){
            pos.x = mouseHandler.mx;
            pos.y = mouseHandler.my;
            vel = new Vector2(0,0); // Reset velocity to prevent drifting
            return; // Skip physics-based movement for this frame
        }
        acc = acc.unit().mul(acceleration);
        vel = vel.add(acc);
        vel = vel.mul(1 - friction);
        super.move(vel); // Move all vertices by the velocity vector
    }

    public void lineToMouse(Graphics2D g2d, MouseInputHandler mouseInputHandler){
        g2d.setColor(Color.WHITE);
        g2d.drawLine((int) pos.x, (int) pos.y, mouseInputHandler.mx, mouseInputHandler.my);
    }

    public void drawDebugVec(Graphics2D g2d, Vector2 drawPos){
        // Draw the placeholder circle at drawPos
        g2d.setColor(Color.RED);
        g2d.drawRect((int) pos.x, (int) pos.y,20,20);

        vel.drawVector(g2d,1200,600, 18, Color.GREEN);

        acc.unit().drawVector(g2d,1200,600, 18, Color.BLUE);


        acc.normal().drawVector(g2d,1200,600, 18, Color.PINK);
    }

    public void drawDebugVec(Graphics2D g2d){
        g2d.setColor(Color.RED);
//        g2d.drawLine((int) pos.x, (int) pos.y,20,20);

        vel.drawVector(g2d, pos.x, pos.y, 18, Color.GREEN);

        acc.unit().drawVector(g2d,pos.x,pos.y, 18, Color.BLUE);


        acc.normal().drawVector(g2d,pos.x,pos.y, 18, Color.PINK);
    }
}

package GameComponents.AABB;

import GameComponents.Controllable;
import GameComponents.Polygon;
import GameLauncher.Game;
import Inputs.KeyBoardInputHandler;
import Math.Physics.Collisions.CollisionUtils;
import Math.Vector2.Vector2;

import java.awt.*;
import java.awt.event.KeyEvent;

public class AABB extends Polygon implements Controllable {

    public int width;
    public int height;

    public boolean isPlayer = false;

    private KeyBoardInputHandler keyHandler;
    private Game game;



    public AABB(float x, float y, int width, int height, KeyBoardInputHandler keyHandler, Game game) {
        super(new Vector2[]{ new Vector2(x,y), new Vector2(x+width, y), new Vector2(x+width, y+height), new Vector2(x, y+height) }, keyHandler, game);
        this.keyHandler = keyHandler;
        this.width = width;
        this.height = height;
        this.game = game;
    }

    public AABB(float x, float y, int width, int height, Game game) {
        super(new Vector2[]{ new Vector2(x,y), new Vector2(x+width, y), new Vector2(x+width, y+height), new Vector2(x, y+height) }, null, game);
        this.keyHandler = null;
        this.width = width;
        this.height = height;
        this.game = game;
    }

    public void draw(Graphics2D g2d) {
        g2d.setColor(Color.WHITE);
        g2d.fillRect((int) (pos.x - width / 2.0f), (int) (pos.y - height / 2.0f), width, height);
    }

    public void update(double dt) {
        // If this AABB is controllable, move it.
        if (isPlayer) {
            move(dt);
        }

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

        // Call updatePos
        applyPhysics();
    }

    @Override
    public void applyPhysics() {
        acc = acc.unit().mul(acceleration);
        vel = vel.add(acc);
        vel = vel.mul(1 - friction);
        super.move(vel);
    }
}

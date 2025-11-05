package GameComponents;

import Math.Vector2.Vector2;

import java.awt.*;

public abstract class GameObject {

    public Vector2 pos;
    public Vector2 vel = new Vector2(0,0);
    public Vector2 acc = new Vector2(0,0);
    public float friction = 0.05f;
    public float acceleration = .9f;

    public GameObject(float x,float y) {
        this.pos = new Vector2(x,y);
    }

    public abstract void draw(Graphics2D g2d);
    public abstract void update(double dt);//dt = delta time

    public void addVel(Vector2 v){
        this.vel.add(v);
    }
    public void addPos(Vector2 v){
        this.pos.add(v);
    }

}

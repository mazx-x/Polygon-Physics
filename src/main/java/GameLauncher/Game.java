package GameLauncher;

import GameComponents.Player.Player;
import GameComponents.Polygon;
import GameComponents.RectDrawer;
import Inputs.KeyBoardInputHandler;
import Inputs.MouseInputHandler;
import Math.Physics.Collisions.SAT;
import Math.Vector2.Vector2;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

import static GameLauncher.GameConstants.*;

public class Game extends JPanel implements Runnable {


    private Graphics2D g;
    private boolean gameRunning = true;
    private Thread gameLoop;

    private KeyBoardInputHandler keyHandler;
    private MouseInputHandler mouseHandler;
    private RectDrawer rectDrawer;

    private boolean debug = false;
    private boolean debugVec = true;

    private ArrayList<Polygon> gameObjects;

    private JFrame gameFrame;

    private Player player;
    private Polygon boundaryRight;
    private Polygon boundaryLeft;
    private Polygon boundaryTop;
    private Polygon boundaryBottom;


    public Game(){
        initializeGame();

        setPreferredSize(new Dimension(GameConstants.WINDOW_WIDTH,GameConstants.WINDOW_HEIGHT));
        setBackground(Color.BLACK);

        gameFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        gameFrame.setResizable(false);
        gameFrame.add(this);
        gameFrame.pack();
        gameFrame.setLocationRelativeTo(null);
    }

    public void start(){

        addKeyListener(keyHandler);
        addMouseListener(mouseHandler);
        addMouseWheelListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
        setFocusable(true);
        requestFocus();

        gameFrame.setVisible(true);

        gameLoop = new Thread(this);
        gameLoop.start();
    }


    private void initializeGame(){

        //************************************************
        gameFrame = new JFrame();
        keyHandler = new KeyBoardInputHandler();
        mouseHandler = new MouseInputHandler();
        rectDrawer = new RectDrawer(mouseHandler, this);
        //************************************************

        gameObjects = new ArrayList<>();


        player = new Player(100,200,keyHandler,mouseHandler,this);
        player.isPlayer = true;
        gameObjects.add(player);

        int wallThickness = 10;

        // Top Wall
        boundaryTop = new Polygon(new Vector2[]{
                new Vector2(0, 0),
                new Vector2(GameConstants.WINDOW_WIDTH, 0),
                new Vector2(GameConstants.WINDOW_WIDTH, wallThickness),
                new Vector2(0, wallThickness)
        }, this);
        boundaryTop.isStatic = true;
        gameObjects.add(boundaryTop);

        // Bottom Wall
        boundaryBottom = new Polygon(new Vector2[]{
                new Vector2(0, GameConstants.WINDOW_HEIGHT - wallThickness),
                new Vector2(GameConstants.WINDOW_WIDTH, GameConstants.WINDOW_HEIGHT - wallThickness),
                new Vector2(GameConstants.WINDOW_WIDTH, GameConstants.WINDOW_HEIGHT),
                new Vector2(0, GameConstants.WINDOW_HEIGHT)
        }, this);
        boundaryBottom.isStatic = true;
        gameObjects.add(boundaryBottom);

        // Left Wall
        boundaryLeft = new Polygon(new Vector2[]{
                new Vector2(0, 0),
                new Vector2(wallThickness, 0),
                new Vector2(wallThickness, GameConstants.WINDOW_HEIGHT),
                new Vector2(0, GameConstants.WINDOW_HEIGHT)
        }, this);
        boundaryLeft.isStatic = true;
        gameObjects.add(boundaryLeft);

        // Right Wall
        boundaryRight = new Polygon(new Vector2[]{
                new Vector2(GameConstants.WINDOW_WIDTH - wallThickness, 0),
                new Vector2(GameConstants.WINDOW_WIDTH, 0),
                new Vector2(GameConstants.WINDOW_WIDTH, GameConstants.WINDOW_HEIGHT),
                new Vector2(GameConstants.WINDOW_WIDTH - wallThickness, GameConstants.WINDOW_HEIGHT)
        }, this);
        boundaryRight.isStatic = true;
        gameObjects.add(boundaryRight);

    }


    @Override
    public void run() {
        long lastLoopTime = System.nanoTime();

        while (gameRunning) {
            long now = System.nanoTime();
            long updateLength = now - lastLoopTime;
            lastLoopTime = now;
            double delta = updateLength / ((double)OPTIMAL_TIME);


            update(delta);


            repaint();

            // Control frame rate
            try {
                long gameTime = System.nanoTime() - now;
                long sleepTime = (OPTIMAL_TIME - gameTime) / 1000000;
                if (sleepTime > 0) {
                    Thread.sleep(sleepTime);
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
    private void update(double dt){
        try {
            rectDrawer.update();

            for (Polygon p : gameObjects) {
                p.update(dt);
            }

            // Handle all collisions
            for (int i = 0; i < gameObjects.size(); i++) {
                for (int j = i + 1; j < gameObjects.size(); j++) {
                    Polygon p1 = gameObjects.get(i);
                    Polygon p2 = gameObjects.get(j);

                    Vector2 mtv = SAT.getCollisionMtv(p1, p2);
                    if (mtv != null) {
                        if (p1.isStatic && !p2.isStatic) {
                            p2.move(mtv);
                            Vector2 normal = mtv.unit();
                            Vector2 relativeVelocity = p2.vel;
                            float dotProduct = relativeVelocity.dot(normal);
                            Vector2 reflection = normal.mul(2 * dotProduct);
                            p2.vel = relativeVelocity.sub(reflection);
                        } else if (!p1.isStatic && p2.isStatic) {
                            p1.move(mtv.mul(-1));
                            Vector2 normal = mtv.unit().mul(-1);
                            Vector2 relativeVelocity = p1.vel;
                            float dotProduct = relativeVelocity.dot(normal);
                            Vector2 reflection = normal.mul(2 * dotProduct);
                            p1.vel = relativeVelocity.sub(reflection);
                        } else if (!p1.isStatic && !p2.isStatic) {
                            p1.move(mtv.mul(-0.5f));
                            p2.move(mtv.mul(0.5f));

                            Vector2 normal = mtv.unit();
                            Vector2 relativeVelocity = p2.vel.sub(p1.vel);
                            float dotProduct = relativeVelocity.dot(normal);
                            Vector2 reflection = normal.mul(dotProduct);

                            p1.vel = p1.vel.add(reflection);
                            p2.vel = p2.vel.sub(reflection);
                        }
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Check the update loop!");
            e.printStackTrace();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        this.g = (Graphics2D) g;
        super.paintComponent(this.g);

        this.g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        this.g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        for (Polygon p : gameObjects) {
            p.draw(this.g);
        }

        rectDrawer.draw(this.g);
    }

    public void addPolygon(Polygon p) {
        gameObjects.add(p);
    }

    public boolean isDebug() {
        return debug;
    }

    public void setDebug(boolean debug) {
        this.debug = debug;
    }

    public boolean isDebugVec() {
        return debugVec;
    }

    public void setDebugVec(boolean debugVec) {
        this.debugVec = debugVec;
    }

    public ArrayList<Polygon> getGameObjects() {
        return gameObjects;
    }
}

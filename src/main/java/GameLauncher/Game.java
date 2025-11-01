package GameLauncher;

import GameComponents.AABB.AABB;
import GameComponents.Player.Player;
import GameComponents.Polygon;
import Inputs.KeyBoardInputHandler;
import Inputs.MouseInputHandler;
import Math.Matrix.Matrix;
import Math.Physics.Collisions.SAT;
import Math.Vector2.Vector2;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.ConcurrentModificationException;

import static GameLauncher.GameConstants.*;

public class Game extends JPanel implements Runnable {


    private Graphics2D g;
    private boolean gameRunning = true;
    private Thread gameLoop;

    private KeyBoardInputHandler keyHandler;
    private MouseInputHandler mouseHandler;

    private boolean debug = false;
    private boolean debugVec = true;

    private ArrayList<Polygon> gameObjects;

    private JFrame gameFrame;

    private Matrix test = new Matrix(new float[][]{{2,4},{3,5}});

    private Player player;
    private Polygon wall1;
    private Polygon wall2;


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
        //************************************************

        gameObjects = new ArrayList<>();

        player = new Player(100,200,keyHandler,mouseHandler,this);
        player.isPlayer = true;
        gameObjects.add(player);

        // Create a controllable polygon for testing SAT
        Polygon poly1 = new Polygon(new Vector2[]{
                new Vector2(100, 100),
                new Vector2(200, 150),
                new Vector2(150, 250),
                new Vector2(50, 200)
        }, keyHandler, this);
        gameObjects.add(poly1);

        // Create a static triangle
        Polygon poly2 = new Polygon(new Vector2[]{
                new Vector2(400, 300),
                new Vector2(500, 350),
                new Vector2(450, 450)
        }, keyHandler, this);
        gameObjects.add(poly2);


        // Add some AABB boxes
        gameObjects.add(new AABB(200, 200, 50, 50, keyHandler, this));
        gameObjects.add(new AABB(600, 500, 150, 40,keyHandler,this));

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
            for (Polygon p : gameObjects) {
                p.update(dt);
            }

            // 2. Handle all collisions
            for (int i = 0; i < gameObjects.size(); i++) {
                for (int j = i + 1; j < gameObjects.size(); j++) {
                    Polygon p1 = gameObjects.get(i);
                    Polygon p2 = gameObjects.get(j);

                    Vector2 mtv = SAT.getCollisionMtv(p1, p2);
                    if (mtv != null) {
                        // Simple resolution: move both objects apart
                        p1.move(mtv.mul(-0.5f));
                        p2.move(mtv.mul(0.5f));
                    }
                }
            }
        
        } catch (ConcurrentModificationException e) {
            System.err.println("ConcurrentModificationException Happened");
        } catch (Exception e) {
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


}

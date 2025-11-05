package GameComponents;

import GameLauncher.Game;
import Inputs.MouseInputHandler;
import Math.Vector2.Vector2;

import java.awt.*;

public class RectDrawer {
    private final MouseInputHandler mouseInputHandler;
    private final Game game;
    private Vector2 startPos;
    private boolean drawing = false;

    public RectDrawer(MouseInputHandler mouseInputHandler, Game game) {
        this.mouseInputHandler = mouseInputHandler;
        this.game = game;
    }

    public void update() {
        if (mouseInputHandler.isMousePressed()) {
            if (!drawing) { // First click
                startPos = new Vector2(mouseInputHandler.mx, mouseInputHandler.my);
                drawing = true;
            } else { // Second click
                Vector2 endPos = new Vector2(mouseInputHandler.mx, mouseInputHandler.my);
                Vector2[] vertices = {
                    startPos,
                    new Vector2(endPos.x, startPos.y),
                    endPos,
                    new Vector2(startPos.x, endPos.y)
                };
                game.addPolygon(new Polygon(vertices, game));
                drawing = false;
                startPos = null;
            }
            mouseInputHandler.resetMousePress(); // Reset after each processed click
        }
    }

    public void draw(Graphics2D g) {
        if (drawing && startPos != null) {
            g.setColor(Color.WHITE);
            int x = (int) Math.min(startPos.x, mouseInputHandler.mx);
            int y = (int) Math.min(startPos.y, mouseInputHandler.my);
            int width = (int) Math.abs(startPos.x - mouseInputHandler.mx);
            int height = (int) Math.abs(startPos.y - mouseInputHandler.my);
            g.drawRect(x, y, width, height);
        }
    }
}

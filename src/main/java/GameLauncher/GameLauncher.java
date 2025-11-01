package GameLauncher;

import javax.swing.*;

public class GameLauncher {
    static void main() {
        System.setProperty("sun.java2d.opengl", "true");
        SwingUtilities.invokeLater(() -> {
            Game game = new Game();
            game.start();
        });

    }
}

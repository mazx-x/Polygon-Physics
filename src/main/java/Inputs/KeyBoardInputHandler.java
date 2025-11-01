package Inputs;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KeyBoardInputHandler implements KeyListener {

    public boolean[] keyCodes;
    public int keyCode;

    public KeyBoardInputHandler(){
        keyCodes = new boolean[255];
    }


    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        keyCode = e.getKeyCode();
        // Simply set the array index corresponding to the key code to true
        // This works for W, A, S, D, and any other key you might want to check later
        keyCodes[keyCode] = true;
    }

    @Override
    public void keyReleased(KeyEvent e) {
        keyCode = e.getKeyCode();
        // Simply set the array index corresponding to the key code to false
        keyCodes[keyCode] = false;
    }

    public boolean isKeyDown(int keyCode){
        // Use a direct return statement for conciseness
        return keyCodes[keyCode];
    }
}

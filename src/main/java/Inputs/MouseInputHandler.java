package Inputs;

import java.awt.event.*;

public class MouseInputHandler implements MouseListener, MouseMotionListener, MouseWheelListener {

    public int mx = 0;
    public int my = 0;
    private boolean mousePressed = false;

    @Override
    public void mouseClicked(MouseEvent e) {

    }

    @Override
    public void mousePressed(MouseEvent e) {
        mousePressed = true;
    }

    @Override
    public void mouseReleased(MouseEvent e) {

    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }

    @Override
    public void mouseDragged(MouseEvent e) {
        mx = e.getX();
        my = e.getY();
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        mx = e.getX();
        my = e.getY();
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {

    }

    public boolean isMousePressed() {
        return mousePressed;
    }

    public void resetMousePress() {
        mousePressed = false;
    }
}

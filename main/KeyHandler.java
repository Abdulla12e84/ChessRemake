package main;

import uiPackage.UI_Manager;

import javax.swing.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KeyHandler implements KeyListener {

    public boolean upPressed, downPressed, leftPressed, rightPressed;
    public boolean checkDrawTime = false;

    private GamePanel gp;

    public KeyHandler() {

    }
    public KeyHandler(GamePanel gp) {
        this.gp = gp;
    }

    @Override
    public void keyTyped(KeyEvent e) {
        char letter = e.getKeyChar();
       // if (Character.isDigit(letter) || Character.isLetter(letter) || Character.isWhitespace(letter))
            gp.getUiManager().sendToFocused(letter);

    }

    @Override
    public void keyPressed(KeyEvent e) {

        int code = e.getKeyCode();

        if (this.gp.getUiManager().isFocused()) {
            if (code == KeyEvent.VK_ENTER)
                gp.getUiManager().onEnterPressed();
            else if (code == KeyEvent.VK_BACK_SPACE)
                gp.getUiManager().onBackspacePressed();
            else if (code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_LEFT)
                gp.getUiManager().onLeftRightArorwKeyPressed(code == KeyEvent.VK_RIGHT);

            return;
        }

        if (code == KeyEvent.VK_W) { // Moving forward
            upPressed = true;
        }
        if (code == KeyEvent.VK_S) { // Moving Backward
            downPressed = true;
        }
        if (code == KeyEvent.VK_A) { // Moving Sideways (left)
            leftPressed = true;
        }
        if (code == KeyEvent.VK_D) { // Moving Sideways (right)
            rightPressed = true;
        }


        // DEBUG
        if (code == KeyEvent.VK_T)
            checkDrawTime = !checkDrawTime;

    }

    @Override
    public void keyReleased(KeyEvent e) {
        // TODO Auto-generated method stub
        int code = e.getKeyCode();

        if (code == KeyEvent.VK_W) { // Stop oving forward
            upPressed = false;
        }
        if (code == KeyEvent.VK_S) { // Stop moving Backward
            downPressed = false;
        }
        if (code == KeyEvent.VK_A) { // Stop oving Sideways (left)
            leftPressed = false;
        }
        if (code == KeyEvent.VK_D) { // Stop oving Sidways (right)
            rightPressed = false;
        }
    }
}

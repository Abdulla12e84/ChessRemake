package main;

import javax.swing.*;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;

public class ComponentHandler implements ComponentListener {

    public GamePanel gp;
    public JFrame jf;

    public ComponentHandler(GamePanel gp) {
        this.gp = gp;


    }

    @Override
    public void componentResized(ComponentEvent e) {
        this.gp.onWindowResize();
    }

    @Override
    public void componentMoved(ComponentEvent e) {

    }

    @Override
    public void componentShown(ComponentEvent e) {

    }

    @Override
    public void componentHidden(ComponentEvent e) {

    }
}

package main;

import mathObjects.Vector2D;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;

public class MouseHandler extends MouseAdapter {

    GamePanel gp;
    Vector2D mousePos = new Vector2D();

    public MouseHandler(GamePanel gp) {
        this.gp = gp;
    }

    @Override
        public void mouseClicked(MouseEvent e) {
            super.mouseClicked(e);
            gp.getUiManager().mouseClicked(e);
        }

        @Override
        public void mousePressed(MouseEvent e) {
            super.mousePressed(e);
            gp.onMousePressed(e);
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            super.mouseReleased(e);
            new Thread(( ) -> {gp.onMouseReleased(e);}).start();

        }

        @Override
        public void mouseMoved(MouseEvent e) {
            super.mouseMoved(e);
            //System.out.println("moved");
            mousePos.setXY(e.getX(),e.getY());
        }

        @Override
        public void mouseDragged(MouseEvent e) {
            super.mouseDragged(e);
            mousePos.setXY(e.getX(),e.getY());
        }

        @Override
        public void mouseWheelMoved(MouseWheelEvent e) {
            super.mouseWheelMoved(e);
            this.gp.getUiManager().mouseWheelMoved(e.getPreciseWheelRotation());

        }

        public Vector2D getMousePos() {
            return mousePos;
        }
}

package main;

import javax.swing.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

public class Main {
    public static void main(String[] args) {
        JFrame window = new JFrame();
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(true);
        window.setTitle("Chess Remake");

        window.setIconImage(new ImageIcon("res/objects/WHITE/Pawn.png").getImage());

        GamePanel gamePanel = new GamePanel();
        window.add(gamePanel);
        gamePanel.componentHandler.jf = window;

        window.pack();

        window.setLocationRelativeTo(null);
        window.setVisible(true);
        window.addComponentListener(gamePanel.componentHandler);

        gamePanel.setUpGame();
        gamePanel.startGameThread();

        ScheduledExecutorService s = Executors.newScheduledThreadPool(1);
    }
}

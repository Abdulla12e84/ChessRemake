package main;


import chessClasses.ChessManager;
import chessClasses.Tile;
import mathObjects.Vector2D;
import uiPackage.UI_Manager;
import uiPackage.UiImageButton;
import uiPackage.UiObject;
import uiPackage.UiTextObject;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.io.File;

public class GamePanel extends JPanel implements Runnable {
    // SCREEN SETTINGS


    public int screenWidth = 500; //tileSize * maxScreenCol; // 768 pixels
    public int screenHeight = 500;//tileSize * maxScreenRow; // 576

    // FPS
    int FPS = 60;

    // SYSTEM
    KeyHandler keyH = new KeyHandler(this);
    public ChessManager chessM = new ChessManager(this);
    public ComponentHandler componentHandler = new ComponentHandler(this);

    Sound soundEffect = new Sound();


    public UI_Manager uiManager = new UI_Manager(this);
    Thread gameThread;


    public long runTime;
    // SetPlayer Default Position
    //int playerX = 100;
   // int playerY = 100;
    //int playerSpeed = 4;



    public MouseHandler mouseHandler = new MouseHandler(this);

    public GamePanel() {
        this.setPreferredSize(new Dimension(screenWidth,screenHeight));
        this.setBackground(Color.black);
        this.setDoubleBuffered(true);
        this.addKeyListener(keyH);
        this.setFocusable(true);
        this.addMouseListener(mouseHandler);
        this.addMouseMotionListener(mouseHandler);
        this.addMouseWheelListener(mouseHandler);
    }

    public void setUpGame() {

        uiManager.loadUiTextFile(new File("res/uiLayout/Chess.txt"));
        chessM.setup(uiManager.getRoot().getChild("Board").getChild("grid"));


        chessM.restart.addOnClickListener(() -> {
            chessM.setUpBoard();
            chessM.flipBoard();
            chessM.updateMaterialCount();
            chessM.gameOngoing = true;
            chessM.matchEnded.setVisible(false);
        });

        playSoundEffect(0);
        soundEffect.setVolume(0f);

    }

    public void startGameThread() {

        gameThread = new Thread(this);
        runTime = System.currentTimeMillis();
        gameThread.start();
    }

    // First Game Loop method
    @Override
    public void run() {
        double drawInterval = 1000000000/FPS;
        double nextDrawTime = System.nanoTime() + drawInterval;

        long lastTime = System.nanoTime();
        long currentTime;

        long timer = 0;
        int drawCount = 0;

        double deltaTime = 0;
        long clock = System.nanoTime();
        long now = 0;

        while (gameThread != null) {
            currentTime = System.nanoTime();
            timer += (currentTime - lastTime);
            lastTime = currentTime;
            //System.out.println("The Game Loop is running");

            // 1 UPDATE: update information such as character position
            now = System.nanoTime();
            deltaTime = (now - clock)/ 1_000_000_000.0;
            clock = now;
            update(deltaTime);
            // 2 DRAW : StartDraw the screen with the updated information
            repaint();

            drawCount++;



            try {
                double remainingTime = nextDrawTime - System.nanoTime();
                remainingTime /= 1000000;

                if (remainingTime < 0)
                    remainingTime = 0;

                Thread.sleep((long)remainingTime );

                nextDrawTime += drawInterval;
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }


    public void update(double deltaTime) {
        chessM.update();
        uiManager.mouseMoved(mouseHandler.getMousePos());
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D)g;

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        // DEBUG
        long drawStart = 0;
        if (this.keyH.checkDrawTime)
            drawStart = System.nanoTime();




        uiManager.startDraw(g2);

        if (this.keyH.checkDrawTime) {
            long drawEnd = System.nanoTime();
            System.out.println("Passed Time is : " + (double)((drawEnd - drawStart)/1_000_000.0));
        }

        g2.dispose();
    }

    public void playSoundEffect(int i) {
        soundEffect.setFile(i);
        soundEffect.play();
    }

    private int CursorHandIcon = 0;

    public void setCursorHandIcon(int CursorIcon) {
        CursorHandIcon = CursorIcon;
        this.setCursor(Cursor.getPredefinedCursor(CursorIcon));
    }

    public int getCursorHandIcon() {return CursorHandIcon;}

    public UI_Manager getUiManager() {return this.uiManager;}

    public int getScreenWidth() {return this.screenWidth;}
    public int getScreenHeight() {return this.screenHeight;}



    private Vector2D liveSize = new Vector2D(screenWidth,screenHeight);
    public void onWindowResize() {
        liveSize.setXY(this.getWidth(),this.getHeight());
        Vector2D copy = liveSize.copy();

        Task.delay(0.5f,() -> {
            if (liveSize.equals(copy)){
                screenWidth = this.getWidth();
                screenHeight = this.getHeight();
                uiManager.getRoot().setSize(screenWidth,screenHeight);
            }
        });
    }


    public void onMousePressed(MouseEvent e) {
        UiObject pressed = uiManager.getUiObjectBasedOnPosition(new Vector2D(e.getX(),e.getY()));
        if (pressed.getParent() == uiManager.getRoot().getChild("Board").getChild("grid"))
            if (pressed instanceof UiImageButton uiImageButton)
                chessM.onMousePressed(uiImageButton);

    }

    public void onMouseReleased(MouseEvent e) {
        Vector2D mousePos = new Vector2D(e.getX(),e.getY());
        mousePos.incrementX(-chessM.grid.getAbsolutePosition().getX());
        mousePos.incrementY(-chessM.grid.getAbsolutePosition().getY());

        int x= (int) (mousePos.getX() / (chessM.grid.getAbsoluteSize().getX() / 8.));
        int y= (int) (mousePos.getY() / (chessM.grid.getAbsoluteSize().getY() / 8.));


        if ( x >= 0 && x < 8 && y>= 0 && y < 8) {
            if (chessM.boardFlipped) {
                y = 7 - y;
                x = 7 - x;
            }
            chessM.onMouseReleased(chessM.board[y][x].button);
        }else
            chessM.onMouseReleased(null);



    }
}

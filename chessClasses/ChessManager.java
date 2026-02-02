package chessClasses;

import main.GamePanel;
import mathObjects.Node;
import mathObjects.NodeObject;
import uiPackage.*;

import javax.imageio.ImageIO;
import javax.management.QueryExp;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.security.PublicKey;
import java.util.*;

public class ChessManager {
    public Tile[][] board = new Tile[8][8];
    public GamePanel gp;

    public UiObject grid;

    public boolean gameOngoing= true;
    public int lastProgress;

    public Set<Piece> pieceSet = new HashSet<>(32);
    public Set<Piece> blackPieces = new HashSet<>(16);
    public Set<Piece> whitePieces = new HashSet<>(16);
    public int turn = 0;

    public ChessManager(GamePanel gp) {
        this.gp = gp;
    }

    public UiImageObject draggingPiece;
    public Tile draggedTile;

    public UiObject promotionBackground, matchEnded;
    public Pawn pawnPromoting;

    public UiTextObject whiteMaterial,blackMaterial, reason;
    public UiTextButton restart;
    public void setup(UiObject grid) {
        this.grid = grid;
        draggingPiece = new UiImageObject();
        draggingPiece.setTransparency(1f);
        draggingPiece.setSize(0.125,0.125);
        draggingPiece.shadowEnabled = true;
        draggingPiece.setAnchorPoint(0.5,0.5);
        draggingPiece.setParent(grid.getParent());

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8 ; j++) {
                board[i][j] = new Tile(this);
                board[i][j].x = j;
                board[i][j].y = i;
                board[i][j].button = new UiImageButton(gp.uiManager);

                board[i][j].button.setTransparency(1f);

                board[i][j].button.setSize(1./8,1./8);
                board[i][j].button.setPosition((1./8)*j , (1./8)*i);
                board[i][j].button.active = false;
                board[i][j].button.darkOverlayColor = new Color(0,0,0,0);
                board[i][j].button.shadowEnabled = true;
                board[i][j].button.name = ""+i + j;

                board[i][j].button.setParent(grid);

                board[i][j].blueIndicator = new UiImageObject();
                board[i][j].blueIndicator.setVisible(false);
                board[i][j].blueIndicator.setTransparency(1f);
                board[i][j].blueIndicator.setSize(1,1.);

                board[i][j].blueIndicator.setParent(board[i][j].button);
                board[i][j].blueIndicator.setImage("/objects/indicators/BlueIndicator.png");

                board[i][j].redIndicator = new UiImageObject();
                board[i][j].redIndicator.setVisible(false);
                board[i][j].redIndicator.setTransparency(1f);
                board[i][j].redIndicator.setSize(1,1.);

                board[i][j].redIndicator.setParent(board[i][j].button);
                board[i][j].redIndicator.setImage("/objects/indicators/RedIndicator.png");


            }
        }


        promotionBackground = gp.uiManager.getRoot().getChild("PromotionBackground");
        whiteMaterial = (UiTextObject) grid.getParent().getChild("WhiteMaterial");
        blackMaterial = (UiTextObject) grid.getParent().getChild("BlackMaterial");

        matchEnded = gp.uiManager.getRoot().getChild("MatchEnded");
        reason = (UiTextObject) matchEnded.getChild("Reason");
        restart = (UiTextButton) matchEnded.getChild("Restart");

        UiImageButton button;
        for (int i = 0; i < 4; i++) {
            button = new UiImageButton();

            if (i == 0) {
                button.name = "Queen";
            } else if (i == 1)
                button.name = "Rook";
            else if (i == 2)
                button.name = "Bishop";
            else
                button.name = "Knight";

            button.setTransparency(1f);
            button.setSize(0.833,0.238);
            button.setPosition(0.0833,0.238*i + 0.024);
            button.setParent(promotionBackground.getChild("PromotionPrompt"));

            button.addOnClickListener((clickedObject) -> {


                promotionBackground.setVisible(false);
                if (pawnPromoting == null) return;
                Piece newPiece ;

                if (clickedObject.name.equalsIgnoreCase("Queen"))
                    newPiece = new Queen(this);
                else if (clickedObject.name.equalsIgnoreCase("Rook"))
                    newPiece = new Rook(this);
                else if (clickedObject.name.equalsIgnoreCase("Bishop"))
                    newPiece = new Bishop(this);
                else
                    newPiece = new Knight(this);


                newPiece.setTeam(pawnPromoting.team);

                pieceSet.add(newPiece);

                if (newPiece.team == Team.WHITE)
                    whitePieces.add(newPiece);
                else
                    blackPieces.add(newPiece);

                newPiece.place(pawnPromoting.occupiedTile.x,pawnPromoting.occupiedTile.y);

                pawnPromoting = null;
                synchronized (this) {
                    this.notify();
                }

            });
        }


        setUpBoard();
    }


    public void setUpBoard() {
        Piece temp;
        Set<Piece> set;
        for (Piece piece : pieceSet) {
            piece.occupiedTile.occupy(null);
            piece.occupiedTile = null;
        }


        pieceSet.clear();
        blackPieces.clear();
        whitePieces.clear();
        whiteKing =null;
        blackKing = null;


        for (Team t : Team.values()) {
            if (t == Team.BLACK)
                set = blackPieces;
            else
                set = whitePieces;


            for (int i = 0; i < 8; i++) {
                temp = new Pawn(this);
                temp.setTeam(t);
                pieceSet.add(temp);
                temp.place(i, t.firstRow);
                set.add(temp);
            }
            temp = new Rook(this);
            temp.setTeam(t);
            pieceSet.add(temp);
            temp.place(0,t.secondRow);
            set.add(temp);


            temp = new Knight(this);
            temp.setTeam(t);
            pieceSet.add(temp);
            temp.place(1,t.secondRow);
            set.add(temp);

            temp = new Bishop(this);
            temp.setTeam(t);
            pieceSet.add(temp);
            temp.place(2,t.secondRow);
            set.add(temp);

            temp = new Queen(this);
            temp.setTeam(t);
            pieceSet.add(temp);
            temp.place(3,t.secondRow);
            set.add(temp);

            temp = new King(this);
            temp.setTeam(t);
            pieceSet.add(temp);
            temp.place(4,t.secondRow);
            set.add(temp);

            if (t == Team.WHITE)
                whiteKing = (King) temp;
            else
                blackKing = (King) temp;


            temp = new Bishop(this);
            temp.setTeam(t);
            pieceSet.add(temp);
            temp.place(5,t.secondRow);
            set.add(temp);

            temp = new Knight(this);
            temp.setTeam(t);
            pieceSet.add(temp);
            temp.place(6,t.secondRow);
            set.add(temp);

            temp = new Rook(this);
            temp.setTeam(t);
            pieceSet.add(temp);
            temp.place(7,t.secondRow);
            set.add(temp);

        }

        positions.clear();
        positions.put(encodePosition(),1);
        turn++;
        updateAllPieces();

    }

    private Tile getTileByButton(UiImageButton button){
        return board[Integer.parseInt(button.name.charAt(0)+"")][Integer.parseInt(button.name.charAt(1)+"")];
    }

    public Piece selectedPiece;

    public void onMousePressed(UiImageButton button){
        if (!button.active || !gameOngoing) return;

        draggedTile = getTileByButton(button);
        if ((draggedTile.getOccupyingPiece().team == Team.WHITE && turn % 2 == 1) || (draggedTile.getOccupyingPiece().team == Team.BLACK && turn % 2 == 0)) {

            // Successful Pressing

            if (selectedPiece != null)
                turnOffAllIndicators();


            draggingPiece.setImage(button.orgImage);
            draggingPiece.setShadowImage(button.orgImageShadow);
            draggingPiece.setVisible(true);
            draggingPiece.visible = true;
            draggedTile.hide();

            draggedTile.getOccupyingPiece().validMoves.forEach((Tile tile) -> {
                if (tile.isOccupied() || (draggedTile.getOccupyingPiece() instanceof Pawn && tile.x != draggedTile.x)) {
                    tile.redIndicator.setVisible(true);
                } else
                    tile.blueIndicator.setVisible(true);
            });

            if (selectedPiece == draggedTile.getOccupyingPiece()) {
                selectedPiece = null;
            } else
                selectedPiece = draggedTile.getOccupyingPiece();


        } else
            draggedTile = null;
    }

    public void onMouseReleased(UiImageButton button) {
        if (!gameOngoing) return;
        if (button == null) { // mouse landed on nothing
            if (draggedTile != null)
                draggedTile.show();
            System.out.println("this runs");
        } else {

            if (draggedTile == null && selectedPiece == null) return;
            else if (draggedTile == null) draggedTile = selectedPiece.occupiedTile;

            if (draggedTile == null) return;

            Tile current = getTileByButton(button);
            if (current ==  draggedTile) {
                draggedTile.show();
            } else {
                int oldX = draggedTile.getOccupyingPiece().occupiedTile.x;
                Piece temp = draggedTile.getOccupyingPiece();
                if (draggedTile.getOccupyingPiece().move(current)) { // MOVE SUCCESS

                    selectedPiece = null;

                    gp.playSoundEffect(0);

                    if (temp instanceof King king) {
                        if (Math.abs(king.occupiedTile.x - oldX) > 1) {
                            if (king.occupiedTile.x == 6)
                                board[king.occupiedTile.y][7].getOccupyingPiece().place(5,king.occupiedTile.y);
                            else if (king.occupiedTile.x == 2)
                                board[king.occupiedTile.y][0].getOccupyingPiece().place(3,king.occupiedTile.y);
                        }

                    }

                    if (temp instanceof Pawn) {
                        if (temp.occupiedTile.y == 0 || temp.occupiedTile.y == 7) {
                            pawnPromoting = (Pawn) temp;
                            startPromotionPrompt();

                            draggedTile = null;
                            draggingPiece.visible = false;
                            turnOffAllIndicators();



                            synchronized (this) {
                                try {
                                    this.wait();
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                    }

                    if (whiteKing.occupiedTile.isControlledByTeam(Team.BLACK)) {
                        whiteKing.occupiedTile.button.setShadowImage(whiteKing.dangerImage);
                    } else {
                        whiteKing.occupiedTile.button.setShadowImage(whiteKing.shadowImage);
                    }
                    if (blackKing.occupiedTile.isControlledByTeam(Team.WHITE)) {
                        blackKing.occupiedTile.button.setShadowImage(blackKing.dangerImage);
                    } else {
                        blackKing.occupiedTile.button.setShadowImage(blackKing.shadowImage);
                    }

                    if (enpassant != null)
                        if ((turn+1) - enpassantTurn >= 2) {
                            enpassant = null;
                            enpassantTurn = 0;
                        }


                    turnOffAllIndicators();

                    updateAllPieces();

                    checkGameStatus();

                    turn++;
                    flipBoard();
                    updateMaterialCount();
                }
                else
                    draggedTile.show();

            }
        }
        draggedTile = null;
        draggingPiece.visible = false;

        if (selectedPiece == null)
            turnOffAllIndicators();

        //turnOffAllIndicators();
    }

    public void update() {
        if (draggedTile != null) {
            int x = (int) (gp.mouseHandler.getMousePos().getX() - draggingPiece.getParent().getAbsolutePosition().getX());
            int y = (int)(gp.mouseHandler.getMousePos().getY() - draggingPiece.getParent().getAbsolutePosition().getY());
            draggingPiece.setPosition(x,y);
        }
    }

    public void updateAllPieces() {

        if (turn % 2 == 0) {
            whitePieces.forEach(Piece::update);

            blackPieces.forEach((Piece piece) -> {
                if (!(piece instanceof King))
                    piece.update();

            });

            blackKing.update();
        }
        else if (turn % 2 == 1) {
            blackPieces.forEach(Piece::update);

            whitePieces.forEach((Piece piece) -> {
                if (!(piece instanceof King))
                    piece.update();

            });

            whiteKing.update();
        }



    }

    public Pawn enpassant;
    public int enpassantTurn;


    public King blackKing, whiteKing;


    public void turnOffAllIndicators() {

        for (int i = 0; i < 8; i++)
            for (int j =0 ; j< 8; j++) {
                board[i][j].blueIndicator.setVisible(false);
                board[i][j].redIndicator.setVisible(false);
            }

    }

    public boolean boardFlipped = false;
    public void flipBoard() {
        double yPos, xPos;
        boardFlipped = (this.turn % 2 == 0);
        for (int i = 0; i < 8; i++) {
            yPos = boardFlipped ? (1 - ((1./8)*(i+1))) : (1./8*i);
            for (int j = 0; j < 8 ; j++) {
                xPos = boardFlipped ? (1 - ((1./8)*(j+1))) : (1./8*j);

                board[i][j].button.setPosition(xPos , yPos);

            }
        }

        whiteMaterial.setPosition(boardFlipped ?0. : 0.9, boardFlipped?0:0.9);
        blackMaterial.setPosition(boardFlipped ?0.9 : 0, boardFlipped?0.9:0);
    }


    public HashMap<String, Integer> positions = new HashMap<>();

    public void checkGameStatus() {


        // is white checkmated?
        boolean haveMoves = false;

        Iterator<Piece> iter = whitePieces.iterator();
        while (iter.hasNext())
            if (!iter.next().validMoves.isEmpty()){
                haveMoves = true;
                break;
            }


        if (!haveMoves){
            if (whiteKing.occupiedTile.isControlledByTeam(Team.BLACK))
                endGame("Black wins");
            else
                endGame("Stalemate");


            gameOngoing = false;
            return;
        }

        // is black checkmated?
        haveMoves = false;
        iter = blackPieces.iterator();
        while (iter.hasNext())
            if (!iter.next().validMoves.isEmpty()){
                haveMoves = true;
                break;
            }

        if (!haveMoves){
            if (blackKing.occupiedTile.isControlledByTeam(Team.BLACK))
                endGame("White wins");
            else
                endGame("Stalemate");


            return;
        } else

        // Have 50 turns based since last time a pawn moved / a piece captured?
        if (turn - lastProgress > 50) {

            endGame("Draw - 50 move rule ");

            return;
        }

        //

        // InsufficientMaterial Draw
        if (pieceSet.size() < 5) {
            // if two pieces are left (two kings)
            if (pieceSet.size() == 2) {
                endGame("Draw - Insufficient Material");
                return;
            }

            // checking white pieces
            boolean sufficientMaterial = true;
            int goodPieces=0,knights=0,bishops=0;

            iter = whitePieces.iterator();
            Piece temp;
            while (iter.hasNext()) {
                temp = iter.next();
                if (temp instanceof King) continue;

                if (temp instanceof Knight)
                    knights++;
                if (temp instanceof Bishop)
                    bishops++;
                else
                    goodPieces++;
            }

            if (goodPieces == 0 && knights + bishops == 2 && knights == 2)
                sufficientMaterial = false;


            if (!sufficientMaterial) {

                sufficientMaterial = true;
                goodPieces=0;knights=0;bishops=0;

                iter = blackPieces.iterator();


                while (iter.hasNext()) {
                    temp = iter.next();
                    if (temp instanceof King) continue;

                    if (temp instanceof Knight)
                        knights++;
                    if (temp instanceof Bishop)
                        bishops++;
                    else
                        goodPieces++;
                }

                if (goodPieces == 0 && knights + bishops == 2 && knights == 2)
                    sufficientMaterial = false;

            }

            if (!sufficientMaterial) {
                endGame("Draw - Insufficient Material");
                return;
            }


        }



        String line = encodePosition();
        if (positions.containsKey(line)) {
            positions.put(line,positions.get(line) + 1);
            if (positions.get(line) >= 3) {
                // DRAW - THREEFOLD REPETITION
                endGame("Draw - Repetition");
                return;
            }

        } else
            positions.put(line,1);



    }

    public void endGame(String result) {
        reason.setText(result);
        matchEnded.setVisible(true);
        gameOngoing = false;
    }

    public String encodePosition() {
        String line="";
        // ENCODE POSITION



        for (int i = 0; i <8 ; i++) {
            for (int j = 0; j < 8 ; j++ ) {
                if (board[i][j].getOccupyingPiece() == null)
                    line += "0";
                else if (board[i][j].getOccupyingPiece() instanceof Pawn)
                    line += "P";
                else if (board[i][j].getOccupyingPiece() instanceof Knight)
                    line += "K";
                else if (board[i][j].getOccupyingPiece() instanceof Bishop)
                    line += "B";
                else if (board[i][j].getOccupyingPiece() instanceof Rook)
                    line += "R";
                else if (board[i][j].getOccupyingPiece() instanceof King)
                    line += "K";
                else if (board[i][j].getOccupyingPiece() instanceof Queen)
                    line += "Q";
            }
        }

        // ENCODE SIDE TO MOVE
        line += (turn+1) %2;

        // ENCODE CASTLING RIGHTS
        boolean castlingRights;

        for (Team t : Team.values()) {
            castlingRights = false;

            if (board[t.secondRow][0].getOccupyingPiece() instanceof Rook rook1) {
                if (!rook1.hasMoved && board[t.secondRow][7].getOccupyingPiece() instanceof Rook rook2)
                    if (!rook2.hasMoved && board[t.secondRow][4].getOccupyingPiece() instanceof King king)
                        if (!king.hasMoved)
                            castlingRights = true;
            }


            if (castlingRights)
                line += "t";
            else
                line += "f";
        }


        // ENCODE EN PASSANT
        if (enpassant != null)
            if (enpassant.team == Team.WHITE)
                line += "5" + enpassant.occupiedTile.x;
            else
                line += "2" + enpassant.occupiedTile.x;



        return line;
    }

    public void startPromotionPrompt() {
        promotionBackground.setVisible(true);
        promotionBackground.getChild("PromotionPrompt").setPosition(0.09 + (pawnPromoting.team == Team.WHITE ? pawnPromoting.occupiedTile.x * 0.1: (7-pawnPromoting.occupiedTile.x) * 0.1),0.09);
        UiImageButton button;
        BufferedImage image1 = new BufferedImage(1,1,BufferedImage.TYPE_INT_ARGB), image2 = image1;
        for (Node<NodeObject> node : promotionBackground.getChild("PromotionPrompt").getChildren()) {
            button = (UiImageButton) node.value;
            try {
                image1 = ImageIO.read(getClass().getResourceAsStream("/objects/" + pawnPromoting.team.toString() + "/" + button.name +".png"));
                image2 = ImageIO.read(getClass().getResourceAsStream("/objects/shadows/" + button.name +".png"));
            } catch (Exception e ) {
                e.printStackTrace();
            }

            button.setImage(image1,image2);

        }

    }

    public void updateMaterialCount() {
        int whiteCount =0,blackCount=0;


        for (Piece temp : whitePieces) {
            if (temp instanceof Pawn)
                whiteCount++;
            else if (temp instanceof Rook)
                whiteCount += 5;
            else if (temp instanceof Knight || temp instanceof Bishop)
                whiteCount += 3;
            else if (temp instanceof Queen)
                whiteCount += 9;

        }
        for (Piece temp : blackPieces) {
            if (temp instanceof Pawn)
                blackCount++;
            else if (temp instanceof Rook)
                blackCount += 5;
            else if (temp instanceof Knight || temp instanceof Bishop)
                blackCount += 3;
            else if (temp instanceof Queen)
                blackCount += 9;

        }

        whiteMaterial.setText((whiteCount-blackCount)+"");
        blackMaterial.setText((blackCount-whiteCount)+"");
    }


}

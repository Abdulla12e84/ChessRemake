package chessClasses;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

public abstract class Piece {
    protected Team team;
    public BufferedImage image;
    public BufferedImage shadowImage;
    public ChessManager chessM;
    public Tile occupiedTile;
    public Set<Tile> validMoves = new HashSet<>();

    public Piece(ChessManager chessM) {
        this.chessM = chessM;

    }

    public abstract void setTeam(Team t);

    public boolean isValidMove(Tile tile) {
        return validMoves.contains(tile);
    }



    public void loadImage(String type) {
        try {
            image = ImageIO.read(getClass().getResourceAsStream("/objects/" + team.toString() + "/" + type +".png"));
            shadowImage = ImageIO.read(getClass().getResourceAsStream("/objects/shadows/" + type +".png"));
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public void place(int x , int y) {
        if (occupiedTile != null)
            occupiedTile.occupy(null);

        occupiedTile = chessM.board[y][x];
        occupiedTile.occupy(this);


    }

    public boolean move(Tile tile) {

        if (this.isValidMove(tile)) {

            if (this.occupiedTile != null) {

                this.occupiedTile.occupy(null);
            } else {
                System.out.println("it is null");
            }

            if (tile.isOccupied())
                capture(tile.getOccupyingPiece());

            tile.occupy(this);
            occupiedTile = tile;

            if (this instanceof Pawn)
                chessM.lastProgress = chessM.turn;

            return true;
        }
        return false;


    }

    public void capture(Piece piece) {
        piece.occupiedTile.occupy(null);

        piece.occupiedTile = null;
        chessM.pieceSet.remove(piece);
        if (piece.team == Team.WHITE)
            chessM.whitePieces.remove(piece);
        else
            chessM.blackPieces.remove(piece);

        chessM.lastProgress = chessM.turn;
    }

    public void update() {
        validMoves.clear();
        calculateValidMoves();
        filterDangerMoves();
    }

    public abstract void calculateValidMoves();


    protected static boolean isWithinBounds(int x, int y) {
        return isWithinBounds(x) && isWithinBounds(y);
    }

    protected static boolean isWithinBounds(int x) {
        return  x >= 0 && x <8;
    }

    protected boolean isFreeTile(int y , int x) {
        // Free tile is checking if y x is withing borders, and if tile isn't owned by opposite team


        if (isWithinBounds(x, y))
            if (!chessM.board[y][x].isOccupied())
                return true;
            else if (chessM.board[y][x].getOccupyingPiece().team != this.team)
                return true;
        return false;
    }

    protected void filterDangerMoves() {
        // Get relative King
        King king;
        if (team == Team.WHITE)
            king = chessM.whiteKing;
        else
            king = chessM.blackKing;


        // temporary simulate moves

        validMoves.removeIf((tile) -> {
            Tile org;
            Piece temp;
            boolean result = false;

            org = this.occupiedTile;
            temp = tile.getOccupyingPiece();

            tile.setOccupyingPiece(this);
            org.setOccupyingPiece(null);
            this.occupiedTile = tile;

            // Check if it makes king in danger

            if (king.occupiedTile.isControlledByTeam(team == Team.WHITE ? Team.BLACK : Team.WHITE))
                result = true;


            // end simulation

            this.occupiedTile = org;
            tile.setOccupyingPiece( temp);
            org.setOccupyingPiece(this);
            this.occupiedTile = org;
            return result;
        });


    }


    public Team getOpponentTeam() {
        return this.team == Team.WHITE ? Team.BLACK : Team.WHITE;
    }

}

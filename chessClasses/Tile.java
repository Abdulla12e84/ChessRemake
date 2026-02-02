package chessClasses;

import uiPackage.UiImageButton;
import uiPackage.UiImageObject;
import uiPackage.UiObject;

import javax.management.QueryExp;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Queue;
import java.util.Set;

public class Tile {
    private ChessManager chessM;
    public UiImageButton button;
    public UiImageObject blueIndicator;
    public UiImageObject redIndicator;
    private Piece occupyingPiece;
    public int x,y;

    public Tile(ChessManager chessM) {
        this.chessM = chessM;
    }


    public void occupy(Piece piece) {
        if (piece == null ) {
            button.active = false;
            hide();
            occupyingPiece = null;
        } else {

            if (occupyingPiece != null) {
                occupyingPiece.occupiedTile = null;
            }

            setOccupyingPiece(piece);

            show();
            button.active = true;
        }
    }

    public void setOccupyingPiece(Piece piece) {
        occupyingPiece = piece;
        button.active = occupyingPiece != null;
    }

    public Piece getOccupyingPiece() {return occupyingPiece;}

    public boolean isOccupied() {
        return occupyingPiece != null;
    }

    public void hide() {
        this.button.removeImage();
    }

    public void show() {
        if (occupyingPiece == null) return;


        if (occupyingPiece instanceof King && chessM.blackKing != null && chessM.whiteKing != null && this.isControlledByTeam(occupyingPiece.team == Team.WHITE ? Team.BLACK : Team.WHITE)) {
            this.button.setImage(occupyingPiece.image,((King) occupyingPiece).dangerImage);
        } else
            this.button.setImage(occupyingPiece.image,occupyingPiece.shadowImage);

    }

    public boolean isControlledByTeam(Team team) {


        for (int[] possibleKnightPositions : Knight.possibleTiles)
            if (Piece.isWithinBounds(y+possibleKnightPositions[0],x+possibleKnightPositions[1]))
                if (chessM.board[y+possibleKnightPositions[0]][x+possibleKnightPositions[1]].isOccupied())
                    if (chessM.board[y+possibleKnightPositions[0]][x+possibleKnightPositions[1]].getOccupyingPiece().team == team)
                        if (chessM.board[y+possibleKnightPositions[0]][x+possibleKnightPositions[1]].getOccupyingPiece() instanceof Knight)
                            return true;

        int X,Y;
        Piece temp;
        for (int[] ray : Rook.possibleMoves) {
            Y = this.y + ray[0];
            X = this.x + ray[1];
            while (Piece.isWithinBounds(X,Y)) {
                if (chessM.board[Y][X].isOccupied()) {
                    temp = chessM.board[Y][X].getOccupyingPiece();
                    if (temp.team == team && (temp instanceof Rook || temp instanceof Queen))
                        return true;
                    break;
                }

                Y += ray[0];
                X += ray[1];
            }
        }
        for (int[] ray : Bishop.possibleMoves) {
            Y = this.y + ray[0];
            X = this.x + ray[1];
            while (Piece.isWithinBounds(X,Y)) {
                if (chessM.board[Y][X].isOccupied()) {
                    temp = chessM.board[Y][X].getOccupyingPiece();
                    if (temp.team == team && (temp instanceof Bishop || temp instanceof Queen))
                        return true;
                    break;
                }

                Y += ray[0];
                X += ray[1];
            }
        }


        int addition = 0;
        if (team == Team.BLACK) {
            if (Math.abs(x - chessM.blackKing.occupiedTile.x) < 2 && Math.abs(y - chessM.blackKing.occupiedTile.y) < 2)
                return true;
            addition--;
        }
        else if (team == Team.WHITE) {
            if (Math.abs(x - chessM.whiteKing.occupiedTile.x) < 2 && Math.abs(y - chessM.whiteKing.occupiedTile.y) < 2)
                return true;
            addition++;
        }



        // PAWN CHECKS
        if (Piece.isWithinBounds(x-1,y + addition))
            if (chessM.board[y+addition][x-1].getOccupyingPiece() instanceof Pawn)
                if (chessM.board[y+addition][x-1].getOccupyingPiece().team == team)
                    return true;

        if (Piece.isWithinBounds(x+1,y + addition))
            if (chessM.board[y+addition][x+1].getOccupyingPiece() instanceof Pawn)
                if (chessM.board[y+addition][x+1].getOccupyingPiece().team == team)
                    return true;


        return false;
    }


}

package chessClasses;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

public class King extends Piece{
    public BufferedImage dangerImage;



    boolean hasMoved = false;

    public King(ChessManager chessM) {
        super(chessM);
    }
    private final int[][] surroundingTiles = {{-1,-1},{-1,0},{-1,1},{0,-1},{0,1},{1,-1},{1,0},{1,1}};

    @Override
    public void calculateValidMoves() {

        for (int i = 0 ; i < surroundingTiles.length; i++) {
            if (isFreeTile(occupiedTile.y + surroundingTiles[i][0], occupiedTile.x + surroundingTiles[i][1])) {
                if (!chessM.board[occupiedTile.y + surroundingTiles[i][0]][occupiedTile.x + surroundingTiles[i][1]].isControlledByTeam(this.team == Team.WHITE ? Team.BLACK : Team.WHITE)) {
                    validMoves.add(chessM.board[occupiedTile.y + surroundingTiles[i][0]][occupiedTile.x + surroundingTiles[i][1]]);
                }
            }

        }

        if (!this.hasMoved) {

            Piece piece;
            piece = chessM.board[occupiedTile.y][7].getOccupyingPiece();

            if (piece instanceof Rook rook && !rook.hasMoved) {
                if (!this.occupiedTile.isControlledByTeam(getOpponentTeam()) &&
                        !chessM.board[occupiedTile.y][5].isOccupied() &&
                        !chessM.board[occupiedTile.y][6].isOccupied() &&
                        !chessM.board[occupiedTile.y][5].isControlledByTeam(getOpponentTeam()) &&
                        !chessM.board[occupiedTile.y][6].isControlledByTeam(getOpponentTeam())) {
                    // Castling Possible For white

                    validMoves.add(chessM.board[occupiedTile.y][6]);

                }
            }

            piece = chessM.board[occupiedTile.y][0].getOccupyingPiece();

            if (piece instanceof Rook rook && !rook.hasMoved) {
                if (!this.occupiedTile.isControlledByTeam(getOpponentTeam()) &&
                        !chessM.board[occupiedTile.y][3].isOccupied() &&
                        !chessM.board[occupiedTile.y][2].isOccupied() &&
                        !chessM.board[occupiedTile.y][1].isOccupied() &&
                        !chessM.board[occupiedTile.y][3].isControlledByTeam(getOpponentTeam()) &&
                        !chessM.board[occupiedTile.y][2].isControlledByTeam(getOpponentTeam())) {


                    // Long Castling Possible For white

                    validMoves.add(chessM.board[occupiedTile.y][2]);

                }
            }



        }


    }

    @Override
    public boolean move(Tile tile) {
        boolean result = super.move(tile);
        if (result)
            hasMoved = true;

        return result;
    }

    @Override
    public void setTeam(Team t) {
        this.team = t;
        loadImage("King");
    }

    @Override
    public void loadImage(String name) {
        super.loadImage(name);
        try {
            dangerImage = ImageIO.read(getClass().getResourceAsStream("/objects/indicators/Danger.png"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

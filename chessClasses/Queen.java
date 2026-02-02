package chessClasses;

public class Queen extends Piece{

    public Queen(ChessManager chessM) {
        super(chessM);
    }

    @Override
    public void calculateValidMoves() {

        int x,y;
        for (int[] ray : Rook.possibleMoves) {
            y = occupiedTile.y + ray[0];
            x = occupiedTile.x + ray[1];
            while (isFreeTile(y,x)) {
                validMoves.add(chessM.board[y][x]);

                if (chessM.board[y][x].isOccupied())
                    break;

                y += ray[0];
                x += ray[1];
            }
        }

        for (int[] ray : Bishop.possibleMoves) {
            y = occupiedTile.y + ray[0];
            x = occupiedTile.x + ray[1];
            while (isFreeTile(y,x)) {
                validMoves.add(chessM.board[y][x]);

                if (chessM.board[y][x].isOccupied())
                    break;

                y += ray[0];
                x += ray[1];
            }
        }
    }

    @Override
    public void setTeam(Team t) {
        this.team = t;
        loadImage("Queen");
    }
}

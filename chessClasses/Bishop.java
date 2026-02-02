package chessClasses;

public class Bishop extends Piece {


    public Bishop(ChessManager chessM) {
        super(chessM);
    }

    public static final int[][] possibleMoves = {{1,1},{-1,-1},{1,-1},{-1,1}};

    @Override
    public void calculateValidMoves() {

        int x,y;
        for (int[] ray : possibleMoves) {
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
        loadImage("Bishop");
    }
}

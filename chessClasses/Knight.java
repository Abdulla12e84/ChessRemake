package chessClasses;

public class Knight extends Piece {

    public Knight(ChessManager chessM) {
        super(chessM);
    }
    public static final int[][] possibleTiles = {
            {-1,2},
            {1,2},
            {2,-1},
            {2,1},
            {1,-2},
            {-1,-2},
            {-2,-1},
            {-2,1}
    };

    @Override
    public void calculateValidMoves() {

        for (int[] jumps : possibleTiles)
            if (isFreeTile(occupiedTile.y+jumps[0],occupiedTile.x+jumps[1]))
                validMoves.add(chessM.board[occupiedTile.y+jumps[0]][occupiedTile.x+jumps[1]]);



    }

    @Override
    public void setTeam(Team t) {
        this.team = t;
        loadImage("Knight");
    }
}

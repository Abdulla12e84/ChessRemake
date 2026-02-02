package chessClasses;

public class Rook extends Piece{
    boolean hasMoved = false;

    public static final int[][] possibleMoves = {{1,0},{-1,0},{0,-1},{0,1}};

    public Rook(ChessManager chessM) {
        super(chessM);
    }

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
    public boolean move(Tile tile) {
        boolean result = super.move(tile);
        if (result)
            hasMoved = true;

        return result;
    }

    @Override
    public void setTeam(Team t) {
        this.team = t;
        loadImage("Rook");
    }
}

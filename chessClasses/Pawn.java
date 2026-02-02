package chessClasses;

public class Pawn extends Piece {
    public boolean hasMoved = false;

    public Pawn(ChessManager chessM) {
        super(chessM);

        update();
    }

    @Override
    public void calculateValidMoves() {

        if (occupiedTile == null) return;

        int addition=0;

        if (team == Team.WHITE) {
            addition = -1;
        } else if(team == Team.BLACK) {
            addition = 1;
        }

        try {
            if (isWithinBounds(occupiedTile.y+ addition,occupiedTile.x))
                if (!chessM.board[occupiedTile.y+ addition][occupiedTile.x].isOccupied()) {
                    validMoves.add(chessM.board[occupiedTile.y + addition][occupiedTile.x]);


                    if (!hasMoved && !chessM.board[occupiedTile.y+ addition+addition][occupiedTile.x].isOccupied())
                        validMoves.add(chessM.board[occupiedTile.y + (addition*2)][occupiedTile.x]);
                }

            if (isWithinBounds(occupiedTile.y+ addition, occupiedTile.x-1))
                if (chessM.board[occupiedTile.y+ addition][occupiedTile.x-1].isOccupied())
                    if (chessM.board[occupiedTile.y+ addition][occupiedTile.x-1].getOccupyingPiece().team != this.team)
                        validMoves.add(chessM.board[occupiedTile.y + addition][occupiedTile.x-1]);

            if (isWithinBounds(occupiedTile.y+ addition,occupiedTile.x+1))
                if (chessM.board[occupiedTile.y+ addition][occupiedTile.x+1].isOccupied())
                    if (chessM.board[occupiedTile.y+ addition][occupiedTile.x+1].getOccupyingPiece().team != this.team)
                        validMoves.add(chessM.board[occupiedTile.y + addition][occupiedTile.x+1]);


            if (chessM.enpassant != null && chessM.enpassant.occupiedTile != null && chessM.enpassant.team != this.team)
                if ((this.occupiedTile.y == 3 && team == Team.WHITE) || (occupiedTile.y == 4 && team == Team.BLACK)) {
                    if (chessM.enpassant.occupiedTile.x == this.occupiedTile.x - 1)
                        validMoves.add(chessM.board[occupiedTile.y + addition][occupiedTile.x-1]);

                    if (chessM.enpassant.occupiedTile.x == this.occupiedTile.x + 1)
                        validMoves.add(chessM.board[occupiedTile.y + addition][occupiedTile.x+1]);
                }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println(team.toString()+" debugging = "+ occupiedTile.x + " " +  occupiedTile.y);
        }

    }

    @Override
    public boolean move(Tile tile) {
        int oldY =  this.occupiedTile.y;
        int oldX = this.occupiedTile.x;
        boolean result = super.move(tile);
        if (result) {
            hasMoved = true;

            if (Math.abs(oldY - tile.y) == 2){
                chessM.enpassant = this;
                chessM.enpassantTurn = chessM.turn;
            }

            if (chessM.enpassant != null)
                if (team == Team.WHITE){
                    if (oldX != occupiedTile.x && chessM.board[occupiedTile.y+1][occupiedTile.x].getOccupyingPiece() == chessM.enpassant)
                        capture(chessM.enpassant);
                } else if (team == Team.BLACK)
                        if (oldX != occupiedTile.x && chessM.board[occupiedTile.y-1][occupiedTile.x].getOccupyingPiece() == chessM.enpassant)
                            capture(chessM.enpassant);


        }

        return result;
    }

    @Override
    public void setTeam(Team t) {
        this.team = t;
        loadImage("Pawn");
    }

}

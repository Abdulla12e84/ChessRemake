package chessClasses;

public enum Team {
    WHITE(6,7),
    BLACK(1,0);

    final int firstRow, secondRow;

    Team(int x , int y) {
        firstRow = x;
        secondRow = y;
    }
}

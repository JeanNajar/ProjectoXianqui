package xingqiuprojectoprogra;
import java.util.List;

public interface Pieza {

    List<int[]> getMoves(String[][] board, int row, int col, boolean isRed);

    String getSimbolo(boolean isRed);

    default boolean isFriendly(String[][] board, int r, int c, boolean isRed) {
        String p = board[r][c];
        return p != null && (isRed == p.startsWith("R"));
    }
}
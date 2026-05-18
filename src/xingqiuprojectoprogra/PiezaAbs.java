package xingqiuprojectoprogra;

import java.util.List;

public abstract class PiezaAbs implements Pieza {

    public abstract List<int[]> getMoves(String[][] board, int row, int col, boolean isRed);

    public abstract String getSimbolo(boolean isRed);

    @Override
    public final boolean isFriendly(String[][] board, int r, int c, boolean isRed) {
        String p = board[r][c];
        return p != null && (isRed == p.startsWith("R"));
    }
}

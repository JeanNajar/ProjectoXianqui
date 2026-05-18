package xingqiuprojectoprogra;

import java.util.List;

public class PiezaPalacio extends PiezaAbs {

    protected final int getMinFila(boolean isRed) {
        return isRed ? 7 : 0;
    }

    protected final int getMaxFila(boolean isRed) {
        return isRed ? 9 : 2;
    }

    protected final boolean dentroDelPalacio(int fila, int col, boolean isRed) {
        return fila >= getMinFila(isRed) && fila <= getMaxFila(isRed)
                && col >= 3 && col <= 5;
    }

    @Override
    public List<int[]> getMoves(String[][] board, int row, int col, boolean isRed) {
        return new java.util.ArrayList<>();
    }

    @Override
    public String getSimbolo(boolean isRed) {
        return "";
    }
}

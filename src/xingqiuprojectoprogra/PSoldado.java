package xingqiuprojectoprogra;
import java.util.ArrayList;
import java.util.List;

public class PSoldado extends PiezaAbs {

    @Override
    public List<int[]> getMoves(String[][] board, int row, int col, boolean isRed) {
        List<int[]> moves = new ArrayList<>();

        int avance = isRed ? -1 : 1;

        boolean cruzoPuente = isRed ? (row <= 4) : (row >= 5);

        int nr = row + avance;
        if (nr >= 0 && nr <= 9) {
            if (!isFriendly(board, nr, col, isRed)) {
                moves.add(new int[]{nr, col});
            }
        }

        if (cruzoPuente) {

            int ncIzq = col - 1;
            if (ncIzq >= 0 && !isFriendly(board, row, ncIzq, isRed)) {
                moves.add(new int[]{row, ncIzq});
            }

            int ncDer = col + 1;
            if (ncDer <= 8 && !isFriendly(board, row, ncDer, isRed)) {
                moves.add(new int[]{row, ncDer});
            }
        }

        return moves;
    }

    @Override
    public String getSimbolo(boolean isRed) {
        return isRed ? "兵" : "卒";
    }
}
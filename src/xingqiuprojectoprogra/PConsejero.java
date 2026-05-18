package xingqiuprojectoprogra;
import java.util.ArrayList;
import java.util.List;

public class PConsejero extends PiezaPalacio {

    @Override
    public List<int[]> getMoves(String[][] board, int row, int col, boolean isRed) {
        List<int[]> moves = new ArrayList<>();

        int minRow = isRed ? 7 : 0;
        int maxRow = isRed ? 9 : 2;

        int[][] dirs = { {1, 1}, {1, -1}, {-1, 1}, {-1, -1} };

        for (int[] d : dirs) {
            int nr = row + d[0];
            int nc = col + d[1];

            if (nr < minRow || nr > maxRow) continue;
            if (nc < 3 || nc > 5) continue;

            if (isFriendly(board, nr, nc, isRed)) continue;

            moves.add(new int[]{nr, nc});
        }

        return moves;
    }

    @Override
    public String getSimbolo(boolean isRed) {
        return isRed ? "仕" : "士";
    }
}
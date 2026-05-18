package xingqiuprojectoprogra;
import java.util.ArrayList;
import java.util.List;

public class PElefante implements Pieza {

    @Override
    public List<int[]> getMoves(String[][] board, int row, int col, boolean isRed) {
        List<int[]> moves = new ArrayList<>();

        int[][] patrones = {
            { 2,  2,  1,  1},   
            { 2, -2,  1, -1},   
            {-2,  2, -1,  1},   
            {-2, -2, -1, -1}    
        };

        for (int[] p : patrones) {
            int nr = row + p[0];   
            int nc = col + p[1];   
            int er = row + p[2];   
            int ec = col + p[3];   

            if (nr < 0 || nr > 9 || nc < 0 || nc > 8) continue;

            if (isRed  && nr < 5) continue;   
            if (!isRed && nr > 4) continue;   

            if (board[er][ec] != null) continue;

            if (isFriendly(board, nr, nc, isRed)) continue;

            moves.add(new int[]{nr, nc});
        }

        return moves;
    }

    @Override
    public String getSimbolo(boolean isRed) {
        return isRed ? "相" : "象";
    }
}
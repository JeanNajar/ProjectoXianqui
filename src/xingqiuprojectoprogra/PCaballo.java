package xingqiuprojectoprogra;
import java.util.ArrayList;
import java.util.List;

public class PCaballo implements Pieza {

    @Override
    public List<int[]> getMoves(String[][] board, int row, int col, boolean isRed) {
        List<int[]> moves = new ArrayList<>();

        int[][] patrones = {
            {-1,  0,  -2, -1},   
            {-1,  0,  -2,  1},   
            { 1,  0,   2, -1},   
            { 1,  0,   2,  1},   
            { 0, -1,  -1, -2},   
            { 0, -1,   1, -2},   
            { 0,  1,  -1,  2},   
            { 0,  1,   1,  2}    
        };

        for (int[] p : patrones) {
            int br = row + p[0];   
            int bc = col + p[1];   
            int nr = row + p[2];   
            int nc = col + p[3];   

            if (nr < 0 || nr > 9 || nc < 0 || nc > 8) continue;

            if (board[br][bc] != null) continue;

            if (isFriendly(board, nr, nc, isRed)) continue;

            moves.add(new int[]{nr, nc});
        }

        return moves;
    }

    @Override
    public String getSimbolo(boolean isRed) {

        return "馬";
    }
}
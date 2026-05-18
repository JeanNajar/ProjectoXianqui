package xingqiuprojectoprogra;
import java.util.ArrayList;
import java.util.List;

public class PCannon implements Pieza {

    @Override
    public List<int[]> getMoves(String[][] board, int row, int col, boolean isRed) {
        List<int[]> moves = new ArrayList<>();

        int[][] dirs = { {1, 0}, {-1, 0}, {0, 1}, {0, -1} };

        for (int[] d : dirs) {
            int nr = row + d[0];
            int nc = col + d[1];
            boolean pantallaEncontrada = false;   

            while (nr >= 0 && nr <= 9 && nc >= 0 && nc <= 8) {

                if (!pantallaEncontrada) {

                    if (board[nr][nc] == null) {

                        moves.add(new int[]{nr, nc});
                    } else {

                        pantallaEncontrada = true;
                    }
                } else {

                    if (board[nr][nc] != null) {

                        if (!isFriendly(board, nr, nc, isRed)) {

                            moves.add(new int[]{nr, nc});
                        }

                        break;
                    }

                }

                nr += d[0];
                nc += d[1];
            }
        }

        return moves;
    }

    @Override
    public String getSimbolo(boolean isRed) {

        return "炮";
    }
}
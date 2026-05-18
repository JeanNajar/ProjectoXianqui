package xingqiuprojectoprogra;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MoveValidator {

    private static final Map<String, Pieza> REGISTRO = new HashMap<>();

    static {
        PGeneral general = new PGeneral();
        REGISTRO.put("帥", general);
        REGISTRO.put("將", general);

        PConsejero consejero = new PConsejero();
        REGISTRO.put("仕", consejero);
        REGISTRO.put("士", consejero);

        PElefante elefante = new PElefante();
        REGISTRO.put("相", elefante);
        REGISTRO.put("象", elefante);

        REGISTRO.put("馬", new PCaballo());
        REGISTRO.put("車", new PTorre());
        REGISTRO.put("炮", new PCannon());

        PSoldado soldado = new PSoldado();
        REGISTRO.put("兵", soldado);
        REGISTRO.put("卒", soldado);
    }

    public static List<int[]> getLegalMoves(String[][] board, int row, int col, boolean redTurn) {
        List<int[]> candidatos = new ArrayList<>();
        String pieza = board[row][col];
        if (pieza == null) return candidatos;

        boolean isRed   = pieza.startsWith("R");
        String  simbolo = pieza.substring(1);

        Pieza tipoPieza = REGISTRO.get(simbolo);
        if (tipoPieza == null) return candidatos;

        candidatos = tipoPieza.getMoves(board, row, col, isRed);

        List<int[]> legales = new ArrayList<>();
        for (int[] m : candidatos) {
            String[][] copia = copyBoard(board);
            copia[m[0]][m[1]] = copia[row][col];
            copia[row][col]   = null;
            if (!generalesCaraACara(copia))
                legales.add(m);
        }
        return legales;
    }

    public static boolean generalesCaraACara(String[][] board) {
        int filaRojo = -1, colRojo = -1;
        int filaNegro = -1, colNegro = -1;

        for (int r = 0; r < 10; r++)
            for (int c = 0; c < 9; c++) {
                if ("R帥".equals(board[r][c])) { filaRojo  = r; colRojo  = c; }
                if ("B將".equals(board[r][c])) { filaNegro = r; colNegro = c; }
            }

        if (filaRojo == -1 || filaNegro == -1) return false;
        if (colRojo != colNegro) return false;

        int minFila = Math.min(filaRojo, filaNegro);
        int maxFila = Math.max(filaRojo, filaNegro);
        for (int r = minFila + 1; r < maxFila; r++)
            if (board[r][colRojo] != null) return false;

        return true; 
    }

    public static boolean isInCheck(String[][] board, boolean isRed) {
        String codigoRey = isRed ? "R帥" : "B將";
        int kr = -1, kc = -1;
        buscar:
        for (int r = 0; r < 10; r++)
            for (int c = 0; c < 9; c++)
                if (codigoRey.equals(board[r][c])) { kr = r; kc = c; break buscar; }

        if (kr == -1) return true;

        for (int r = 0; r < 10; r++)
            for (int c = 0; c < 9; c++) {
                String p = board[r][c];
                if (p == null) continue;
                boolean esEnemigo = p.startsWith("R") != isRed;
                if (!esEnemigo) continue;
                for (int[] a : getMovimientosCrudos(board, r, c, p.startsWith("R")))
                    if (a[0] == kr && a[1] == kc) return true;
            }
        return generalesCaraACara(board);
    }

    public static boolean dejaReyEnJaque(String[][] board, int fr, int fc,
                                          int tr, int tc, boolean isRed) {
        String[][] copia = copyBoard(board);
        copia[tr][tc] = copia[fr][fc];
        copia[fr][fc] = null;
        return isInCheck(copia, isRed);
    }

    static List<int[]> getMovimientosCrudos(String[][] board, int row, int col, boolean isRed) {
        String pieza = board[row][col];
        if (pieza == null) return new ArrayList<>();
        Pieza tipo = REGISTRO.get(pieza.substring(1));
        if (tipo == null) return new ArrayList<>();
        return tipo.getMoves(board, row, col, isRed);
    }

    public static String[][] copyBoard(String[][] board) {
        String[][] copia = new String[10][9];
        for (int r = 0; r < 10; r++) copia[r] = board[r].clone();
        return copia;
    }

    public static boolean isFriendly(String[][] board, int r, int c, boolean isRed) {
        String p = board[r][c];
        return p != null && (isRed == p.startsWith("R"));
    }
}
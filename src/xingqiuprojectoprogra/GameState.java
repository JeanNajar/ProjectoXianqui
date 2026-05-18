package xingqiuprojectoprogra;

import java.util.ArrayList;

public class GameState {

    public boolean redTurn      = true;
    public boolean inCheck      = false;
    public boolean gameOver     = false;
    public boolean redWins      = false;

    public String nombreRojo    = "ROJO";
    public String nombreNegro   = "NEGRO";
    public String ganadorNombre = null;

    public String[][] board = new String[10][9];

    public ArrayList<String> capturadas_por_rojo  = new ArrayList<>(); 
    public ArrayList<String> capturadas_por_negro = new ArrayList<>(); 

    private static final String[][] INIT_BOARD = {
        {"B車","B馬","B象","B士","B將","B士","B象","B馬","B車"},
        {null, null, null, null, null, null, null, null, null},
        {null, "B炮",null, null, null, null, null, "B炮",null},
        {"B卒",null, "B卒",null, "B卒",null, "B卒",null, "B卒"},
        {null, null, null, null, null, null, null, null, null},
        {null, null, null, null, null, null, null, null, null},
        {"R兵",null, "R兵",null, "R兵",null, "R兵",null, "R兵"},
        {null, "R炮",null, null, null, null, null, "R炮",null},
        {null, null, null, null, null, null, null, null, null},
        {"R車","R馬","R相","R仕","R帥","R仕","R相","R馬","R車"},
    };

    public GameState() { reset(); }

    public void reset() {
        redTurn       = true;
        inCheck       = false;
        gameOver      = false;
        redWins       = false;
        ganadorNombre = null;
        capturadas_por_rojo.clear();
        capturadas_por_negro.clear();
        for (int r = 0; r < 10; r++)
            board[r] = INIT_BOARD[r].clone();
    }

    public void applyMove(int fr, int fc, int tr, int tc) {
        String capturada = board[tr][tc];

        board[tr][tc] = board[fr][fc];
        board[fr][fc] = null;

        if (capturada != null) {
            if (redTurn) {
                capturadas_por_rojo.add(capturada);   
            } else {
                capturadas_por_negro.add(capturada);  
            }
        }

        if ("R帥".equals(capturada)) {
            gameOver      = true;
            redWins       = false;
            ganadorNombre = nombreNegro;
        } else if ("B將".equals(capturada)) {
            gameOver      = true;
            redWins       = true;
            ganadorNombre = nombreRojo;
        }

        if (!gameOver) {
            redTurn = !redTurn;
            inCheck = false;
        }
    }
}
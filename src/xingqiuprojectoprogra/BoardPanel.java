package xingqiuprojectoprogra;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;

public class BoardPanel extends JPanel {

    static final int COLS   = 9;
    static final int ROWS   = 10;
    static final int CELL   = 72;
    static final int MARGIN = 56;
    static final int PR     = 28;

    static final Color C_WOOD_LT = new Color(0xE8C888);
    static final Color C_WOOD_DK = new Color(0xC4924A);
    static final Color C_LINE    = new Color(0x7B5320);
    static final Color C_RIVER1  = new Color(0x4A7FA5);
    static final Color C_RIVER2  = new Color(0x2D6A8E);
    static final Color C_RED_F   = new Color(0xC0392B);
    static final Color C_RED_B   = new Color(0x7B241C);
    static final Color C_BLK_F   = new Color(0x1A1A2E);
    static final Color C_BLK_B   = new Color(0x000000);
    static final Color C_SELECT  = new Color(0xF1C40F);   
    static final Color C_CAPTURE = new Color(0xE74C3C);   
    static final Color C_KING    = new Color(0x8E44AD);   
    static final Color C_CHECK   = new Color(0xFF4500);

    private final Map<String, BufferedImage> PLogos = new HashMap<>();

    private final GameState game;
    private JLabel      turnLabel;
    private PanelJuego  juegoCallback;

    private int selRow = -1, selCol = -1;
    private List<int[]> validMoves = new ArrayList<>();

    public BoardPanel(GameState game) {
        this.game = game;
        int w = MARGIN * 2 + CELL * (COLS - 1);
        int h = MARGIN * 2 + CELL * (ROWS - 1);
        setPreferredSize(new Dimension(w, h));
        setBackground(new Color(0x1A0F07));
        cargarImagenes();
        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { handleClick(e.getX(), e.getY()); }
        });
    }

    private void cargarImagenes() {
        Map<String, String> map = new HashMap<>();
        map.put("帥","general"); map.put("將","general");
        map.put("仕","advisor"); map.put("士","advisor");
        map.put("相","ele");     map.put("象","ele");
        map.put("馬","horse");   map.put("車","chariot");
        map.put("炮","cannon");
        map.put("兵","soldier"); map.put("卒","soldier");

        for (Map.Entry<String, String> e : map.entrySet()) {
            cargarUna("R" + e.getKey(), e.getValue() + "R.png");
            cargarUna("B" + e.getKey(), e.getValue() + ".png");
        }
    }

    private void cargarUna(String codigo, String archivo) {
        try {
            var url = getClass().getResource("/PLogos/" + archivo);
            if (url != null) { PLogos.put(codigo, ImageIO.read(url)); return; }
            var file = new java.io.File("PLogos/" + archivo);
            if (file.exists()) PLogos.put(codigo, ImageIO.read(file));
        } catch (IOException e) {  }
    }

    public void setTurnLabel(JLabel lbl)        { this.turnLabel = lbl; }
    public void setJuegoCallback(PanelJuego pj) { this.juegoCallback = pj; }

    private boolean reyExiste(String codigo) {
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                if (codigo.equals(game.board[r][c])) return true;
        return false;
    }

    public void reset() { selRow = selCol = -1; validMoves.clear(); }

    private void handleClick(int px, int py) {
        if (game.gameOver) return;
        int col = Math.round((float)(px - MARGIN) / CELL);
        int row = Math.round((float)(py - MARGIN) / CELL);
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) return;

        String clicked = game.board[row][col];

        if (selRow == -1) {
            if (clicked == null) return;
            if ( game.redTurn && !clicked.startsWith("R")) return;
            if (!game.redTurn && !clicked.startsWith("B")) return;
            selectPiece(row, col);
        } else {
            if (row == selRow && col == selCol) {
                clearSelection();
            } else if (clicked != null &&
                       ((game.redTurn && clicked.startsWith("R")) ||
                        (!game.redTurn && clicked.startsWith("B")))) {
                selectPiece(row, col);
            } else {
                if (isValidDestination(row, col)) {
                    boolean reyRojoAntes  = reyExiste("R帥");
                    boolean reyNegroAntes = reyExiste("B將");
                    game.applyMove(selRow, selCol, row, col);
                    clearSelection();
                    if (turnLabel != null) Xiangqi.updateLabel(turnLabel, game);
                    if (game.gameOver && juegoCallback != null) {
                        boolean rojoFueCap = reyRojoAntes && !reyExiste("R帥");
                        juegoCallback.onReyCapturado(rojoFueCap);
                    }

                    if (juegoCallback != null) juegoCallback.actualizarContador();
                } else {
                    clearSelection();
                }
            }
        }
        repaint();
    }

    private void selectPiece(int row, int col) {
        selRow = row; selCol = col;
        validMoves = MoveValidator.getLegalMoves(game.board, row, col, game.redTurn);
    }
    private void clearSelection() { selRow = selCol = -1; validMoves.clear(); }
    private boolean isValidDestination(int r, int c) {
        for (int[] m : validMoves) if (m[0] == r && m[1] == c) return true;
        return false;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING,         RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,     RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        drawWoodBackground(g2);
        drawRiver(g2);
        drawGrid(g2);
        drawPalace(g2, 0);
        drawPalace(g2, 7);
        drawHighlights(g2);
        drawPieces(g2);
        drawColumnLabels(g2);
    }

    private void drawWoodBackground(Graphics2D g2) {
        int bx = MARGIN-32, by = MARGIN-32;
        int bw = CELL*(COLS-1)+64, bh = CELL*(ROWS-1)+64;
        g2.setColor(new Color(0,0,0,120));
        g2.fillRoundRect(bx+6,by+8,bw,bh,16,16);
        g2.setPaint(new GradientPaint(bx,by,C_WOOD_LT,bx+bw,by+bh,C_WOOD_DK));
        g2.fillRoundRect(bx,by,bw,bh,14,14);
        g2.setStroke(new BasicStroke(0.6f));
        for (int i = 0; i < bh; i+=9) {
            g2.setColor(new Color(0xA0622A,true));
            g2.drawLine(bx,by+i,bx+bw,by+i+5);
        }
        g2.setColor(new Color(0x5C3010));
        g2.setStroke(new BasicStroke(4f));
        g2.drawRoundRect(bx,by,bw,bh,14,14);
    }

    private void drawGrid(Graphics2D g2) {
        g2.setColor(C_LINE);
        g2.setStroke(new BasicStroke(1.6f));
        for (int r = 0; r < ROWS; r++)
            g2.drawLine(MARGIN, MARGIN+r*CELL, MARGIN+(COLS-1)*CELL, MARGIN+r*CELL);
        for (int c = 0; c < COLS; c++) {
            int x = MARGIN+c*CELL;
            if (c==0||c==COLS-1) g2.drawLine(x,MARGIN,x,MARGIN+(ROWS-1)*CELL);
            else { g2.drawLine(x,MARGIN,x,MARGIN+4*CELL); g2.drawLine(x,MARGIN+5*CELL,x,MARGIN+9*CELL); }
        }
    }

    private void drawPalace(Graphics2D g2, int startRow) {
        int x1=MARGIN+3*CELL,x2=MARGIN+5*CELL;
        int y1=MARGIN+startRow*CELL,y2=MARGIN+(startRow+2)*CELL;
        g2.setColor(C_LINE); g2.setStroke(new BasicStroke(1.6f));
        g2.drawLine(x1,y1,x2,y2); g2.drawLine(x2,y1,x1,y2);
    }

    private void drawRiver(Graphics2D g2) {
        int rx=MARGIN, ry=MARGIN+4*CELL+5;
        int rw=(COLS-1)*CELL, rh=CELL-10;
        g2.setPaint(new GradientPaint(rx,ry,C_RIVER1,rx,ry+rh,C_RIVER2));
        g2.fillRect(rx,ry,rw,rh);
        g2.setColor(new Color(0xA8D8EA,true)); g2.setStroke(new BasicStroke(1.3f));
        for (int wx=rx+8; wx<rx+rw-10; wx+=28) {
            g2.drawArc(wx,ry+8,18,7,0,180);
            g2.drawArc(wx+14,ry+rh-16,18,7,180,180);
        }
    }

    private void drawHighlights(Graphics2D g2) {
        if (selRow == -1) return;

        int sx = MARGIN+selCol*CELL, sy = MARGIN+selRow*CELL;
        g2.setColor(new Color(241,196,15,90));
        g2.fillOval(sx-PR-5, sy-PR-5, (PR+5)*2, (PR+5)*2);
        g2.setColor(C_SELECT);
        g2.setStroke(new BasicStroke(2.8f));
        drawCornerMarkers(g2, sx, sy, PR+3, 13);

        for (int[] m : validMoves) {
            int cx = MARGIN+m[1]*CELL, cy = MARGIN+m[0]*CELL;
            String dest = game.board[m[0]][m[1]];
            boolean esCaptura = dest != null;

            boolean esRey = "R帥".equals(dest) || "B將".equals(dest);

            if (esRey) {

                g2.setColor(new Color(142,68,173,80));
                g2.fillOval(cx-PR-5, cy-PR-5, (PR+5)*2, (PR+5)*2);
                g2.setColor(new Color(142,68,173));
                g2.setStroke(new BasicStroke(3.5f));
                g2.drawOval(cx-PR-5, cy-PR-5, (PR+5)*2, (PR+5)*2);

                g2.drawLine(cx-PR-5, cy-PR-5, cx-PR+5, cy-PR-5);
                g2.drawLine(cx-PR-5, cy-PR-5, cx-PR-5, cy-PR+5);
            } else if (esCaptura) {

                g2.setColor(new Color(231,76,60,60));
                g2.fillOval(cx-PR-4, cy-PR-4, (PR+4)*2, (PR+4)*2);
                g2.setColor(new Color(231,76,60,200));
                g2.setStroke(new BasicStroke(3f));
                g2.drawOval(cx-PR-4, cy-PR-4, (PR+4)*2, (PR+4)*2);
            } else {

                g2.setColor(new Color(46,204,113,190));
                g2.fillOval(cx-10, cy-10, 20, 20);
                g2.setColor(new Color(39,174,96));
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(cx-10, cy-10, 20, 20);
            }
        }
    }

    private void drawCornerMarkers(Graphics2D g2, int cx, int cy, int r, int s) {
        int[][] corners = {{cx-r,cy-r},{cx-r,cy+r},{cx+r,cy-r},{cx+r,cy+r}};
        int[] dx = {1,1,-1,-1}, dy = {1,-1,1,-1};
        for (int i = 0; i < 4; i++) {
            int x=corners[i][0], y=corners[i][1];
            g2.drawLine(x,y,x+dx[i]*s,y);
            g2.drawLine(x,y,x,y+dy[i]*s);
        }
    }

    private void drawPieces(Graphics2D g2) {
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                if (game.board[r][c] != null)
                    drawPiece(g2, game.board[r][c], MARGIN+c*CELL, MARGIN+r*CELL, r==selRow&&c==selCol);
    }

    private void drawPiece(Graphics2D g2, String code, int cx, int cy, boolean selected) {
        BufferedImage img = PLogos.get(code);
        if (img != null) drawPieceImagen(g2, img, cx, cy, selected);
        else             drawPieceClasica(g2, code, cx, cy, selected);
    }

    private void drawPieceImagen(Graphics2D g2, BufferedImage img, int cx, int cy, boolean selected) {
        int size = CELL-4;
        int x=cx-size/2, y=cy-size/2;
        if (selected) {
            g2.setColor(new Color(241,196,15,210));
            g2.setStroke(new BasicStroke(4f));
            g2.drawOval(x-3,y-3,size+6,size+6);
        }
        g2.drawImage(img, x, y, size, size, null);
    }

    private void drawPieceClasica(Graphics2D g2, String code, int cx, int cy, boolean selected) {
        boolean isRed = code.startsWith("R");
        String sym = code.substring(1);
        Color fill  = isRed ? C_RED_F : C_BLK_F;
        Color border= isRed ? C_RED_B : C_BLK_B;
        Color textC = isRed ? new Color(0xF8E8C0) : new Color(0xD4A96A);

        g2.setColor(selected ? C_SELECT : border);
        g2.fillOval(cx-PR, cy-PR, PR*2, PR*2);
        if (selected) { g2.setStroke(new BasicStroke(2.5f)); g2.drawOval(cx-PR-1,cy-PR-1,PR*2+2,PR*2+2); }

        g2.setPaint(new RadialGradientPaint(new Point(cx-PR/3,cy-PR/3),PR*1.4f,
            new float[]{0f,1f}, new Color[]{fill.brighter(),fill.darker()}));
        g2.fillOval(cx-PR+2,cy-PR+2,(PR-2)*2,(PR-2)*2);

        g2.setColor(new Color(textC.getRed(),textC.getGreen(),textC.getBlue(),90));
        g2.setStroke(new BasicStroke(1.3f));
        g2.drawOval(cx-PR+5,cy-PR+5,(PR-5)*2,(PR-5)*2);

        g2.setFont(new Font("Serif",Font.BOLD,23));
        g2.setColor(textC);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(sym, cx-fm.stringWidth(sym)/2, cy+fm.getAscent()/2-2);
    }

    private void drawColumnLabels(Graphics2D g2) {
        g2.setFont(new Font("Serif",Font.PLAIN,13));
        FontMetrics fm = g2.getFontMetrics();
        String[] cn = {"一","二","三","四","五","六","七","八","九"};
        String[] ar = {"9","8","7","6","5","4","3","2","1"};
        for (int c = 0; c < COLS; c++) {
            int x = MARGIN+c*CELL;
            g2.setColor(C_BLK_F); g2.drawString(cn[c], x-fm.stringWidth(cn[c])/2, MARGIN-22);
            g2.setColor(C_RED_F); g2.drawString(ar[c], x-fm.stringWidth(ar[c])/2, MARGIN+(ROWS-1)*CELL+38);
        }
    }
}
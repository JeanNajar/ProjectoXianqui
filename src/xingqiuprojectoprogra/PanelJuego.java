package xingqiuprojectoprogra;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

public class PanelJuego extends JPanel {

    private static final Color BG_DARK   = new Color(0x1A0F07);
    private static final Color BG_BAR    = new Color(0x2C1810);
    private static final Color COLOR_ORO = new Color(0xC4924A);

    private final Xiangqi    app;
    private final GameState  game;
    private final BoardPanel board;

    private JLabel  lblTurno;
    private JLabel  lblIndicadorRojo;
    private JLabel  lblIndicadorNegro;
    private JButton btnRetirar;
    private JButton btnVolver;

    private CapturedBox boxRojo;
    private CapturedBox boxNegro;

    private Player jugador1;
    private Player jugador2;

    public PanelJuego(Xiangqi app) {
        this.app   = app;
        this.game  = new GameState();
        this.board = new BoardPanel(game);
        setLayout(new BorderLayout());
        setBackground(BG_DARK);
        construir();
    }

    private void construir() {
        add(buildTopBar(),    BorderLayout.NORTH);
        add(board,            BorderLayout.CENTER);
        add(buildSidePanel(), BorderLayout.EAST);

        board.setTurnLabel(lblTurno);
        board.setJuegoCallback(this);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout(8, 0));
        bar.setBackground(BG_BAR);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, COLOR_ORO),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        lblIndicadorRojo = new JLabel("ROJO: \u2014", SwingConstants.LEFT);
        lblIndicadorRojo.setFont(new Font("Serif", Font.BOLD, 14));
        lblIndicadorRojo.setForeground(new Color(0xE74C3C));

        lblTurno = new JLabel("Turno: ROJO", SwingConstants.CENTER);
        lblTurno.setFont(new Font("Serif", Font.BOLD, 20));
        lblTurno.setForeground(new Color(0xE74C3C));

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        derecha.setBackground(BG_BAR);

        lblIndicadorNegro = new JLabel("NEGRO: \u2014");
        lblIndicadorNegro.setFont(new Font("Serif", Font.BOLD, 14));
        lblIndicadorNegro.setForeground(new Color(0x8AB4D4));

        btnRetirar = boton("RETIRAR", new Color(0x7B241C));
        btnRetirar.addActionListener(e -> accionRetirar());

        btnVolver = boton("VOLVER AL MENU", new Color(0x3D2010));
        btnVolver.setVisible(false);
        btnVolver.addActionListener(e -> app.mostrarCarta(Xiangqi.CARTA_PRINCIPAL));

        derecha.add(lblIndicadorNegro);
        derecha.add(Box.createHorizontalStrut(12));
        derecha.add(btnRetirar);
        derecha.add(btnVolver);

        bar.add(lblIndicadorRojo, BorderLayout.WEST);
        bar.add(lblTurno,         BorderLayout.CENTER);
        bar.add(derecha,          BorderLayout.EAST);
        return bar;
    }

    private JPanel buildSidePanel() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(new Color(0x221208));
        side.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 2, 0, 0, COLOR_ORO),
            BorderFactory.createEmptyBorder(16, 10, 16, 10)
        ));

        side.setPreferredSize(new Dimension(168, 0));

        JLabel titLateral = new JLabel("CAPTURADAS", SwingConstants.CENTER);
        titLateral.setFont(new Font("Serif", Font.BOLD, 12));
        titLateral.setForeground(COLOR_ORO);
        titLateral.setAlignmentX(Component.CENTER_ALIGNMENT);
        titLateral.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        side.add(titLateral);
        side.add(Box.createVerticalStrut(10));
        side.add(buildSep());
        side.add(Box.createVerticalStrut(14));

        boxRojo = new CapturedBox(
            "por ROJO",
            new Color(0xE74C3C),
            new Color(0x3A1010),
            new Color(0x6A2020)
        );
        boxRojo.setAlignmentX(Component.CENTER_ALIGNMENT);
        side.add(boxRojo);

        side.add(Box.createVerticalStrut(16));
        side.add(buildSep());
        side.add(Box.createVerticalStrut(14));

        boxNegro = new CapturedBox(
            "por NEGRO",
            new Color(0x8AB4D4),
            new Color(0x0D1E2C),
            new Color(0x1A4060)
        );
        boxNegro.setAlignmentX(Component.CENTER_ALIGNMENT);
        side.add(boxNegro);

        side.add(Box.createVerticalGlue());
        return side;
    }

    private JSeparator buildSep() {
        JSeparator s = new JSeparator(JSeparator.HORIZONTAL);
        s.setForeground(new Color(0x5A3820));
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return s;
    }

    public void iniciarPartida(Player j1, Player j2) {
        this.jugador1 = j1;
        this.jugador2 = j2;

        game.reset();
        board.reset();

        game.nombreRojo  = j1.getUsername();
        game.nombreNegro = j2.getUsername();

        lblIndicadorRojo.setText("ROJO: " + j1.getUsername());
        lblIndicadorNegro.setText("NEGRO: " + j2.getUsername());

        lblTurno.setText("Turno: " + j1.getUsername() + " (ROJO)");
        lblTurno.setForeground(new Color(0xE74C3C));

        btnRetirar.setVisible(true);
        btnVolver.setVisible(false);

        actualizarContador();
        board.repaint();
    }

    public void actualizarContador() {
        boxRojo.setPiezas(game.capturadas_por_rojo);
        boxNegro.setPiezas(game.capturadas_por_negro);
    }

    private void accionRetirar() {
        if (game.gameOver) return;
        String quienSeRetira = game.redTurn ? jugador1.getUsername() : jugador2.getUsername();
        String ganador       = game.redTurn ? jugador2.getUsername() : jugador1.getUsername();

        int confirm = JOptionPane.showConfirmDialog(this,
            quienSeRetira + ", confirmas que deseas retirarte?",
            "Confirmar retiro", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        terminarPartida(ganador, true);
    }

    public void onReyCapturado(boolean rojoCapturado) {
        String ganador = rojoCapturado ? jugador2.getUsername() : jugador1.getUsername();
        terminarPartida(ganador, false);
    }

    private void terminarPartida(String usernameGanador, boolean porRetiro) {
        game.gameOver      = true;
        game.ganadorNombre = usernameGanador;

        LogPartida log = new LogPartida(
            jugador1.getUsername(), jugador2.getUsername(), usernameGanador, porRetiro);
        app.getDataStore().guardarLog(log);
        app.getDataStore().registrarVictoria(usernameGanador);

        if (usernameGanador.equals(jugador1.getUsername())) jugador1.sumarPuntos(3);
        else jugador2.sumarPuntos(3);

        lblTurno.setText(log.getResultado());
        lblTurno.setForeground(new Color(0xF1C40F));

        btnRetirar.setVisible(false);
        btnVolver.setVisible(true);
        actualizarContador();
        board.repaint();
    }

    private JButton boton(String t, Color c) {
        JButton b = new JButton(t);
        b.setFont(new Font("Serif", Font.BOLD, 13));
        b.setBackground(c);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    static class CapturedBox extends JPanel {

        private static final int PIEZA_SIZE = 32;  
        private static final int COLS       = 4;   
        private static final int GAP        = 5;   
        private static final int PAD_H      = 8;   
        private static final int PAD_V      = 8;   
        private static final int TITULO_H   = 26;  

        private static final Map<String, String> SIM_A_FILE = new HashMap<>();
        static {
            SIM_A_FILE.put("\u5e25", "general");   
            SIM_A_FILE.put("\u5c07", "general");   
            SIM_A_FILE.put("\u4ed5", "advisor");   
            SIM_A_FILE.put("\u58eb", "advisor");   
            SIM_A_FILE.put("\u76f8", "ele");        
            SIM_A_FILE.put("\u8c61", "ele");        
            SIM_A_FILE.put("\u99ac", "horse");      
            SIM_A_FILE.put("\u8eca", "chariot");    
            SIM_A_FILE.put("\u70ae", "cannon");     
            SIM_A_FILE.put("\u5175", "soldier");    
            SIM_A_FILE.put("\u5352", "soldier");    
        }

        private static final Map<String, BufferedImage> CACHE = new HashMap<>();
        private static boolean cargado = false;

        private final String titulo;
        private final Color  colorTitulo;
        private final Color  bgCaja;
        private final Color  colorBorde;

        private ArrayList<String> piezas = new ArrayList<>();

        CapturedBox(String titulo, Color colorTitulo, Color bgCaja, Color colorBorde) {
            this.titulo      = titulo;
            this.colorTitulo = colorTitulo;
            this.bgCaja      = bgCaja;
            this.colorBorde  = colorBorde;
            setOpaque(false);
        }

        private void asegurarImagenes() {
            if (cargado) return;
            cargado = true;
            for (Map.Entry<String, String> e : SIM_A_FILE.entrySet()) {
                String sim  = e.getKey();
                String base = e.getValue();
                cargarUna("R" + sim, base + "R.png");
                cargarUna("B" + sim, base + ".png");
            }
        }

        private void cargarUna(String codigo, String archivo) {
            try {
                URL url = getClass().getResource("/PLogos/" + archivo);
                if (url != null) {
                    CACHE.put(codigo, ImageIO.read(url));
                    return;
                }
                File f = new File("PLogos/" + archivo);
                if (f.exists()) {
                    CACHE.put(codigo, ImageIO.read(f));
                }
            } catch (Exception ex) {  }
        }

        void setPiezas(ArrayList<String> lista) {
            this.piezas = new ArrayList<>(lista);
            revalidate();
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            int filas  = Math.max(1, (int) Math.ceil(piezas.size() / (double) COLS));
            int altoG  = filas * (PIEZA_SIZE + GAP) - GAP;
            int h      = PAD_V + TITULO_H + altoG + PAD_V;
            int w      = PAD_H * 2 + COLS * (PIEZA_SIZE + GAP) - GAP;
            return new Dimension(w, h);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            asegurarImagenes();

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,     RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(bgCaja);
            g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);

            g2.setColor(colorBorde);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(1, 1, w - 3, h - 3, 14, 14);

            g2.setColor(colorTitulo.darker());
            g2.setStroke(new BasicStroke(0.8f));
            g2.drawRoundRect(4, 4, w - 9, h - 9, 10, 10);

            g2.setFont(new Font("Serif", Font.BOLD, 12));
            g2.setColor(colorTitulo);
            FontMetrics fmT   = g2.getFontMetrics();
            String texTitulo  = titulo + "  (" + piezas.size() + ")";
            int    titW       = fmT.stringWidth(texTitulo);
            g2.drawString(texTitulo, (w - titW) / 2, PAD_V + fmT.getAscent());

            int sepY = PAD_V + TITULO_H - 4;
            g2.setColor(colorBorde);
            g2.setStroke(new BasicStroke(1f));
            g2.drawLine(PAD_H + 4, sepY, w - PAD_H - 4, sepY);

            int startY = sepY + 8;

            if (piezas.isEmpty()) {
                g2.setFont(new Font("Serif", Font.ITALIC, 11));
                Color c = colorTitulo;
                g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 110));
                String txt = "ninguna";
                g2.drawString(txt, (w - g2.getFontMetrics().stringWidth(txt)) / 2, startY + 16);
                g2.dispose();
                return;
            }

            int gridW  = Math.min(piezas.size(), COLS) * (PIEZA_SIZE + GAP) - GAP;
            int startX = (w - gridW) / 2;

            Font fontFb = new Font("Serif", Font.BOLD, 13);
            g2.setFont(fontFb);
            FontMetrics fmFb = g2.getFontMetrics();

            for (int i = 0; i < piezas.size(); i++) {
                int col  = i % COLS;
                int fila = i / COLS;
                int x    = startX + col * (PIEZA_SIZE + GAP);
                int y    = startY + fila * (PIEZA_SIZE + GAP);
                int cx   = x + PIEZA_SIZE / 2;
                int cy   = y + PIEZA_SIZE / 2;

                String codigo = piezas.get(i);           
                BufferedImage img = CACHE.get(codigo);

                if (img != null) {

                    g2.setColor(new Color(0, 0, 0, 70));
                    g2.fillOval(x + 2, y + 2, PIEZA_SIZE, PIEZA_SIZE);

                    g2.drawImage(img, x, y, PIEZA_SIZE, PIEZA_SIZE, null);

                } else {

                    boolean isRed   = codigo.startsWith("R");
                    String  simbolo = codigo.length() > 1 ? codigo.substring(1) : codigo;
                    Color fill   = isRed ? new Color(0xC05020) : new Color(0x1A1A35);
                    Color border = isRed ? new Color(0x7A2010) : new Color(0x000010);
                    Color textC  = isRed ? new Color(0xF8C060) : new Color(0xD4C090);

                    g2.setColor(new Color(0, 0, 0, 70));
                    g2.fillOval(x + 2, y + 2, PIEZA_SIZE, PIEZA_SIZE);

                    g2.setColor(border);
                    g2.fillOval(x, y, PIEZA_SIZE, PIEZA_SIZE);

                    g2.setColor(fill);
                    g2.fillOval(x + 1, y + 1, PIEZA_SIZE - 2, PIEZA_SIZE - 2);

                    g2.setColor(new Color(textC.getRed(), textC.getGreen(), textC.getBlue(), 80));
                    g2.setStroke(new BasicStroke(0.8f));
                    g2.drawOval(x + 4, y + 4, PIEZA_SIZE - 8, PIEZA_SIZE - 8);

                    g2.setFont(fontFb);
                    g2.setColor(textC);
                    int sw = fmFb.stringWidth(simbolo);
                    int sh = fmFb.getAscent() - fmFb.getDescent();
                    g2.drawString(simbolo, cx - sw / 2, cy + sh / 2);
                }
            }

            g2.dispose();
        }
    }
}
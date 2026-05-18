package xingqiuprojectoprogra;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class PanelReportes extends JPanel {

    private final Xiangqi    app;
    private final CardLayout cl      = new CardLayout();
    private final JPanel     interno = new JPanel(cl);

    private JTextArea areaRanking;
    private JTextArea areaLogs;

    public PanelReportes(Xiangqi app) {
        this.app = app;
        setBackground(new Color(0xF5F0E8));
        setPreferredSize(new Dimension(688, 808));
        setLayout(new BorderLayout());

        interno.setBackground(new Color(0xF5F0E8));
        interno.add(buildHome(),    "HOME");
        interno.add(buildRanking(), "RANKING");
        interno.add(buildLogs(),    "LOGS");

        add(buildHeader(), BorderLayout.NORTH);
        add(interno,       BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(new Color(0xE8DDD0));
        h.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(0xC4924A)),
            BorderFactory.createEmptyBorder(14, 20, 14, 20)
        ));
        JLabel titulo = new JLabel("REPORTES", SwingConstants.LEFT);
        titulo.setFont(new Font("Serif", Font.BOLD, 20));
        titulo.setForeground(new Color(0x4A2000));

        JButton btnMenu = new JButton("VOLVER AL MENU");
        btnMenu.setFont(new Font("Serif", Font.BOLD, 13));
        btnMenu.setBackground(new Color(0xBBBBBB));
        btnMenu.setForeground(new Color(0x333333));
        btnMenu.setFocusPainted(false);
        btnMenu.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));
        btnMenu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnMenu.addActionListener(e -> app.mostrarCarta(Xiangqi.CARTA_PRINCIPAL));

        h.add(titulo,  BorderLayout.WEST);
        h.add(btnMenu, BorderLayout.EAST);
        return h;
    }

    private JPanel buildHome() {
        JPanel p = panelBase();
        p.add(Box.createVerticalGlue());

        JLabel tit = new JLabel("Que deseas ver?", SwingConstants.CENTER);
        tit.setFont(new Font("Serif", Font.BOLD, 26));
        tit.setForeground(new Color(0x4A2000));
        tit.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(tit);
        p.add(Box.createVerticalStrut(40));

        JButton btnRanking = botonGrande("RANKING DE JUGADORES", new Color(0x7B241C));
        btnRanking.addActionListener(e -> { actualizarRanking(); cl.show(interno, "RANKING"); });

        JButton btnLogs = botonGrande("MIS ULTIMAS PARTIDAS", new Color(0x2D6A8E));
        btnLogs.addActionListener(e -> { actualizarLogs(); cl.show(interno, "LOGS"); });

        p.add(btnRanking);
        p.add(Box.createVerticalStrut(18));
        p.add(btnLogs);
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JPanel buildRanking() {
        JPanel p = panelBase();
        p.add(encabezado("RANKING DE JUGADORES"));
        p.add(Box.createVerticalStrut(14));

        JLabel cab = new JLabel(String.format("%-5s  %-20s  %-38s", "#", "USERNAME", "PUNTOS"));
        cab.setFont(new Font("Monospaced", Font.BOLD, 13));
        cab.setForeground(new Color(0x7B241C));
        cab.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(cab);
        p.add(Box.createVerticalStrut(4));

        areaRanking = areaTexto(18);
        JScrollPane scroll = new JScrollPane(areaRanking);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0xC4924A), 2));
        scroll.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(scroll);

        p.add(Box.createVerticalStrut(16));
        p.add(btnVolver(() -> cl.show(interno, "HOME")));
        return p;
    }

    private JPanel buildLogs() {
        JPanel p = panelBase();
        p.add(encabezado("MIS ULTIMAS PARTIDAS"));
        p.add(Box.createVerticalStrut(14));

        areaLogs = areaTexto(16);
        JScrollPane scroll = new JScrollPane(areaLogs);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0xC4924A), 2));
        scroll.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(scroll);

        p.add(Box.createVerticalStrut(12));

        JButton btnCopiar = boton("COPIAR AL PORTAPAPELES", new Color(0x4A7FA5));
        btnCopiar.addActionListener(e -> {
            java.awt.datatransfer.StringSelection sel =
                new java.awt.datatransfer.StringSelection(areaLogs.getText());
            java.awt.Toolkit.getDefaultToolkit().getSystemClipboard().setContents(sel, null);
            JOptionPane.showMessageDialog(this, "Log copiado al portapapeles.",
                "Exportar", JOptionPane.INFORMATION_MESSAGE);
        });
        p.add(btnCopiar);
        p.add(Box.createVerticalStrut(12));
        p.add(btnVolver(() -> cl.show(interno, "HOME")));
        return p;
    }

    private void actualizarRanking() {
        ArrayList<Player> ranking = app.getDataStore().getRanking();
        StringBuilder sb = new StringBuilder();
        if (ranking.isEmpty()) { sb.append("  No hay jugadores registrados."); }
        else for (int i = 0; i < ranking.size(); i++)
            sb.append(String.format("  %-5s  %-20s  %d pts%n",
                "#" + (i+1), ranking.get(i).getUsername(), ranking.get(i).getPuntos()));
        areaRanking.setText(sb.toString());
        areaRanking.setCaretPosition(0);
    }

    private void actualizarLogs() {
        Player p = app.getPlayerLoggeado();
        if (p == null) { areaLogs.setText(""); return; }
        ArrayList<LogPartida> logs = app.getDataStore().getLogsDePlayer(p.getUsername());
        StringBuilder sb = new StringBuilder();
        if (logs.isEmpty()) sb.append("  No tienes partidas registradas aun.");
        else for (LogPartida log : logs) sb.append("  ").append(log.toString()).append("\n\n");
        areaLogs.setText(sb.toString());
        areaLogs.setCaretPosition(0);
    }

    public void actualizar() { cl.show(interno, "HOME"); }

    private JPanel panelBase() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(new Color(0xF5F0E8));
        p.setBorder(BorderFactory.createEmptyBorder(24, 50, 24, 50));
        return p;
    }
    private JLabel encabezado(String t) {
        JLabel l = new JLabel(t, SwingConstants.CENTER);
        l.setFont(new Font("Serif", Font.BOLD, 22));
        l.setForeground(new Color(0x4A2000));
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }
    private JButton botonGrande(String t, Color c) {
        JButton b = boton(t, c);
        b.setFont(new Font("Serif", Font.BOLD, 17));
        b.setMaximumSize(new Dimension(340, 52));
        b.setPreferredSize(new Dimension(340, 52));
        return b;
    }
    private JButton boton(String t, Color c) {
        JButton b = new JButton(t);
        b.setFont(new Font("Serif", Font.BOLD, 14));
        b.setBackground(c);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        return b;
    }
    private JButton btnVolver(Runnable r) {
        JButton b = new JButton("VOLVER");
        b.setFont(new Font("Serif", Font.BOLD, 13));
        b.setBackground(new Color(0xBBBBBB));
        b.setForeground(new Color(0x333333));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 22, 8, 22));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.addActionListener(e -> r.run());
        return b;
    }
    private JTextArea areaTexto(int rows) {
        JTextArea ta = new JTextArea(rows, 50);
        ta.setEditable(false);
        ta.setFont(new Font("Monospaced", Font.PLAIN, 13));
        ta.setBackground(Color.WHITE);
        ta.setForeground(new Color(0x2C1810));
        ta.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return ta;
    }
}
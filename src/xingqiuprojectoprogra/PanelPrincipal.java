package xingqiuprojectoprogra;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class PanelPrincipal extends JPanel {

    private final Xiangqi app;
    private JLabel        lblBienvenida;
    private JComboBox<String> cboOponente;
    private JLabel        lblMensaje;

    public PanelPrincipal(Xiangqi app) {
        this.app = app;
        setBackground(new Color(0xF5F0E8));
        setPreferredSize(new Dimension(688, 808));
        setLayout(new BorderLayout());
        construir();
    }

    private void construir() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(0xE8DDD0));
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(0xC4924A)),
            BorderFactory.createEmptyBorder(14, 20, 14, 20)
        ));

        lblBienvenida = new JLabel("Bienvenido", SwingConstants.LEFT);
        lblBienvenida.setFont(new Font("Serif", Font.BOLD, 18));
        lblBienvenida.setForeground(new Color(0x4A2000));

        JButton btnLogout = new JButton("CERRAR SESION");
        btnLogout.setFont(new Font("Serif", Font.BOLD, 13));
        btnLogout.setBackground(new Color(0x888888));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));
        btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> app.logout());

        header.add(lblBienvenida, BorderLayout.WEST);
        header.add(btnLogout,     BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setBackground(new Color(0xF5F0E8));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xC4924A), 2),
            BorderFactory.createEmptyBorder(32, 50, 32, 50)
        ));

        card.add(seccion("JUGAR XIANGQI"));
        card.add(Box.createVerticalStrut(14));

        JLabel lblOp = new JLabel("Seleccionar oponente:");
        lblOp.setFont(new Font("Serif", Font.BOLD, 13));
        lblOp.setForeground(new Color(0x7B5320));
        lblOp.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(lblOp);
        card.add(Box.createVerticalStrut(6));

        cboOponente = new JComboBox<>();
        cboOponente.setFont(new Font("Serif", Font.PLAIN, 14));
        cboOponente.setBackground(new Color(0xFFFBF5));
        cboOponente.setMaximumSize(new Dimension(300, 32));
        cboOponente.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(cboOponente);
        card.add(Box.createVerticalStrut(14));

        JButton btnJugar = boton("NUEVA PARTIDA", new Color(0x7B241C));
        btnJugar.addActionListener(e -> accionJugar());
        card.add(btnJugar);

        card.add(separador());

        card.add(seccion("MI CUENTA"));
        card.add(Box.createVerticalStrut(12));
        JButton btnCuenta = boton("VER MI CUENTA", new Color(0x2D6A8E));
        btnCuenta.addActionListener(e -> app.mostrarCarta(Xiangqi.CARTA_CUENTA));
        card.add(btnCuenta);

        card.add(separador());

        card.add(seccion("REPORTES"));
        card.add(Box.createVerticalStrut(12));
        JButton btnRep = boton("VER REPORTES", new Color(0x4A7FA5));
        btnRep.addActionListener(e -> app.mostrarCarta(Xiangqi.CARTA_REPORTES));
        card.add(btnRep);

        card.add(Box.createVerticalStrut(16));
        lblMensaje = new JLabel(" ", SwingConstants.CENTER);
        lblMensaje.setFont(new Font("Serif", Font.BOLD, 13));
        lblMensaje.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(lblMensaje);

        centro.add(card);
        add(centro, BorderLayout.CENTER);
    }

    private void accionJugar() {
        if (cboOponente.getItemCount() == 0) {
            msg("No hay oponentes disponibles.", false); return;
        }
        String nombre = (String) cboOponente.getSelectedItem();
        Player oponente = app.getDataStore().buscarPlayer(nombre);
        if (oponente == null) { msg("Error al seleccionar oponente.", false); return; }
        lblMensaje.setText(" ");
        app.iniciarPartida(oponente);
    }

    public void actualizar() {
        Player p = app.getPlayerLoggeado();
        if (p != null)
            lblBienvenida.setText("Bienvenido, " + p.getUsername() + "   |   Puntos: " + p.getPuntos());

        cboOponente.removeAllItems();
        ArrayList<Player> activos = app.getDataStore().getPlayersActivos();
        for (Player op : activos)
            if (p != null && !op.getUsername().equals(p.getUsername()))
                cboOponente.addItem(op.getUsername());

        if (lblMensaje != null) lblMensaje.setText(" ");
    }

    private JLabel seccion(String t) {
        JLabel l = new JLabel(t, SwingConstants.CENTER);
        l.setFont(new Font("Serif", Font.BOLD, 16));
        l.setForeground(new Color(0x7B241C));
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    private JButton boton(String t, Color c) {
        JButton b = new JButton(t);
        b.setFont(new Font("Serif", Font.BOLD, 15));
        b.setBackground(c);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        return b;
    }

    private JSeparator separador() {
        JSeparator s = new JSeparator();
        s.setForeground(new Color(0xE0D0B8));
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return s;
    }

    private void msg(String t, boolean ok) {
        lblMensaje.setText(t);
        lblMensaje.setForeground(ok ? new Color(0x1A7A3C) : new Color(0xC0392B));
    }
}
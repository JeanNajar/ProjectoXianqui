package xingqiuprojectoprogra;

import javax.swing.*;
import java.awt.*;

public class PanelCuenta extends JPanel {

    private final Xiangqi    app;
    private final CardLayout cl      = new CardLayout();
    private final JPanel     interno = new JPanel(cl);

    private JLabel         lblUsername, lblPuntos, lblFecha;
    private JLabel         lblHomeMsg;
    private JPasswordField txtPassActual, txtPassNuevo;
    private JLabel         lblCambiarMsg;
    private JPasswordField txtPassEliminar;
    private JLabel         lblEliminarMsg;

    public PanelCuenta(Xiangqi app) {
        this.app = app;
        setBackground(new Color(0xF5F0E8));
        setPreferredSize(new Dimension(688, 808));
        setLayout(new BorderLayout());

        interno.setBackground(new Color(0xF5F0E8));
        interno.add(buildHome(),     "HOME");
        interno.add(buildCambiar(),  "CAMBIAR");
        interno.add(buildEliminar(), "ELIMINAR");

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
        JLabel titulo = new JLabel("MI CUENTA", SwingConstants.LEFT);
        titulo.setFont(new Font("Serif", Font.BOLD, 20));
        titulo.setForeground(new Color(0x4A2000));

        JButton btnMenu = btnSecundario("VOLVER AL MENU");
        btnMenu.addActionListener(e -> app.mostrarCarta(Xiangqi.CARTA_PRINCIPAL));

        h.add(titulo,  BorderLayout.WEST);
        h.add(btnMenu, BorderLayout.EAST);
        return h;
    }

    private JPanel buildHome() {
        JPanel p = panelBase();
        p.add(Box.createVerticalGlue());

        JPanel card = tarjeta();
        card.add(tituloSeccion("INFORMACION DEL JUGADOR"));
        card.add(Box.createVerticalStrut(22));

        lblUsername = dato("Username:       —");
        lblPuntos   = dato("Puntos:         —");
        lblFecha    = dato("Miembro desde:  —");
        card.add(lblUsername); card.add(Box.createVerticalStrut(8));
        card.add(lblPuntos);   card.add(Box.createVerticalStrut(8));
        card.add(lblFecha);

        card.add(Box.createVerticalStrut(28));
        card.add(separador());
        card.add(Box.createVerticalStrut(20));

        JButton btnCambiar = boton("CAMBIAR PASSWORD", new Color(0x2D6A8E));
        btnCambiar.addActionListener(e -> { limpiarCambiar(); cl.show(interno, "CAMBIAR"); });

        JButton btnEliminar = boton("ELIMINAR MI CUENTA", new Color(0x7B241C));
        btnEliminar.addActionListener(e -> { limpiarEliminar(); cl.show(interno, "ELIMINAR"); });

        card.add(btnCambiar); card.add(Box.createVerticalStrut(12)); card.add(btnEliminar);
        card.add(Box.createVerticalStrut(12));
        lblHomeMsg = labelMsg();
        card.add(lblHomeMsg);

        p.add(card);
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JPanel buildCambiar() {
        JPanel p = panelBase();
        p.add(Box.createVerticalGlue());
        p.add(encabezado("CAMBIAR PASSWORD"));
        p.add(Box.createVerticalStrut(24));

        JPanel form = tarjeta();
        form.setMaximumSize(new Dimension(440, 340));
        form.add(campo("Password actual:"));
        form.add(Box.createVerticalStrut(4));
        txtPassActual = campoPass();
        form.add(txtPassActual);
        form.add(Box.createVerticalStrut(16));
        form.add(campo("Nuevo password (exactamente 5 caracteres):"));
        form.add(Box.createVerticalStrut(4));
        txtPassNuevo = campoPass();
        form.add(txtPassNuevo);
        form.add(Box.createVerticalStrut(24));

        JButton btn = boton("GUARDAR CAMBIOS", new Color(0x2D6A8E));
        btn.addActionListener(e -> accionCambiar());
        form.add(btn);
        form.add(Box.createVerticalStrut(10));
        lblCambiarMsg = labelMsg();
        form.add(lblCambiarMsg);

        p.add(form);
        p.add(Box.createVerticalStrut(16));
        p.add(btnVolver(() -> cl.show(interno, "HOME")));
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JPanel buildEliminar() {
        JPanel p = panelBase();
        p.add(Box.createVerticalGlue());
        p.add(encabezado("ELIMINAR MI CUENTA"));
        p.add(Box.createVerticalStrut(8));

        JLabel aviso = new JLabel("Esta accion es permanente y no se puede deshacer.", SwingConstants.CENTER);
        aviso.setFont(new Font("Serif", Font.ITALIC, 14));
        aviso.setForeground(new Color(0xC0392B));
        aviso.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(aviso);
        p.add(Box.createVerticalStrut(24));

        JPanel form = tarjeta();
        form.setMaximumSize(new Dimension(440, 260));
        form.add(campo("Confirma tu password:"));
        form.add(Box.createVerticalStrut(6));
        txtPassEliminar = campoPass();
        form.add(txtPassEliminar);
        form.add(Box.createVerticalStrut(24));

        JButton btn = boton("CONFIRMAR ELIMINACION", new Color(0x7B241C));
        btn.addActionListener(e -> accionEliminar());
        form.add(btn);
        form.add(Box.createVerticalStrut(10));
        lblEliminarMsg = labelMsg();
        form.add(lblEliminarMsg);

        p.add(form);
        p.add(Box.createVerticalStrut(16));
        p.add(btnVolver(() -> cl.show(interno, "HOME")));
        p.add(Box.createVerticalGlue());
        return p;
    }

    private void accionCambiar() {
        Player pl = app.getPlayerLoggeado();
        String actual = new String(txtPassActual.getPassword());
        String nuevo  = new String(txtPassNuevo.getPassword());
        if (actual.isEmpty() || nuevo.isEmpty()) { msg(lblCambiarMsg, "Completa ambos campos.", false); return; }
        String errorPass = validarPassword(nuevo);
        if (errorPass != null) { msg(lblCambiarMsg, errorPass, false); return; }
        if (app.getDataStore().cambiarPassword(pl.getUsername(), actual, nuevo)) {
            msg(lblCambiarMsg, "Password cambiado correctamente.", true);
            limpiarCambiar();
        } else {
            msg(lblCambiarMsg, "Password actual incorrecto.", false);
        }
    }

    /**
     * Valida que el password cumpla todas las reglas:
     *   - Exactamente 5 caracteres
     *   - Al menos una mayúscula
     *   - Al menos una minúscula
     *   - Al menos un dígito
     * Devuelve el mensaje de error, o null si es válido.
     */
    private static String validarPassword(String pass) {
        if (pass.length() != 5)
            return "El password debe tener exactamente 5 caracteres.";
        boolean tieneMayuscula = false;
        boolean tieneMinuscula = false;
        boolean tieneNumero    = false;
        for (char c : pass.toCharArray()) {
            if (Character.isUpperCase(c)) tieneMayuscula = true;
            if (Character.isLowerCase(c)) tieneMinuscula = true;
            if (Character.isDigit(c))     tieneNumero    = true;
        }
        if (!tieneMayuscula) return "El password debe tener al menos una mayuscula.";
        if (!tieneMinuscula) return "El password debe tener al menos una minuscula.";
        if (!tieneNumero)    return "El password debe tener al menos un numero.";
        return null;
    }

    private void accionEliminar() {
        Player pl   = app.getPlayerLoggeado();
        String pass = new String(txtPassEliminar.getPassword());
        int confirm = JOptionPane.showConfirmDialog(this,
            "Seguro que deseas eliminar tu cuenta?", "Confirmar",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        if (app.getDataStore().eliminarPlayer(pl.getUsername(), pass)) {
            app.setPlayerLoggeado(null);
            app.mostrarCarta(Xiangqi.CARTA_INICIO);
        } else {
            msg(lblEliminarMsg, "Password incorrecto.", false);
        }
    }

    public void actualizar() {
        Player p = app.getPlayerLoggeado();
        if (p != null) {
            lblUsername.setText("Username:       " + p.getUsername());
            lblPuntos.setText  ("Puntos:         " + p.getPuntos());
            lblFecha.setText   ("Miembro desde:  " + p.getFechaIngreso());
        }
        if (lblHomeMsg != null) lblHomeMsg.setText(" ");
        limpiarCambiar(); limpiarEliminar();
        cl.show(interno, "HOME");
    }

    private void limpiarCambiar() {
        if (txtPassActual != null) txtPassActual.setText("");
        if (txtPassNuevo  != null) txtPassNuevo.setText("");
        if (lblCambiarMsg != null) lblCambiarMsg.setText(" ");
    }
    private void limpiarEliminar() {
        if (txtPassEliminar != null) txtPassEliminar.setText("");
        if (lblEliminarMsg  != null) lblEliminarMsg.setText(" ");
    }

    private JPanel panelBase() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(new Color(0xF5F0E8));
        p.setBorder(BorderFactory.createEmptyBorder(20, 80, 20, 80));
        return p;
    }
    private JPanel tarjeta() {
        JPanel f = new JPanel();
        f.setLayout(new BoxLayout(f, BoxLayout.Y_AXIS));
        f.setBackground(Color.WHITE);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xC4924A), 2),
            BorderFactory.createEmptyBorder(26, 36, 26, 36)
        ));
        f.setAlignmentX(Component.CENTER_ALIGNMENT);
        return f;
    }
    private JLabel tituloSeccion(String t) {
        JLabel l = new JLabel(t, SwingConstants.CENTER);
        l.setFont(new Font("Serif", Font.BOLD, 16));
        l.setForeground(new Color(0x7B241C));
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }
    private JLabel encabezado(String t) {
        JLabel l = new JLabel(t, SwingConstants.CENTER);
        l.setFont(new Font("Serif", Font.BOLD, 26));
        l.setForeground(new Color(0x4A2000));
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }
    private JLabel dato(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("Monospaced", Font.PLAIN, 14));
        l.setForeground(new Color(0x2C1810));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
    private JLabel campo(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("Serif", Font.BOLD, 13));
        l.setForeground(new Color(0x7B5320));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
    private JPasswordField campoPass() {
        JPasswordField pf = new JPasswordField();
        pf.setFont(new Font("Serif", Font.PLAIN, 15));
        pf.setBackground(new Color(0xFFFBF5));
        pf.setForeground(new Color(0x2C1810));
        pf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xC4924A)),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        pf.setAlignmentX(Component.LEFT_ALIGNMENT);
        pf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        return pf;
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
    private JButton btnSecundario(String t) {
        JButton b = new JButton(t);
        b.setFont(new Font("Serif", Font.BOLD, 13));
        b.setBackground(new Color(0xBBBBBB));
        b.setForeground(new Color(0x333333));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
    private JButton btnVolver(Runnable r) {
        JButton b = btnSecundario("VOLVER");
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.addActionListener(e -> r.run());
        return b;
    }
    private JSeparator separador() {
        JSeparator s = new JSeparator();
        s.setForeground(new Color(0xE0D0B8));
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return s;
    }
    private JLabel labelMsg() {
        JLabel l = new JLabel(" ", SwingConstants.CENTER);
        l.setFont(new Font("Serif", Font.BOLD, 13));
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }
    private void msg(JLabel l, String t, boolean ok) {
        l.setText(t);
        l.setForeground(ok ? new Color(0x1A7A3C) : new Color(0xC0392B));
    }
}
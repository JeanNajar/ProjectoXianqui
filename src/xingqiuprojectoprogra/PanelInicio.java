package xingqiuprojectoprogra;

import javax.swing.*;
import java.awt.*;

public final class PanelInicio extends JPanel {

    private static final Color BG_PANEL       = new Color(0xEDE0CC);
    private static final Color BG_CARD        = new Color(0xFAF4EA);
    private static final Color BORDE_CARD     = new Color(0xA0622A);
    private static final Color COLOR_TITULO   = new Color(0x4B1E0C);
    private static final Color COLOR_SUB      = new Color(0x8B5E2A);
    private static final Color BTN_PRIMARIO   = new Color(0x5C2A0E);
    private static final Color BTN_SECUNDARIO = new Color(0x7A4620);
    private static final Color BTN_NEUTRO     = new Color(0x9E7B55);
    private static final Color COLOR_LABEL    = new Color(0x6B3D1A);
    private static final Color COLOR_OK       = new Color(0x2E6B30);
    private static final Color COLOR_ERR      = new Color(0x8B1A1A);
    private static final Color COLOR_CAMPO    = new Color(0x2C1810);
    private static final Color BG_CAMPO       = new Color(0xFFF8EE);
    private static final Color COLOR_TEXTO_BTN= new Color(0xF5EAD8);

    private final Xiangqi    app;
    private final CardLayout cl      = new CardLayout();
    private final JPanel     interno = new JPanel(cl);

    private JTextField     txtLoginUser;
    private JPasswordField txtLoginPass;
    private JLabel         lblLoginMsg;

    private JTextField     txtRegUser;
    private JPasswordField txtRegPass;
    private JLabel         lblRegMsg;

    public PanelInicio(Xiangqi app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(BG_PANEL);
        setPreferredSize(new Dimension(688, 808));

        interno.setBackground(BG_PANEL);
        interno.add(buildHome(),     "HOME");
        interno.add(buildLogin(),    "LOGIN");
        interno.add(buildRegistro(), "REGISTRO");

        add(interno, BorderLayout.CENTER);
        cl.show(interno, "HOME");
    }

    private JPanel buildHome() {
        JPanel p = panelBase();
        p.add(Box.createVerticalGlue());

        JLabel titulo = new JLabel("XIANGQI", SwingConstants.CENTER);
        titulo.setFont(new Font("Serif", Font.BOLD, 64));
        titulo.setForeground(COLOR_TITULO);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(titulo);

        JLabel sub = new JLabel("Ajedrez Chino", SwingConstants.CENTER);
        sub.setFont(new Font("Serif", Font.ITALIC, 22));
        sub.setForeground(COLOR_SUB);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(sub);

        p.add(Box.createVerticalStrut(60));

        JButton btnLogin = botonGrande("INICIAR SESION", BTN_PRIMARIO);
        btnLogin.addActionListener(e -> { limpiarLogin(); cl.show(interno, "LOGIN"); });

        JButton btnReg = botonGrande("CREAR CUENTA", BTN_SECUNDARIO);
        btnReg.addActionListener(e -> { limpiarRegistro(); cl.show(interno, "REGISTRO"); });

        JButton btnSalir = botonGrande("SALIR", BTN_NEUTRO);
        btnSalir.addActionListener(e -> System.exit(0));

        p.add(btnLogin);
        p.add(Box.createVerticalStrut(14));
        p.add(btnReg);
        p.add(Box.createVerticalStrut(14));
        p.add(btnSalir);
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JPanel buildLogin() {
        JPanel p = panelBase();
        p.add(Box.createVerticalGlue());

        JPanel form = tarjeta();
        form.add(encabezado("INICIAR SESION"));
        form.add(Box.createVerticalStrut(24));

        form.add(labelCampo("Username:"));
        form.add(Box.createVerticalStrut(4));
        txtLoginUser = campoTexto();
        form.add(txtLoginUser);
        form.add(Box.createVerticalStrut(14));
        form.add(labelCampo("Password:"));
        form.add(Box.createVerticalStrut(4));
        txtLoginPass = campoPass();
        form.add(txtLoginPass);
        form.add(Box.createVerticalStrut(24));

        JButton btn = boton("ENTRAR", BTN_PRIMARIO);
        btn.addActionListener(e -> accionLogin());
        form.add(btn);
        form.add(Box.createVerticalStrut(10));
        lblLoginMsg = labelMsg();
        form.add(lblLoginMsg);
        form.add(Box.createVerticalStrut(16));

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(0xD4B896));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        form.add(sep);
        form.add(Box.createVerticalStrut(14));
        form.add(btnVolver(() -> cl.show(interno, "HOME")));

        p.add(form);
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JPanel buildRegistro() {
        JPanel p = panelBase();
        p.add(Box.createVerticalGlue());

        JPanel form = tarjeta();
        form.add(encabezado("CREAR CUENTA"));
        form.add(Box.createVerticalStrut(24));

        form.add(labelCampo("Username (unico):"));
        form.add(Box.createVerticalStrut(4));
        txtRegUser = campoTexto();
        form.add(txtRegUser);
        form.add(Box.createVerticalStrut(14));
        form.add(labelCampo("Password (5 chars):"));
        form.add(Box.createVerticalStrut(4));
        txtRegPass = campoPass();
        form.add(txtRegPass);
        form.add(Box.createVerticalStrut(24));

        JButton btn = boton("CREAR Y ENTRAR", BTN_SECUNDARIO);
        btn.addActionListener(e -> accionRegistro());
        form.add(btn);
        form.add(Box.createVerticalStrut(10));
        lblRegMsg = labelMsg();
        form.add(lblRegMsg);
        form.add(Box.createVerticalStrut(16));

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(0xD4B896));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        form.add(sep);
        form.add(Box.createVerticalStrut(14));
        form.add(btnVolver(() -> cl.show(interno, "HOME")));

        p.add(form);
        p.add(Box.createVerticalGlue());
        return p;
    }

    private void accionLogin() {
        String user = txtLoginUser.getText().trim();
        String pass = new String(txtLoginPass.getPassword()).trim();
        if (user.isEmpty() || pass.isEmpty()) {
            msg(lblLoginMsg, "Completa todos los campos.", false);
            return;
        }
        Player p = app.getDataStore().login(user, pass);
        if (p == null) {
            msg(lblLoginMsg, "Usuario o password incorrecto.", false);
        } else {
            app.setPlayerLoggeado(p);
            limpiarLogin();
            app.mostrarCarta(Xiangqi.CARTA_PRINCIPAL);
        }
    }

    private void accionRegistro() {
        String user = txtRegUser.getText().trim();
        String pass = new String(txtRegPass.getPassword()).trim();
        if (user.isEmpty() || pass.isEmpty()) {
            msg(lblRegMsg, "Completa todos los campos.", false);
            return;
        }
        try {
            app.getDataStore().crearPlayer(user, pass);
            Player p = app.getDataStore().login(user, pass);
            app.setPlayerLoggeado(p);
            limpiarRegistro();
            app.mostrarCarta(Xiangqi.CARTA_PRINCIPAL);
        } catch (PlayerException ex) {
            msg(lblRegMsg, ex.getMessage(), false);
        }
    }

    public void actualizar() { limpiarLogin(); limpiarRegistro(); cl.show(interno, "HOME"); }

    private void limpiarLogin() {
        if (txtLoginUser != null) txtLoginUser.setText("");
        if (txtLoginPass != null) txtLoginPass.setText("");
        if (lblLoginMsg  != null) lblLoginMsg.setText(" ");
    }

    private void limpiarRegistro() {
        if (txtRegUser != null) txtRegUser.setText("");
        if (txtRegPass != null) txtRegPass.setText("");
        if (lblRegMsg  != null) lblRegMsg.setText(" ");
    }

    private JPanel panelBase() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(BG_PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(20, 90, 20, 90));
        return p;
    }

    private JPanel tarjeta() {
        JPanel f = new JPanel();
        f.setLayout(new BoxLayout(f, BoxLayout.Y_AXIS));
        f.setBackground(BG_CARD);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDE_CARD, 2),
            BorderFactory.createEmptyBorder(28, 36, 28, 36)
        ));
        f.setAlignmentX(Component.CENTER_ALIGNMENT);
        f.setMaximumSize(new Dimension(440, 400));
        return f;
    }

    private JLabel encabezado(String t) {
        JLabel l = new JLabel(t, SwingConstants.CENTER);
        l.setFont(new Font("Serif", Font.BOLD, 28));
        l.setForeground(COLOR_TITULO);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return l;
    }

    private JLabel labelCampo(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("Serif", Font.BOLD, 13));
        l.setForeground(COLOR_LABEL);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        return l;
    }

    private JTextField campoTexto() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Serif", Font.PLAIN, 15));
        tf.setBackground(BG_CAMPO);
        tf.setForeground(COLOR_CAMPO);
        tf.setCaretColor(COLOR_TITULO);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDE_CARD),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        tf.setAlignmentX(Component.CENTER_ALIGNMENT);
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        return tf;
    }

    private JPasswordField campoPass() {
        JPasswordField pf = new JPasswordField();
        pf.setFont(new Font("Serif", Font.PLAIN, 15));
        pf.setBackground(BG_CAMPO);
        pf.setForeground(COLOR_CAMPO);
        pf.setCaretColor(COLOR_TITULO);
        pf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDE_CARD),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        pf.setAlignmentX(Component.CENTER_ALIGNMENT);
        pf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        return pf;
    }

    private JButton boton(String t, Color c) {
        JButton b = new JButton(t);
        b.setFont(new Font("Serif", Font.BOLD, 15));
        b.setBackground(c);
        b.setForeground(COLOR_TEXTO_BTN);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        return b;
    }

    private JButton botonGrande(String t, Color c) {
        JButton b = boton(t, c);
        b.setFont(new Font("Serif", Font.BOLD, 18));
        b.setMaximumSize(new Dimension(300, 52));
        b.setPreferredSize(new Dimension(300, 52));
        return b;
    }

    private JButton btnVolver(Runnable r) {
        JButton b = new JButton("VOLVER");
        b.setFont(new Font("Serif", Font.BOLD, 13));
        b.setBackground(BTN_NEUTRO);
        b.setForeground(COLOR_TEXTO_BTN);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 22, 8, 22));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.addActionListener(e -> r.run());
        return b;
    }

    private JLabel labelMsg() {
        JLabel l = new JLabel(" ", SwingConstants.CENTER);
        l.setFont(new Font("Serif", Font.BOLD, 13));
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        return l;
    }

    private void msg(JLabel l, String t, boolean ok) {
        l.setText(t);
        l.setForeground(ok ? COLOR_OK : COLOR_ERR);
    }
}
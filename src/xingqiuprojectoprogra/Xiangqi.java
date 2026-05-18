package xingqiuprojectoprogra;

import javax.swing.*;
import java.awt.*;

public class Xiangqi extends JFrame {

    public static final String CARTA_INICIO     = "INICIO";
    public static final String CARTA_PRINCIPAL  = "PRINCIPAL";
    public static final String CARTA_JUEGO      = "JUEGO";
    public static final String CARTA_CUENTA     = "CUENTA";
    public static final String CARTA_REPORTES   = "REPORTES";

    private final CardLayout  cardLayout  = new CardLayout();
    private final JPanel      contenedor  = new JPanel(cardLayout);

    private final DataStore   dataStore   = DataStoreImpl.getInstance();

    private Player playerLoggeado = null;

    private PanelInicio    panelInicio;
    private PanelPrincipal panelPrincipal;
    private PanelJuego     panelJuego;
    private PanelCuenta    panelCuenta;
    private PanelReportes  panelReportes;

    public Xiangqi() {
        setTitle("象棋  Xiangqi — Ajedrez Chino");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        construirPaneles();

        add(contenedor);
        pack();
        setLocationRelativeTo(null);

        mostrarCarta(CARTA_INICIO);
    }

    private void construirPaneles() {
        panelInicio    = new PanelInicio(this);
        panelPrincipal = new PanelPrincipal(this);
        panelJuego     = new PanelJuego(this);
        panelCuenta    = new PanelCuenta(this);
        panelReportes  = new PanelReportes(this);

        contenedor.add(panelInicio,    CARTA_INICIO);
        contenedor.add(panelPrincipal, CARTA_PRINCIPAL);
        contenedor.add(panelJuego,     CARTA_JUEGO);
        contenedor.add(panelCuenta,    CARTA_CUENTA);
        contenedor.add(panelReportes,  CARTA_REPORTES);
    }

    public void mostrarCarta(String carta) {

        switch (carta) {
            case CARTA_PRINCIPAL: panelPrincipal.actualizar(); break;
            case CARTA_CUENTA:    panelCuenta.actualizar();    break;
            case CARTA_REPORTES:  panelReportes.actualizar();  break;
            case CARTA_INICIO:    panelInicio.actualizar();    break;
        }
        cardLayout.show(contenedor, carta);
        pack();
    }

    public DataStore getDataStore() { return dataStore; }

    public Player getPlayerLoggeado()          { return playerLoggeado; }

    public void setPlayerLoggeado(Player p)    { this.playerLoggeado = p; }

    public void logout() {
        playerLoggeado = null;
        mostrarCarta(CARTA_INICIO);
    }

    public void iniciarPartida(Player oponente) {
        panelJuego.iniciarPartida(playerLoggeado, oponente);
        mostrarCarta(CARTA_JUEGO);
    }

    public static void updateLabel(JLabel lbl, GameState g) {
        if (g.gameOver) {
            lbl.setText(g.ganadorNombre != null ? g.ganadorNombre + " GANA " : "¡JUEGO TERMINADO!");
            lbl.setForeground(new Color(0xF1C40F));
        } else {
            String turno = g.redTurn ? "ROJO " : "NEGRO ";
            lbl.setText("Turno: " + turno);
            lbl.setForeground(g.redTurn ? new Color(0xE74C3C) : new Color(0x8AB4D4));
        }
    }
}
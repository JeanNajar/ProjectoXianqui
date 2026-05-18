package xingqiuprojectoprogra;

public class Player extends Usuario {

    private int puntos;
    private int partidasJugadas;
    private int partidasGanadas;
    private int partidasPerdidas;

    public Player(String username, String password) {
        super(username, password);
        this.puntos          = 0;
        this.partidasJugadas  = 0;
        this.partidasGanadas  = 0;
        this.partidasPerdidas = 0;
    }

    public int getPuntos()          { return puntos; }
    public int getPartidasJugadas() { return partidasJugadas; }
    public int getPartidasGanadas() { return partidasGanadas; }
    public int getPartidasPerdidas(){ return partidasPerdidas; }

    public void sumarPuntos(int n)     { this.puntos += n; }
    public void sumarPartidaJugada()   { this.partidasJugadas++; }
    public void sumarPartidaGanada()   { this.partidasGanadas++; }
    public void sumarPartidaPerdida()  { this.partidasPerdidas++; }

    @Override
    public String toString() {
        return getUsername() + " | Puntos: " + puntos + " | Ingreso: " + getFechaIngreso();
    }
}
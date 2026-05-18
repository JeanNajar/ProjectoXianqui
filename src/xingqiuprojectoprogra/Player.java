package xingqiuprojectoprogra;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Player {

    private String        username;
    private String        password;
    private int           puntos;
    private String        fechaIngreso;
    private boolean       activo;

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public Player(String username, String password) {
        this.username    = username;
        this.password    = password;
        this.puntos      = 0;
        this.fechaIngreso = LocalDateTime.now().format(FMT);
        this.activo      = true;
    }

    public String  getUsername()    { return username; }
    public String  getPassword()    { return password; }
    public int     getPuntos()      { return puntos; }
    public String  getFechaIngreso(){ return fechaIngreso; }
    public boolean isActivo()       { return activo; }

    public void setPassword(String p) { this.password = p; }
    public void setActivo(boolean a)  { this.activo = a; }

    public void sumarPuntos(int n) { this.puntos += n; }

    @Override
    public String toString() {
        return username + " | Puntos: " + puntos + " | Ingreso: " + fechaIngreso;
    }
}
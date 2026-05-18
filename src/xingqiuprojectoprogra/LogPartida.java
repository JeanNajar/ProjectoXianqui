package xingqiuprojectoprogra;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LogPartida {

    private final String jugador1;    
    private final String jugador2;    
    private final String ganador;     
    private final String resultado;   
    private final String fecha;

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public LogPartida(String jugador1, String jugador2,
                      String ganador, boolean porRetiro) {
        this.jugador1 = jugador1;
        this.jugador2 = jugador2;
        this.ganador  = ganador;
        this.fecha    = LocalDateTime.now().format(FMT);

        String perdedor = ganador.equals(jugador1) ? jugador2 : jugador1;
        if (porRetiro) {
            this.resultado = perdedor + " SE HA RETIRADO — " +
                             ganador + " GANA 3 PUNTOS";
        } else {
            this.resultado = ganador + " VENCIÓ A " + perdedor +
                             " — FELICIDADES, HAS GANADO 3 PUNTOS";
        }
    }

    public String getJugador1()  { return jugador1; }
    public String getJugador2()  { return jugador2; }
    public String getGanador()   { return ganador; }
    public String getResultado() { return resultado; }
    public String getFecha()     { return fecha; }

    public boolean involucra(String username) {
        return jugador1.equals(username) || jugador2.equals(username);
    }

    @Override
    public String toString() {
        return "[" + fecha + "]  " + resultado;
    }
}
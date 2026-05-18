package xingqiuprojectoprogra;

import java.util.ArrayList;

public interface DataStore {

    boolean crearPlayer(String username, String password);

    Player buscarPlayer(String username);

    Player login(String username, String password);

    boolean cambiarPassword(String username, String passwordActual, String nuevo);

    boolean eliminarPlayer(String username, String password);

    ArrayList<Player> getRanking();

    void registrarVictoria(String usernameGanador);

    void guardarLog(LogPartida log);

    ArrayList<LogPartida> getLogsDePlayer(String username);

    ArrayList<Player> getPlayersActivos();
}
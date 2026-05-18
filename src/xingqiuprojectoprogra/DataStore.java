package xingqiuprojectoprogra;

import java.util.ArrayList;

public interface DataStore {

    void crearPlayer(String username, String password) throws PlayerException;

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
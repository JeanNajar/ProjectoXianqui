package xingqiuprojectoprogra;

import java.util.ArrayList;

public final class DataStoreImpl implements DataStore {

    private static DataStoreImpl instancia;

    public static DataStoreImpl getInstance() {
        if (instancia == null) {
            instancia = new DataStoreImpl();
        }
        return instancia;
    }

    private final ArrayList<Player> players = new ArrayList<>();
    private final ArrayList<LogPartida> logs = new ArrayList<>();

    private DataStoreImpl() {}

    @Override
    public final void crearPlayer(String username, String password) throws PlayerException {
        String errorPass = validarPassword(password);
        if (errorPass != null) {
            throw new PlayerException(PlayerException.Tipo.PASSWORD_INVALIDO, errorPass);
        }
        if (buscarPlayerRecursivo(username, 0) != null) {
            throw new PlayerException(PlayerException.Tipo.USERNAME_EXISTE, "El username ya existe.");
        }
        players.add(new Player(username, password));
    }

    @Override
    public final Player buscarPlayer(String username) {
        return buscarPlayerRecursivo(username, 0);
    }

    @Override
    public final Player login(String username, String password) {
        Player p = buscarPlayerRecursivo(username, 0);
        if (p == null || !p.isActivo()) return null;
        if (!p.getPassword().equals(password)) return null;
        return p;
    }

    @Override
    public final boolean cambiarPassword(String username, String passwordActual, String nuevo) {
        Player p = buscarPlayerRecursivo(username, 0);
        if (p == null) return false;
        if (!p.getPassword().equals(passwordActual)) return false;
        p.setPassword(nuevo);
        return true;
    }

    @Override
    public final boolean eliminarPlayer(String username, String password) {
        Player p = buscarPlayerRecursivo(username, 0);
        if (p == null) return false;
        if (!p.getPassword().equals(password)) return false;
        p.setActivo(false);
        return true;
    }

    @Override
    public final ArrayList<Player> getRanking() {
        ArrayList<Player> activos = new ArrayList<>();
        for (Player p : players) {
            if (p.isActivo()) activos.add(p);
        }
        ordenarPorPuntosRecursivo(activos, 0);
        return activos;
    }

    @Override
    public final void registrarVictoria(String usernameGanador) {
        Player p = buscarPlayerRecursivo(usernameGanador, 0);
        if (p != null) p.sumarPuntos(3);
    }

    @Override
    public final ArrayList<Player> getPlayersActivos() {
        ArrayList<Player> activos = new ArrayList<>();
        for (Player p : players) {
            if (p.isActivo()) activos.add(p);
        }
        return activos;
    }

    @Override
    public final void guardarLog(LogPartida log) {
        logs.add(0, log);
    }

    @Override
    public final ArrayList<LogPartida> getLogsDePlayer(String username) {
        ArrayList<LogPartida> resultado = new ArrayList<>();
        filtrarLogsRecursivo(username, 0, resultado);
        return resultado;
    }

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

    private Player buscarPlayerRecursivo(String username, int indice) {
        if (indice >= players.size()) return null;
        if (players.get(indice).getUsername().equals(username)) return players.get(indice);
        return buscarPlayerRecursivo(username, indice + 1);
    }

    private void filtrarLogsRecursivo(String username, int indice, ArrayList<LogPartida> resultado) {
        if (indice >= logs.size()) return;
        LogPartida log = logs.get(indice);
        if (log.involucra(username)) resultado.add(log);
        filtrarLogsRecursivo(username, indice + 1, resultado);
    }

    private void ordenarPorPuntosRecursivo(ArrayList<Player> lista, int pasada) {
        if (pasada >= lista.size() - 1) return;
        for (int i = 0; i < lista.size() - 1 - pasada; i++) {
            if (lista.get(i).getPuntos() < lista.get(i + 1).getPuntos()) {
                Player tmp = lista.get(i);
                lista.set(i, lista.get(i + 1));
                lista.set(i + 1, tmp);
            }
        }
        ordenarPorPuntosRecursivo(lista, pasada + 1);
    }
}
package xingqiuprojectoprogra;

public class PlayerException extends Exception {

    public enum Tipo {
        USERNAME_EXISTE,
        PASSWORD_INVALIDO
    }

    private final Tipo tipo;

    public PlayerException(Tipo tipo, String mensaje) {
        super(mensaje);
        this.tipo = tipo;
    }

    public Tipo getTipo() {
        return tipo;
    }
}
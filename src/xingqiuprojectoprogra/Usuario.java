package xingqiuprojectoprogra;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Usuario {

    private String  user;
    private String  password;
    private boolean activo;
    private String  fechaIngreso;

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public Usuario(String user, String password) {
        this.user         = user;
        this.password     = password;
        this.activo       = true;
        this.fechaIngreso = LocalDateTime.now().format(FMT);
    }

    public String  getUsername()     { return user; }
    public String  getPassword()     { return password; }
    public boolean isActivo()        { return activo; }
    public String  getFechaIngreso() { return fechaIngreso; }

    public void setPassword(String password) { this.password = password; }
    public void setActivo(boolean activo)    { this.activo = activo; }

    @Override
    public String toString() {
        return user + " | Ingreso: " + fechaIngreso;
    }
}
package ec.edu.monster.modelo;

/** Tipo de usuario del login único (RF-01): el servidor lo recibe como CAJERO o CLIENTE. */
public enum TipoUsuario {
    CAJERO("Cajero", "Ej. MONSTER"),
    CLIENTE("Cliente", "Ej. juan");

    private final String nombreVisible;
    private final String ejemploUsuario;

    TipoUsuario(String nombreVisible, String ejemploUsuario) {
        this.nombreVisible = nombreVisible;
        this.ejemploUsuario = ejemploUsuario;
    }

    public String getNombreVisible() {
        return nombreVisible;
    }

    public String getEjemploUsuario() {
        return ejemploUsuario;
    }
}

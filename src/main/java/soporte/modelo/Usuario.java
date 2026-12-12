package soporte.modelo;

/** Usuario que intenta usar el documento. */
public record Usuario(String nombre, Rol rol) {

    @Override
    public String toString() {
        return nombre + " (" + rol + ")";
    }
}

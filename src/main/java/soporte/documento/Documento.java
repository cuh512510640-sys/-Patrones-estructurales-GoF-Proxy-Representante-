package soporte.documento;

import soporte.modelo.Usuario;

/**
 * SUJETO (interfaz común).
 * La implementan el documento real y el proxy. El cliente solo conoce esta interfaz.
 */
public interface Documento {

    String obtenerTitulo();

    /** Devuelve el contenido del documento. */
    String leer(Usuario usuario);

    /** Agrega una nota al final del documento. */
    void agregarNota(Usuario usuario, String nota);
}

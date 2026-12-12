package soporte.excepcion;

import soporte.modelo.Operacion;
import soporte.modelo.Usuario;

/** Se lanza cuando la política de acceso no permite la operación. */
public class AccesoDenegadoException extends RuntimeException {

    public AccesoDenegadoException(Usuario usuario, Operacion operacion, String documento) {
        super("Acceso DENEGADO: " + usuario + " no tiene permiso para " + operacion + " en \"" + documento + "\"");
    }
}

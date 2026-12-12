package soporte.proxy;

import soporte.documento.Documento;
import soporte.documento.ManualServidores;
import soporte.excepcion.AccesoDenegadoException;
import soporte.modelo.Operacion;
import soporte.modelo.Usuario;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * PROXY de protección + virtual.
 *
 * Implementa la MISMA interfaz que el documento real. En cada operación:
 *  1. Verifica el permiso con la {@link PoliticaAcceso} (proxy de PROTECCIÓN).
 *  2. Si se deniega → registra el intento y lanza {@link AccesoDenegadoException}.
 *     El documento real NO se crea.
 *  3. Si se autoriza y el real aún no existe → lo crea en ese momento (proxy VIRTUAL,
 *     carga diferida). Si ya existe → lo REUTILIZA.
 *  4. Delega la operación en el documento real.
 *  5. Registra el acceso en la bitácora de auditoría.
 */
public class ProxyDocumento implements Documento {

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final String titulo;
    private final PoliticaAcceso politica;
    private ManualServidores real;                       // null hasta que se necesite
    private final List<String> bitacora = new ArrayList<>();

    public ProxyDocumento(String titulo, PoliticaAcceso politica) {
        this.titulo = titulo;
        this.politica = politica;
    }

    /** El título se responde sin cargar el documento real. */
    @Override
    public String obtenerTitulo() {
        return titulo;
    }

    @Override
    public String leer(Usuario usuario) {
        verificarAcceso(usuario, Operacion.LEER);
        return obtenerReal().leer(usuario);                  // delega
    }

    @Override
    public void agregarNota(Usuario usuario, String nota) {
        verificarAcceso(usuario, Operacion.AGREGAR_NOTA);
        obtenerReal().agregarNota(usuario, nota);            // delega
    }

    private void verificarAcceso(Usuario usuario, Operacion operacion) {
        boolean permitido = usuario != null && politica.estaPermitido(usuario.rol(), operacion);
        registrar(usuario, operacion, permitido);
        if (!permitido) {
            throw new AccesoDenegadoException(usuario, operacion, titulo);
        }
    }

    /** Carga diferida: crea el real solo la primera vez que se autoriza una operación. */
    private ManualServidores obtenerReal() {
        if (real == null) {
            System.out.println("      [Proxy] Primer acceso autorizado → se crea el documento real");
            real = new ManualServidores(titulo);
        } else {
            System.out.println("      [Proxy] Documento ya cargado → se REUTILIZA");
        }
        return real;
    }

    private void registrar(Usuario usuario, Operacion operacion, boolean permitido) {
        bitacora.add(String.format("[%s] %-28s %-13s %s", LocalTime.now().format(HORA),
                usuario, operacion, permitido ? "PERMITIDO" : "DENEGADO"));
    }

    public boolean documentoRealCargado() {
        return real != null;
    }

    public List<String> obtenerBitacora() {
        return Collections.unmodifiableList(bitacora);
    }
}

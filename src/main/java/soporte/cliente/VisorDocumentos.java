package soporte.cliente;

import soporte.documento.Documento;
import soporte.excepcion.AccesoDenegadoException;
import soporte.modelo.Usuario;

/**
 * CLIENTE: pantalla del sistema que muestra documentos.
 * Solo depende de la interfaz {@link Documento}; no sabe si habla con el proxy o con el real.
 */
public class VisorDocumentos {

    private final Documento documento;

    public VisorDocumentos(Documento documento) {
        this.documento = documento;
    }

    public void abrir(Usuario usuario) {
        System.out.println("  ▶ " + usuario + " abre \"" + documento.obtenerTitulo() + "\"");
        long inicio = System.nanoTime();
        try {
            String contenido = documento.leer(usuario);
            System.out.println("    ✔ Permitido (" + (System.nanoTime() - inicio) / 1_000_000 + " ms):");
            contenido.lines().forEach(linea -> System.out.println("       " + linea));
        } catch (AccesoDenegadoException e) {
            System.out.println("    ✘ " + e.getMessage());
        }
    }

    public void anotar(Usuario usuario, String nota) {
        System.out.println("  ▶ " + usuario + " intenta agregar la nota: \"" + nota + "\"");
        try {
            documento.agregarNota(usuario, nota);
            System.out.println("    ✔ Nota agregada");
        } catch (AccesoDenegadoException e) {
            System.out.println("    ✘ " + e.getMessage());
        }
    }
}

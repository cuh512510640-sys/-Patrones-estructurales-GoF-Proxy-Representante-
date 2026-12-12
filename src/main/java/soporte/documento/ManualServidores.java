package soporte.documento;

import soporte.modelo.Usuario;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * SUJETO REAL: el documento confidencial.
 *
 * Crearlo es COSTOSO: se descarga del servidor de archivos, se descifra y se
 * le da formato (simulado con una pausa de 1.2 s). No sabe nada de permisos:
 * de eso se encarga el proxy.
 */
public class ManualServidores implements Documento {

    private static final AtomicInteger cargas = new AtomicInteger();

    private final String titulo;
    private final List<String> lineas = new ArrayList<>();

    public ManualServidores(String titulo) {
        this.titulo = titulo;
        int numero = cargas.incrementAndGet();
        System.out.println("      >>> [Real] CARGANDO \"" + titulo + "\" (descarga + descifrado... costoso) carga #" + numero);
        try {
            Thread.sleep(1200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        lineas.add("1. Servidor LAB-1: 10.10.1.10, imagen Windows 11 Edu, reinicio programado 23:00.");
        lineas.add("2. Servidor LAB-5: 10.10.5.10, Ubuntu 24.04, acceso SSH solo desde la red de soporte.");
        lineas.add("3. Respaldo de imágenes: cada viernes en el NAS del área de sistemas.");
    }

    @Override
    public String obtenerTitulo() {
        return titulo;
    }

    @Override
    public String leer(Usuario usuario) {
        return String.join("\n", lineas);
    }

    @Override
    public void agregarNota(Usuario usuario, String nota) {
        lineas.add((lineas.size() + 1) + ". [Nota de " + usuario.nombre() + "] " + nota);
    }

    public static int obtenerTotalCargas() {
        return cargas.get();
    }
}

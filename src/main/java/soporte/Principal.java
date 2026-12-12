package soporte;

import soporte.cliente.VisorDocumentos;
import soporte.documento.Documento;
import soporte.documento.ManualServidores;
import soporte.modelo.Operacion;
import soporte.modelo.Rol;
import soporte.modelo.Usuario;
import soporte.proxy.PoliticaAcceso;
import soporte.proxy.ProxyDocumento;

/**
 * Punto de entrada: solicitudes permitidas y denegadas, carga diferida,
 * reutilización, bitácora y el riesgo de una política mal definida.
 */
public class Principal {

    public static void main(String[] args) {
        System.out.println("=== Sistema de Gestión de Soporte Técnico - Patrón Proxy ===\n");

        Usuario alumno = new Usuario("Pedro Gómez", Rol.ALUMNO);
        Usuario tecnico = new Usuario("Carlos Ruiz", Rol.TECNICO);
        Usuario admin = new Usuario("Laura Méndez", Rol.ADMINISTRADOR);

        PoliticaAcceso politica = PoliticaAcceso.politicaSoporte();
        ProxyDocumento proxy = new ProxyDocumento("Manual de configuración de servidores", politica);
        Documento documento = proxy;                         // el cliente solo ve la interfaz
        VisorDocumentos visor = new VisorDocumentos(documento);

        System.out.println("[1] Se crea el proxy. Política: " + politica);
        System.out.println("    ¿Documento real cargado? " + proxy.documentoRealCargado()
                + " | Título (sin cargar): \"" + documento.obtenerTitulo() + "\"\n");

        System.out.println("[2] Solicitud DENEGADA: un alumno intenta leer");
        visor.abrir(alumno);
        System.out.println("    ¿Documento real cargado? " + proxy.documentoRealCargado()
                + " → no se gastó en cargarlo para alguien sin permiso\n");

        System.out.println("[3] Solicitud PERMITIDA: primer acceso autorizado → carga diferida");
        visor.abrir(tecnico);
        System.out.println();

        System.out.println("[4] Segunda lectura autorizada → REUTILIZACIÓN (sin volver a cargar)");
        visor.abrir(admin);
        System.out.println();

        System.out.println("[5] Operación con regla más estricta: agregar nota (solo ADMINISTRADOR)");
        visor.anotar(tecnico, "Cambiar contraseña del servidor LAB-5");
        visor.anotar(admin, "LAB-3 migra a Windows 11 el 15 de enero.");
        visor.abrir(tecnico);
        System.out.println("    Cargas del documento real en total: " + ManualServidores.obtenerTotalCargas() + "\n");

        System.out.println("[6] Bitácora de auditoría centralizada en el proxy");
        proxy.obtenerBitacora().forEach(registro -> System.out.println("    " + registro));
        System.out.println();

        System.out.println("[7] Riesgo: política MAL definida (se permitió AGREGAR_NOTA a todos los roles)");
        PoliticaAcceso politicaMala = new PoliticaAcceso()
                .permitir(Operacion.LEER, Rol.TECNICO, Rol.ADMINISTRADOR)
                .permitir(Operacion.AGREGAR_NOTA, Rol.values());
        VisorDocumentos visorInseguro = new VisorDocumentos(
                new ProxyDocumento("Manual de configuración de servidores (copia)", politicaMala));
        visorInseguro.anotar(alumno, "Borrar la configuración del LAB-1");
        System.out.println("    ⚠ El proxy obedeció la política: un ALUMNO pudo modificar un documento confidencial.");
        System.out.println("      El proxy solo es tan seguro como la regla que aplica.");
    }
}

package soporte.proxy;

import soporte.modelo.Operacion;
import soporte.modelo.Rol;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Regla de acceso que aplica el proxy: qué roles pueden hacer cada operación.
 * Por defecto todo está PROHIBIDO; solo se permite lo que se declara.
 */
public class PoliticaAcceso {

    private final Map<Operacion, Set<Rol>> permisos = new EnumMap<>(Operacion.class);

    public PoliticaAcceso permitir(Operacion operacion, Rol... roles) {
        permisos.computeIfAbsent(operacion, o -> EnumSet.noneOf(Rol.class)).addAll(Set.of(roles));
        return this;
    }

    public boolean estaPermitido(Rol rol, Operacion operacion) {
        return permisos.getOrDefault(operacion, Set.of()).contains(rol);
    }

    /** Política correcta del área de soporte. */
    public static PoliticaAcceso politicaSoporte() {
        return new PoliticaAcceso()
                .permitir(Operacion.LEER, Rol.TECNICO, Rol.ADMINISTRADOR)
                .permitir(Operacion.AGREGAR_NOTA, Rol.ADMINISTRADOR);
    }

    @Override
    public String toString() {
        return permisos.toString();
    }
}

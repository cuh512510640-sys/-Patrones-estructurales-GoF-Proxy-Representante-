# Proxy — Acceso controlado a un documento confidencial

Implementación en Java del patrón estructural **Proxy (GoF)** en el **Sistema de Gestión de Soporte Técnico para Laboratorios de Informática**. Controla el acceso al **Manual de configuración de servidores**, un documento **confidencial** y **costoso de cargar**.

---

## 1. Problema

El área de soporte tiene un **Manual de configuración de servidores** con IPs, imágenes del sistema operativo, horarios de reinicio y ubicación de los respaldos. Este documento:

- Es **confidencial**: los alumnos no deben verlo, los técnicos pueden leerlo y solo los administradores pueden modificarlo.
- Es **costoso de cargar**: se descarga del servidor de archivos y se descifra, lo que tarda alrededor de 1.2 s.

Si cada pantalla del sistema abriera el documento directamente, habría dos problemas:
- Habría que **repetir** la revisión de permisos en todas partes, con riesgo de olvidarla en alguna.
- El documento se cargaría **aunque el usuario no tuviera permiso**, o se volvería a cargar en cada lectura.

## 2. Caso de uso: «Consultar o anotar el manual de servidores»

| Elemento | Descripción |
|---|---|
| Actores | Alumno, técnico y administrador |
| Flujo principal | 1. El usuario abre el manual desde el visor. 2. El visor llama a `leer(usuario)` sobre la **interfaz** `Documento`. 3. El **proxy** revisa la política: ¿el rol puede hacer esa operación? 4. Si se permite y el documento real todavía no existe, el proxy **lo crea**; si ya existe, **lo reutiliza**. 5. El proxy **delega** la operación al documento real y registra el acceso en la bitácora. |
| Flujo alterno | Si el rol no tiene permiso, el proxy registra el intento como DENEGADO y lanza `AccesoDenegadoException`. **El documento real no se crea.** |
| Resultado | Solo los usuarios autorizados ven o modifican el documento, que se carga una sola vez. |

### Política de acceso

| Operación | ALUMNO | TÉCNICO | ADMINISTRADOR |
|---|---|---|---|
| `LEER` | ✘ | ✔ | ✔ |
| `AGREGAR_NOTA` | ✘ | ✘ | ✔ |

Por defecto todo está **prohibido**. Solo se permite lo que se declara explícitamente en `PoliticaAcceso.politicaSoporte()`.

## 3. Patrón aplicado: Proxy

**Definición:** proporciona un **representante** (sustituto) de otro objeto para **controlar el acceso** a él. El proxy implementa la **misma interfaz** que el objeto real, así que el cliente no nota la diferencia.

Este proxy combina dos tipos:
- **Proxy de protección:** revisa permisos antes de delegar.
- **Proxy virtual:** crea el objeto costoso solo cuando se necesita (carga diferida) y lo reutiliza después.

### Identificación de roles

| Rol GoF | Clase del proyecto | Carpeta |
|---|---|---|
| **Sujeto** (interfaz común) | `Documento` | `documento/` |
| **Sujeto real** | `ManualServidores` (costoso; no sabe nada de permisos) | `documento/` |
| **Proxy** | `ProxyDocumento` | `proxy/` |
| Regla de acceso | `PoliticaAcceso` | `proxy/` |
| **Cliente** | `VisorDocumentos` (solo conoce `Documento`) | `cliente/` |
| Datos | `Usuario`, `Rol`, `Operacion` | `modelo/` |
| Acceso denegado | `AccesoDenegadoException` | `excepcion/` |

### Qué hace el proxy en cada operación

```java
@Override
public String leer(Usuario usuario) {
    verificarAcceso(usuario, Operacion.LEER);   // 1. regla de acceso (+ bitácora)
    return obtenerReal().leer(usuario);         // 2. crea o reutiliza el real, y 3. DELEGA
}

private ManualServidores obtenerReal() {
    if (real == null) {
        real = new ManualServidores(titulo);    // carga diferida: solo si se autorizó
    }
    return real;                                // reutilización en lecturas posteriores
}
```

`obtenerTitulo()` responde **sin cargar** el documento real, porque el proxy ya conoce el título.

### Control que centraliza el proxy

Todo pasa por un **único punto**, en lugar de estar repartido en cada pantalla:

| Control | Cómo lo hace el proxy |
|---|---|
| **Autorización** | Consulta `PoliticaAcceso` antes de **cualquier** operación. Ninguna llamada llega al real sin pasar por ahí. |
| **Carga diferida** | No crea `ManualServidores` hasta el primer acceso **autorizado**. Un acceso denegado no gasta recursos. |
| **Reutilización** | Guarda la instancia real y la usa en las siguientes lecturas: 1 carga en lugar de una por lectura. |
| **Auditoría** | Registra en la bitácora quién intentó qué y si se permitió o se denegó. |
| **Transparencia** | El cliente usa `Documento`; se puede cambiar el proxy por el real (o al revés) sin tocar el `VisorDocumentos`. |

El `ManualServidores` queda **simple**: solo sabe leer y agregar notas, sin código de seguridad.

### Costo de la capa adicional

- **Más clases e indirección.** Cada llamada pasa por `ProxyDocumento` antes de llegar al documento real. Para entender qué ocurre hay que revisar el proxy, la política y el real.
- **Retraso en el primer uso.** El primer usuario autorizado paga la carga completa (~1.2 s). Si eso no es aceptable, habría que precargar el documento, lo que va contra la carga diferida.
- **Mantener la interfaz sincronizada.** Si `Documento` gana un método nuevo, hay que implementarlo en el real **y** en el proxy. Si se olvida la verificación en el método nuevo del proxy, ese método queda **sin protección**.
- **Estado compartido.** El proxy guarda el real y la bitácora. Si varios hilos lo usaran al mismo tiempo, habría que sincronizar la creación para no cargar dos veces.
- **Falsa sensación de seguridad.** Si alguien obtiene una referencia directa a `ManualServidores` (sin pasar por el proxy), se salta todos los controles.

### Costo de una política mal definida

El proxy **obedece** a la política; **no sabe** si la política es correcta. La parte [7] de la ejecución lo demuestra: con una política que permite `AGREGAR_NOTA` a **todos los roles**, un **alumno** pudo modificar el documento confidencial, y el proxy lo dejó pasar sin error.

Una política mal definida puede:
- **Abrir de más:** dar acceso a quien no debe, como en el ejemplo, lo que causa fugas o cambios indebidos.
- **Cerrar de más:** bloquear a quien sí necesita el documento; por ejemplo, olvidar al TÉCNICO en `LEER` deja a soporte sin manual en una emergencia.
- **Ser difícil de auditar** si las reglas están repartidas o escritas de forma confusa.

Por eso la política se definió como **«todo prohibido salvo lo declarado»** y en un solo método (`politicaSoporte()`), fácil de revisar.

## 4. Estructura de carpetas

```
-Patrones-estructurales-GoF-Proxy-Representante-/
├── pom.xml                          # Configuración Maven (Java 17), opcional
├── README.md                        # Este documento
├── .gitignore
├── src/main/java/soporte/
│   ├── Principal.java               # Demostración: denegado, permitido, carga diferida, reutilización, bitácora, política mala
│   ├── documento/
│   │   ├── Documento.java               # SUJETO (interfaz común)
│   │   └── ManualServidores.java        # SUJETO REAL (costoso)
│   ├── proxy/
│   │   ├── ProxyDocumento.java          # PROXY (protección + virtual)
│   │   └── PoliticaAcceso.java          # Regla de acceso por rol y operación
│   ├── cliente/
│   │   └── VisorDocumentos.java         # CLIENTE (solo usa Documento)
│   ├── modelo/
│   │   ├── Usuario.java
│   │   ├── Rol.java
│   │   └── Operacion.java
│   └── excepcion/
│       └── AccesoDenegadoException.java
└── docs/
    ├── flujo_agentico.md            # Flujo de trabajo asistido por IA
    ├── infografia_patron.png        # Infografía del patrón
    └── uml/
        ├── diagrama_clases.svg      # Diagrama de clases con los roles del patrón
        └── diagrama_secuencia.svg   # Diagrama de secuencia del caso de uso
```

## 5. Requisitos

- **Java JDK 17** o superior (probado con OpenJDK 21).
- Opcional: **Apache Maven 3.8+**. El proyecto no tiene dependencias externas.

## 6. Instrucciones para ejecutar

Clonar el repositorio:

```bash
git clone https://github.com/cuh512510640-sys/-Patrones-estructurales-GoF-Proxy-Representante-.git
cd -- -Patrones-estructurales-GoF-Proxy-Representante-
```

**Opción A: solo con el JDK**

Linux / macOS / Git Bash:
```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out soporte.Principal
```

Windows (PowerShell):
```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out soporte.Principal
```

**Opción B: con Maven**
```bash
mvn compile
java -cp target/classes soporte.Principal
```

> En Windows, si los acentos o los símbolos se ven mal, ejecute antes `chcp 65001`
> o use `java -Dstdout.encoding=UTF-8 -cp out soporte.Principal`.

### Resultado de la ejecución

(Los tiempos y las horas de la bitácora pueden variar.)

```
=== Sistema de Gestión de Soporte Técnico - Patrón Proxy ===

[1] Se crea el proxy. Política: {LEER=[TECNICO, ADMINISTRADOR], AGREGAR_NOTA=[ADMINISTRADOR]}
    ¿Documento real cargado? false | Título (sin cargar): "Manual de configuración de servidores"

[2] Solicitud DENEGADA: un alumno intenta leer
  ▶ Pedro Gómez (ALUMNO) abre "Manual de configuración de servidores"
    ✘ Acceso DENEGADO: Pedro Gómez (ALUMNO) no tiene permiso para LEER en "Manual de configuración de servidores"
    ¿Documento real cargado? false → no se gastó en cargarlo para alguien sin permiso

[3] Solicitud PERMITIDA: primer acceso autorizado → carga diferida
  ▶ Carlos Ruiz (TECNICO) abre "Manual de configuración de servidores"
      [Proxy] Primer acceso autorizado → se crea el documento real
      >>> [Real] CARGANDO "Manual de configuración de servidores" (descarga + descifrado... costoso) carga #1
    ✔ Permitido (1204 ms):
       1. Servidor LAB-1: 10.10.1.10, imagen Windows 11 Edu, reinicio programado 23:00.
       2. Servidor LAB-5: 10.10.5.10, Ubuntu 24.04, acceso SSH solo desde la red de soporte.
       3. Respaldo de imágenes: cada viernes en el NAS del área de sistemas.

[4] Segunda lectura autorizada → REUTILIZACIÓN (sin volver a cargar)
  ▶ Laura Méndez (ADMINISTRADOR) abre "Manual de configuración de servidores"
      [Proxy] Documento ya cargado → se REUTILIZA
    ✔ Permitido (0 ms):
       1. Servidor LAB-1: 10.10.1.10, imagen Windows 11 Edu, reinicio programado 23:00.
       2. Servidor LAB-5: 10.10.5.10, Ubuntu 24.04, acceso SSH solo desde la red de soporte.
       3. Respaldo de imágenes: cada viernes en el NAS del área de sistemas.

[5] Operación con regla más estricta: agregar nota (solo ADMINISTRADOR)
  ▶ Carlos Ruiz (TECNICO) intenta agregar la nota: "Cambiar contraseña del servidor LAB-5"
    ✘ Acceso DENEGADO: Carlos Ruiz (TECNICO) no tiene permiso para AGREGAR_NOTA en "Manual de configuración de servidores"
  ▶ Laura Méndez (ADMINISTRADOR) intenta agregar la nota: "LAB-3 migra a Windows 11 el 15 de enero."
      [Proxy] Documento ya cargado → se REUTILIZA
    ✔ Nota agregada
  ▶ Carlos Ruiz (TECNICO) abre "Manual de configuración de servidores"
      [Proxy] Documento ya cargado → se REUTILIZA
    ✔ Permitido (0 ms):
       1. Servidor LAB-1: 10.10.1.10, imagen Windows 11 Edu, reinicio programado 23:00.
       2. Servidor LAB-5: 10.10.5.10, Ubuntu 24.04, acceso SSH solo desde la red de soporte.
       3. Respaldo de imágenes: cada viernes en el NAS del área de sistemas.
       4. [Nota de Laura Méndez] LAB-3 migra a Windows 11 el 15 de enero.
    Cargas del documento real en total: 1

[6] Bitácora de auditoría centralizada en el proxy
    [01:07:10] Pedro Gómez (ALUMNO)         LEER          DENEGADO
    [01:07:10] Carlos Ruiz (TECNICO)        LEER          PERMITIDO
    [01:07:11] Laura Méndez (ADMINISTRADOR) LEER          PERMITIDO
    [01:07:11] Carlos Ruiz (TECNICO)        AGREGAR_NOTA  DENEGADO
    [01:07:11] Laura Méndez (ADMINISTRADOR) AGREGAR_NOTA  PERMITIDO
    [01:07:11] Carlos Ruiz (TECNICO)        LEER          PERMITIDO

[7] Riesgo: política MAL definida (se permitió AGREGAR_NOTA a todos los roles)
  ▶ Pedro Gómez (ALUMNO) intenta agregar la nota: "Borrar la configuración del LAB-1"
      [Proxy] Primer acceso autorizado → se crea el documento real
      >>> [Real] CARGANDO "Manual de configuración de servidores (copia)" (descarga + descifrado... costoso) carga #2
    ✔ Nota agregada
    ⚠ El proxy obedeció la política: un ALUMNO pudo modificar un documento confidencial.
      El proxy solo es tan seguro como la regla que aplica.
```

| Parte | Demuestra |
|---|---|
| [1] | El proxy existe pero el documento real **no** se ha cargado |
| [2] | Solicitud **denegada**: el real sigue sin crearse |
| [3] | Solicitud **permitida** y **carga diferida** (1204 ms) |
| [4] | **Reutilización**: la siguiente lectura tarda 0 ms y no vuelve a cargar |
| [5] | Regla más estricta para modificar; solo el administrador puede |
| [6] | **Bitácora** centralizada con permitidos y denegados |
| [7] | Costo de una **política mal definida** |

## 7. Diagramas UML

| Diagrama | Archivo |
|---|---|
| Clases (roles del patrón) | [`docs/uml/diagrama_clases.svg`](docs/uml/diagrama_clases.svg) |
| Secuencia del caso de uso | [`docs/uml/diagrama_secuencia.svg`](docs/uml/diagrama_secuencia.svg) |

![Diagrama de clases](docs/uml/diagrama_clases.svg)

![Diagrama de secuencia](docs/uml/diagrama_secuencia.svg)

## 8. Documentación adicional

- [Flujo agéntico](docs/flujo_agentico.md)
- [Infografía del patrón](docs/infografia_patron.png)

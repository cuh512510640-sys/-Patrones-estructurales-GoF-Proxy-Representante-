# Flujo agéntico — Proxy

Este documento describe el flujo de trabajo asistido por inteligencia artificial que se usó para construir el caso de uso y la validación humana que hizo el equipo.

## 1. Objetivo

Construir, con apoyo de un agente de IA, un caso de uso en Java que aplique el patrón **Proxy**. Se trata del acceso controlado a un documento confidencial y costoso del sistema de soporte técnico. El proxy debe verificar permisos, crear el objeto real bajo demanda, reutilizarlo y delegar la operación cuando corresponda.

## 2. Entradas

| Entrada | Descripción |
|---|---|
| Instrucciones de la actividad | Caso de uso, criterios de aceptación y entregables publicados en Classroom |
| SRS v0.1 del proyecto personal | Sistema de soporte técnico: roles (alumno, técnico, administrador) y documentación de los servidores de laboratorio |
| Infografía de referencia | Material adjunto por el docente sobre Proxy |
| Proyectos anteriores de patrones | Mismas convenciones de estructura, README, UML y documentación |
| Convenciones del equipo | Nombres, variables y mensajes en español; código organizado en carpetas; Java 17 |

## 3. Agentes y herramientas utilizadas

| Herramienta | Uso en el flujo |
|---|---|
| **Claude (asistente de IA, modo agente)** | Diseño del proxy y de la política de acceso, generación de código, diagramas, infografía, documentación y publicación en GitHub |
| **OpenJDK 21 (javac / java)** | Compilación y ejecución del programa |
| **Graphviz** | Generación del diagrama de clases en SVG |
| **Matplotlib (Python)** | Generación del diagrama de secuencia en SVG y de la infografía PNG |
| **Git / GitHub** | Control de versiones y publicación del repositorio |

## 4. Pasos del flujo

```
[Instrucciones] → 1. Análisis → 2. Diseño del proxy y la política → 3. Código → 4. Ejecución → 5. UML (SVG) → 6. Infografía y documentación → 7. Revisión humana → 8. Publicación
```

1. **Análisis del problema.** Se eligió un recurso del proyecto que fuera a la vez **confidencial** y **costoso**: el *Manual de configuración de servidores* de los laboratorios.
2. **Diseño del proxy y la política.** El agente propuso:
   - La interfaz `Documento`, implementada por `ManualServidores` (real) y `ProxyDocumento` (proxy).
   - Una `PoliticaAcceso` con la regla «todo prohibido salvo lo declarado»: LEER para técnico y administrador, AGREGAR_NOTA solo para administrador.
   - Que el proxy combine protección, carga diferida, reutilización y bitácora.
3. **Generación del código.** El agente escribió las clases en las carpetas `documento`, `proxy`, `cliente`, `modelo` y `excepcion`, además de `Principal`.
4. **Ejecución y demostración.** Se compiló con `javac` y se ejecutó `Principal`. La salida muestra:
   - Una solicitud denegada que no carga el documento.
   - Una permitida con carga diferida y otra con reutilización.
   - La regla más estricta para modificar.
   - La bitácora.
   - Un ejemplo de política mal definida.
5. **Diagramas UML en SVG.** El agente generó `diagrama_clases.svg` y `diagrama_secuencia.svg`. El de secuencia tiene cuatro marcos: denegada, permitida con carga, reutilización y regla estricta. Se simplificó la representación de la creación del objeto real, porque se encimaba con los mensajes.
6. **Infografía y documentación.** El agente elaboró `infografia_patron.png` y redactó el `README.md`, con el control centralizado, el costo de la capa adicional y el costo de una política mal definida, y este documento.
7. **Revisión humana** (ver sección 6).
8. **Publicación.** Se hizo commit y se subió al repositorio de GitHub; la URL se entregó en Classroom.

## 5. Archivos generados

| Archivo | Contenido |
|---|---|
| `src/main/java/soporte/documento/Documento.java` | Sujeto (interfaz común) |
| `src/main/java/soporte/documento/ManualServidores.java` | Sujeto real costoso |
| `src/main/java/soporte/proxy/ProxyDocumento.java` | Proxy de protección y virtual |
| `src/main/java/soporte/proxy/PoliticaAcceso.java` | Regla de acceso |
| `src/main/java/soporte/cliente/VisorDocumentos.java` | Cliente |
| `src/main/java/soporte/modelo/*.java` | Usuario, Rol y Operacion |
| `src/main/java/soporte/excepcion/AccesoDenegadoException.java` | Acceso denegado |
| `src/main/java/soporte/Principal.java` | Demostración ejecutable |
| `pom.xml` | Configuración Maven opcional |
| `README.md` | Documentación principal |
| `docs/uml/diagrama_clases.svg` | Diagrama de clases |
| `docs/uml/diagrama_secuencia.svg` | Diagrama de secuencia |
| `docs/infografia_patron.png` | Infografía: definición, funcionamiento, cuándo usarlo, ventajas y limitaciones |
| `docs/flujo_agentico.md` | Este documento |

## 6. Validación humana

El equipo revisó y aprobó cada resultado del agente antes de publicarlo:

| Punto revisado | Cómo se validó | Resultado |
|---|---|---|
| Proxy y real implementan la misma interfaz; el cliente depende de ella | Revisión de `implements Documento` y del campo `Documento` en `VisorDocumentos` | ✅ Aprobado |
| El proxy aplica la regla antes de delegar | Revisión de `verificarAcceso()` al inicio de `leer()` y `agregarNota()` | ✅ Aprobado |
| El real se crea solo si se autoriza y se necesita | Salida [2] (denegado, sin cargar) y [3] (primera carga autorizada) | ✅ Aprobado |
| Solicitud permitida, denegada y reutilización | Salidas [2] a [5]; total de cargas = 1 | ✅ Aprobado |
| README explica el control centralizado, el costo de la capa y el de una política mal definida | Lectura y discusión en equipo de la sección 3 del README y de la salida [7] | ✅ Aprobado |
| La política corresponde a los roles reales del área | El equipo revisó la tabla de permisos (alumno, técnico, administrador) | ✅ Aprobado |
| Nombres, variables y mensajes en español | Revisión manual de todo el código | ✅ Aprobado |
| Diagramas UML coinciden con el código | Se comparó cada clase, método y relación con el código fuente | ✅ Aprobado |
| Infografía | El equipo revisó el contenido y ajustó la redacción | ✅ Aprobado |

**Decisiones tomadas por el equipo (no por el agente):** elegir el manual de servidores como recurso, definir qué rol puede leer y cuál puede modificar, usar la regla «todo prohibido salvo lo declarado», incluir el ejemplo de política mal definida y aprobar la versión final antes de subirla.

# MatchmakingELO

Sistema de emparejamiento basado en **ELO** para una liga universitaria de *League of Legends* en Quito.
Proyecto de **Programación III – UDLA** (Progreso 2).

## Descripción

La liga se juega por **equipos de 5 jugadores**.

- Se pueden registrar **equipos ya armados**.
- Un jugador sin equipo (**agente libre**) ingresa su *nickname*. El sistema lee su ELO y lo ubica en un
  **equipo incompleto con ELO promedio similar** (máximo **200 puntos** de diferencia).
- Si no existe un equipo compatible, se crea un nuevo equipo de tipo **MIXTO** para ese jugador.
- Cuando un equipo completa sus **5 integrantes**, pasa automáticamente a la **cola de emparejamiento**,
  donde se priorizan los equipos que llevan **más tiempo esperando**.

## Integrantes

| Integrante | Responsabilidad |
|---|---|
| Arauz Ariel | Datos de prueba (`DatosPrueba`) y vista de emparejamiento (`PanelEmparejamiento`) |
| Iza Anthony | Modelo (`Jugador`, `Equipo`, `Partida`, `SolicitudEmparejamiento`, `Division`, `TipoEquipo`, `EstadoPartida`) |
| Montero Francisco | Lógica de emparejamiento (`ServicioEmparejamiento`) |
| Murillo Michael | Vista de conformación de equipos (`PanelEquipos`) |
| Yamberla Dereck | Lógica de conformación de equipos (`GestorEquipos`) y excepciones |
| Yépez Rafael (coordinador) | Ventana principal (`VentanaPrincipal`), integración, repositorio y README |

## Requisitos

- **JDK 21** (el `pom.xml` compila con `maven.compiler.release = 21`).
- **IntelliJ IDEA** (Community o Ultimate) con soporte para **Maven**.
- Configuración **obligatoria** del GUI Designer:
  `Settings > Editor > GUI Designer > Generate GUI into: Java source code`

  Con esta opción, IntelliJ escribe el código de las interfaces (`$$$setupUI$$$`) dentro de cada `.java`.
  Así el proyecto también compila fuera de IntelliJ con Maven.

## Cómo ejecutar

### Desde IntelliJ IDEA
1. `File > Open` y seleccionar la carpeta del proyecto (se importa como proyecto Maven).
2. `File > Project Structure > Project > SDK`: seleccionar **JDK 21**.
3. Verificar la configuración del GUI Designer indicada en *Requisitos*.
4. Abrir `src/main/java/vista/VentanaPrincipal.java` y ejecutar el método `main`
   (clase principal: **`vista.VentanaPrincipal`**).

### Desde Maven (opcional)
Primero compilar una vez desde IntelliJ para que se genere el código de los `.form`. Luego:
```bash
mvn compile exec:java
```

## Módulos implementados

### 1. Conformación de equipos
- Registro de equipos ya armados.
- Ingreso de agentes libres por *nickname* y lectura de su ELO.
- Búsqueda del equipo incompleto con ELO promedio más cercano (diferencia máxima de 200 puntos).
- Creación de un equipo **MIXTO** cuando no hay equipo compatible.
- Validaciones mediante excepciones propias: jugador no encontrado, equipo duplicado,
  jugador ya asignado y equipo lleno.

### 2. Emparejamiento de partidas
- Los equipos completos (5 jugadores) ingresan a la cola de emparejamiento.
- Se atiende primero al equipo que más tiempo lleva esperando.
- Generación de partidas entre equipos de la cola.

## Estructuras de datos utilizadas

| Estructura | Dónde se usa | Para qué |
|---|---|---|
| `HashMap<String, Jugador>` | `GestorEquipos.jugadores` | Encontrar un jugador por su nickname — O(1) |
| `HashMap<String, Equipo>` | `GestorEquipos.equipos` | Validar que el nombre del equipo no se repita — O(1) |
| `HashSet<String>` | `GestorEquipos.registrarEquipoArmado` | Detectar nicknames repetidos en el formulario — O(1) |
| `TreeMap<Integer, List<Equipo>>` | `GestorEquipos.incompletos` | Equipo incompleto de ELO más cercano (`floorKey` / `ceilingKey`) — O(log k) |
| `PriorityQueue<SolicitudEmparejamiento>` | `ServicioEmparejamiento.colaEspera` | Atender primero al equipo que más espera — O(log n) |
| `TreeMap<Integer, List<SolicitudEmparejamiento>>` | `ServicioEmparejamiento.indiceElo` | Rival de ELO más cercano — O(log k) |
| `HashMap<String, String>` | `ServicioEmparejamiento.ultimoRival` | Evitar la revancha inmediata — O(1) |
| `ArrayList<Jugador>` | `Equipo.integrantes` | Los hasta 5 integrantes en orden de ingreso |

## Estructura del proyecto

```
Matchmaking/
├── pom.xml
├── README.md
├── .gitignore
├── docs/                         Diagramas UML (.drawio y .png)
└── src/main/java/
    ├── modelo/                   Jugador, Equipo, Partida, SolicitudEmparejamiento,
    │                             Division, TipoEquipo, EstadoPartida
    ├── servicio/                 GestorEquipos, ServicioEmparejamiento
    ├── excepciones/              JugadorNoEncontradoException, EquipoDuplicadoException,
    │                             JugadorYaAsignadoException, EquipoLlenoException
    ├── datos/                    DatosPrueba
    └── vista/                    VentanaPrincipal (.form/.java, contiene el main)
                                  PanelEquipos (.form/.java)
                                  PanelEmparejamiento (.form/.java)
```

## Flujo de trabajo en Git

| Integrante | Rama |
|---|---|
| Yépez Rafael | `feature/integracion` |
| Yamberla Dereck | `feature/conformacion-logica` |
| Murillo Michael | `feature/conformacion-vista` |
| Montero Francisco | `feature/emparejamiento-logica` |
| Iza Anthony | `feature/modelo` |
| Arauz Ariel | `feature/emparejamiento-vista` |

Cada integrante sube sus avances con commits frecuentes en su rama y los integra a `main` mediante un
**Pull Request revisado por otro compañero**.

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
| Arauz Ariel | Datos de prueba (`DatosPrueba`) y vista de emparejamiento (`PanelEmparejamiento`)* |
| Iza Anthony | Modelo (`Jugador`, `Equipo`, `Partida`, `SolicitudEmparejamiento`, `Division`, `TipoEquipo`, `EstadoPartida`) |
| Montero Francisco | Lógica de emparejamiento (`ServicioEmparejamiento`) |
| Murillo Michael | Vista de conformación de equipos (`PanelEquipos`)* |
| Yamberla Dereck | Lógica de conformación de equipos (`GestorEquipos`) y excepciones |
| Yépez Rafael (coordinador) | Ventana principal (`VentanaPrincipal`), integración, repositorio y README |

\* Por las elecciones estudiantiles, estas clases no pudieron completarlas los integrantes asignados.
Las implementó el coordinador con asistencia de Claude Code; cada archivo indica a quién estaba asignado.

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
```bash
mvn compile exec:java
```

## Datos de prueba precargados (`DatosPrueba`)

| Qué | Datos | Casos |
|---|---|---|
| Equipos completos en la cola, en este orden | Equipo A (1200), Equipo B (1240), Equipo C (1600) | VF07, VF08, VF09 |
| Equipos incompletos | Quito Gaming (4 jugadores, 1050) y Mixto-1 (3 jugadores, 1500) | VF04, VF06 |
| Jugadores para "Los Andes" | `AndesTop`, `AndesJungla`, `AndesMid`, `AndesADC`, `AndesSupport` (1100–1300) | VF01, VF03 |
| Agentes libres | `Libre1450`, `Libre2300`, `Libre1000` | VF04, VF05, VF06 |
| Jugadores para "Equipo D" | `D_Top`, `D_Jungla`, `D_Mid`, `D_ADC`, `D_Support` (promedio 1350) | VF10 |
| Jugador inexistente | `zz_noexiste` (no está registrado) | VF02 |

**Orden recomendado para la demostración:** emparejar primero (VF07: Equipo A vs. Equipo B) y después
registrar "Los Andes" (VF01). Los Andes también tiene ELO 1200: si entra antes a la cola, es el rival más
cercano de Equipo A y la partida sería Equipo A vs. Los Andes. Luego, Equipo C (1600) y Los Andes (1200)
quedan en cola sin rival y sirven para VF08 con "Simular espera (30 s)". El rango también crece con el
tiempo real (Equipo C espera desde que se abre el programa): conviene hacer VF08 en los primeros minutos,
y pueden bastar menos de 4 clics para llegar a ±400.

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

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

| Estructura | Uso en el proyecto |
|---|---|
| `HashMap` | Búsqueda rápida por clave (O(1) promedio) |
| `HashSet` | Control de elementos únicos (evitar duplicados) |
| `TreeMap` | Búsqueda del ELO más cercano con `floorKey` / `ceilingKey` |
| `PriorityQueue` | Cola de emparejamiento: sale primero el equipo que más espera |
| `ArrayList` | Listas de jugadores y equipos para recorrer y mostrar en la interfaz |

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

- `main`: versión estable y final.
- `feature/integracion`: rama donde se integran los módulos de todos.
- `feature/modelo`, `feature/conformacion-logica`, `feature/conformacion-vista`,
  `feature/emparejamiento-logica`, `feature/emparejamiento-vista`: una rama por integrante.

Cada integrante abre un **Pull Request** de su rama hacia `feature/integracion`. Al terminar la integración
se fusiona `feature/integracion` en `main`.

package servicio;

import modelo.Equipo;
import modelo.Partida;
import modelo.SolicitudEmparejamiento;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.TreeMap;

public class ServicioEmparejamiento {

    private static final int RANGO_INICIAL = SolicitudEmparejamiento.RANGO_INICIAL;
    private static final int INCREMENTO_RANGO = SolicitudEmparejamiento.INCREMENTO_RANGO;
    private static final long SEGUNDOS_POR_INCREMENTO = 30;
    private static final int JUGADORES_POR_EQUIPO = Equipo.MAX_INTEGRANTES;

    private final PriorityQueue<SolicitudEmparejamiento> colaEspera;
    private final TreeMap<Integer, List<SolicitudEmparejamiento>> indiceElo;
    private final HashMap<String, String> ultimoRival;
    private final HashMap<String, Long> esperaSimuladaSegundos;
    private final List<Partida> partidas;
    private int siguienteIdPartida;

    public ServicioEmparejamiento() {
        this.colaEspera = new PriorityQueue<>();
        this.indiceElo = new TreeMap<>();
        this.ultimoRival = new HashMap<>();
        this.esperaSimuladaSegundos = new HashMap<>();
        this.partidas = new ArrayList<>();
        this.siguienteIdPartida = 1;
    }

    public void encolar(Equipo equipo) {
        if (equipo == null) {
            throw new IllegalArgumentException("El equipo no puede ser nulo.");
        }
        if (!equipo.estaCompleto() || equipo.getIntegrantes().size() != JUGADORES_POR_EQUIPO) {
            throw new IllegalStateException("Solo pueden ingresar equipos completos de 5 jugadores.");
        }
        if (contieneEquipoEnCola(equipo.getNombre())) {
            throw new IllegalStateException("El equipo ya está en la cola de espera.");
        }

        SolicitudEmparejamiento solicitud = new SolicitudEmparejamiento(
                equipo,
                LocalDateTime.now()
        );
        esperaSimuladaSegundos.put(equipo.getNombre(), 0L);
        colaEspera.offer(solicitud);
        insertarEnIndice(solicitud);
    }

    public Partida emparejar() {
        if (colaEspera.size() < 2) {
            return null;
        }

        actualizarRangos(LocalDateTime.now());

        SolicitudEmparejamiento base = colaEspera.peek();
        if (base == null) {
            return null;
        }

        SolicitudEmparejamiento rival = buscarRival(base);
        if (rival == null) {
            return null;
        }

        removerSolicitud(base);
        removerSolicitud(rival);

        Equipo eq1 = base.getEquipo();
        Equipo eq2 = rival.getEquipo();

        ultimoRival.put(eq1.getNombre(), eq2.getNombre());
        ultimoRival.put(eq2.getNombre(), eq1.getNombre());

        Partida partida = new Partida(
                siguienteIdPartida++,
                eq1,
                eq2
        );
        partidas.add(partida);
        return partida;
    }

    private SolicitudEmparejamiento buscarRival(SolicitudEmparejamiento solicitante) {
        if (solicitante == null || indiceElo.isEmpty()) {
            return null;
        }

        int eloBase = solicitante.getEquipo().calcularEloPromedio();
        int rango = solicitante.getRangoBusqueda();
        String nombreBase = solicitante.getEquipo().getNombre();
        String rivalAnterior = ultimoRival.get(nombreBase);

        SolicitudEmparejamiento mejor = null;
        int menorDiferencia = Integer.MAX_VALUE;

        Integer abajo = indiceElo.floorKey(eloBase);
        while (abajo != null && (eloBase - abajo) <= rango) {
            SolicitudEmparejamiento candidato = buscarEnLista(abajo, nombreBase, rivalAnterior, eloBase, rango);
            if (candidato != null) {
                int diff = Math.abs(eloBase - candidato.getEquipo().calcularEloPromedio());
                if (diff < menorDiferencia) {
                    menorDiferencia = diff;
                    mejor = candidato;
                }
                break;
            }
            abajo = indiceElo.lowerKey(abajo);
        }

        Integer arriba = indiceElo.ceilingKey(eloBase);
        while (arriba != null && (arriba - eloBase) <= rango) {
            SolicitudEmparejamiento candidato = buscarEnLista(arriba, nombreBase, rivalAnterior, eloBase, rango);
            if (candidato != null) {
                int diff = Math.abs(eloBase - candidato.getEquipo().calcularEloPromedio());
                if (diff < menorDiferencia) {
                    menorDiferencia = diff;
                    mejor = candidato;
                }
                break;
            }
            arriba = indiceElo.higherKey(arriba);
        }

        return mejor;
    }

    public void ampliarRangos() {
        actualizarRangos(LocalDateTime.now());
    }

    public void simularEspera(long segundos) {
        if (segundos < 0) {
            throw new IllegalArgumentException("Los segundos deben ser mayores o iguales a cero.");
        }
        for (SolicitudEmparejamiento sol : colaEspera) {
            String nombreEquipo = sol.getEquipo().getNombre();
            long acumulada = esperaSimuladaSegundos.getOrDefault(nombreEquipo, 0L) + segundos;
            esperaSimuladaSegundos.put(nombreEquipo, acumulada);
        }
        actualizarRangos(LocalDateTime.now());
    }

    public int tamanoCola() {
        return colaEspera.size();
    }

    /**
     * Devuelve la cola en orden de atención (el que más espera primero), con el rango al día.
     * Ajuste de integración (coordinador): recorrer una PriorityQueue no respeta su orden
     * de prioridad, por eso se ordena una copia antes de devolverla.
     */
    public List<SolicitudEmparejamiento> obtenerCola() {
        actualizarRangos(LocalDateTime.now());
        List<SolicitudEmparejamiento> lista = new ArrayList<>(colaEspera);
        Collections.sort(lista);
        return lista;
    }

    /**
     * Segundos que lleva esperando una solicitud: tiempo real + tiempo simulado.
     * Ajuste de integración (coordinador): lo usa la tabla de cola de PanelEmparejamiento.
     */
    public long segundosEspera(SolicitudEmparejamiento solicitud) {
        long reales = Math.max(0, Duration.between(solicitud.getHoraEntrada(), LocalDateTime.now()).getSeconds());
        return reales + esperaSimuladaSegundos.getOrDefault(solicitud.getEquipo().getNombre(), 0L);
    }

    public List<Partida> obtenerPartidas() {
        return new ArrayList<>(partidas);
    }

    private void actualizarRangos(LocalDateTime ahora) {
        for (SolicitudEmparejamiento sol : colaEspera) {
            String nombreEquipo = sol.getEquipo().getNombre();
            long segundosReales = Math.max(0, Duration.between(sol.getHoraEntrada(), ahora).getSeconds());
            long segundosSimulados = esperaSimuladaSegundos.getOrDefault(nombreEquipo, 0L);
            long totalSegundos = segundosReales + segundosSimulados;
            long bloques = totalSegundos / SEGUNDOS_POR_INCREMENTO;
            sol.setRangoBusqueda(RANGO_INICIAL + (int) (bloques * INCREMENTO_RANGO));
        }
    }

    private SolicitudEmparejamiento buscarEnLista(
            int claveElo,
            String nombreBase,
            String rivalAnterior,
            int eloBase,
            int rango
    ) {
        List<SolicitudEmparejamiento> lista = indiceElo.get(claveElo);
        if (lista == null || lista.isEmpty()) {
            return null;
        }
        for (SolicitudEmparejamiento candidata : lista) {
            String nombreCandidata = candidata.getEquipo().getNombre();
            if (nombreCandidata.equals(nombreBase)) {
                continue;
            }
            if (rivalAnterior != null && rivalAnterior.equals(nombreCandidata)) {
                continue;
            }
            if (Math.abs(eloBase - candidata.getEquipo().calcularEloPromedio()) <= rango) {
                return candidata;
            }
        }
        return null;
    }

    private void insertarEnIndice(SolicitudEmparejamiento solicitud) {
        int elo = solicitud.getEquipo().calcularEloPromedio();
        indiceElo.computeIfAbsent(elo, k -> new ArrayList<>()).add(solicitud);
    }

    private void removerSolicitud(SolicitudEmparejamiento solicitud) {
        colaEspera.remove(solicitud);
        esperaSimuladaSegundos.remove(solicitud.getEquipo().getNombre());

        int elo = solicitud.getEquipo().calcularEloPromedio();
        List<SolicitudEmparejamiento> lista = indiceElo.get(elo);
        if (lista != null) {
            Iterator<SolicitudEmparejamiento> it = lista.iterator();
            while (it.hasNext()) {
                SolicitudEmparejamiento actual = it.next();
                if (actual == solicitud || actual.getEquipo().getNombre().equals(solicitud.getEquipo().getNombre())) {
                    it.remove();
                    break;
                }
            }
            if (lista.isEmpty()) {
                indiceElo.remove(elo);
            }
        }
    }

    private boolean contieneEquipoEnCola(String nombreEquipo) {
        for (SolicitudEmparejamiento sol : colaEspera) {
            if (sol.getEquipo().getNombre().equals(nombreEquipo)) {
                return true;
            }
        }
        return false;
    }
}
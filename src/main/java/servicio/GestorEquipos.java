package servicio;

import excepciones.EquipoDuplicadoException;
import excepciones.EquipoLlenoException;
import excepciones.JugadorNoEncontradoException;
import excepciones.JugadorYaAsignadoException;
import modelo.Equipo;
import modelo.Jugador;
import modelo.TipoEquipo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.TreeMap;

public class GestorEquipos {

    public static final int DIFERENCIA_MAXIMA_ELO = 200;

    private final HashMap<String, Jugador> jugadores;

    private final HashMap<String, Equipo> equipos;

    private final HashMap<String, Equipo> equipoDeJugador;

    private final TreeMap<Integer, List<Equipo>> incompletos;

    private final ServicioEmparejamiento servicioEmparejamiento;

    private int contadorMixtos;

    public GestorEquipos(ServicioEmparejamiento servicioEmparejamiento) {
        if (servicioEmparejamiento == null) {
            throw new IllegalArgumentException("El servicio de emparejamiento no puede ser nulo.");
        }
        this.servicioEmparejamiento = servicioEmparejamiento;
        this.jugadores = new HashMap<>();
        this.equipos = new LinkedHashMap<>();
        this.equipoDeJugador = new HashMap<>();
        this.incompletos = new TreeMap<>();
        this.contadorMixtos = 0;
    }

    public Jugador registrarJugador(String nickname, int elo) {
        String nick = limpiar(nickname);
        if (nick.isEmpty()) {
            throw new IllegalArgumentException("El nickname no puede estar vacío.");
        }
        if (elo < 0) {
            throw new IllegalArgumentException("El ELO no puede ser negativo.");
        }
        if (jugadores.containsKey(nick)) {
            throw new IllegalArgumentException("El jugador " + nick + " ya está registrado.");
        }
        Jugador jugador = new Jugador(nick, elo);
        jugadores.put(nick, jugador);
        return jugador;
    }

    public Jugador buscarJugador(String nickname) throws JugadorNoEncontradoException {
        String nick = limpiar(nickname);
        Jugador jugador = jugadores.get(nick);
        if (jugador == null) {
            throw new JugadorNoEncontradoException(nick);
        }
        return jugador;
    }

    public Equipo registrarEquipoArmado(String nombreEquipo, List<String> nicknames)
            throws EquipoDuplicadoException, JugadorNoEncontradoException,
                   JugadorYaAsignadoException, EquipoLlenoException {

        String nombre = limpiar(nombreEquipo);
        if (nombre.isEmpty()) {
            throw new IllegalArgumentException("El nombre del equipo no puede estar vacío.");
        }
        if (equipos.containsKey(nombre)) {
            throw new EquipoDuplicadoException(nombre);
        }

        List<String> nicks = new ArrayList<>();
        if (nicknames != null) {
            for (String n : nicknames) {
                String nick = limpiar(n);
                if (!nick.isEmpty()) {
                    nicks.add(nick);
                }
            }
        }
        if (nicks.isEmpty()) {
            throw new IllegalArgumentException("El equipo debe tener al menos 1 jugador.");
        }
        if (nicks.size() > Equipo.MAX_INTEGRANTES) {
            throw new EquipoLlenoException("Un equipo puede tener como máximo "
                    + Equipo.MAX_INTEGRANTES + " jugadores.");
        }
        HashSet<String> vistos = new HashSet<>();
        for (String nick : nicks) {
            if (!vistos.add(nick)) {
                throw new IllegalArgumentException("El nickname " + nick + " está repetido en el equipo.");
            }
        }

        List<Jugador> integrantes = new ArrayList<>();
        for (String nick : nicks) {
            Jugador jugador = buscarJugador(nick);
            validarSinEquipo(jugador);
            integrantes.add(jugador);
        }

        Equipo equipo = new Equipo(nombre, TipoEquipo.ARMADO, integrantes);
        equipos.put(nombre, equipo);
        for (Jugador jugador : integrantes) {
            equipoDeJugador.put(jugador.getNickname(), equipo);
        }

        enviarAColaOIndexar(equipo);
        return equipo;
    }

    public Equipo ingresarAgenteLibre(String nickname)
            throws JugadorNoEncontradoException, JugadorYaAsignadoException {

        Jugador jugador = buscarJugador(nickname);
        validarSinEquipo(jugador);

        Equipo destino = buscarEquipoCercano(jugador.getEloActual());

        if (destino == null) {
            destino = new Equipo(siguienteNombreMixto(), TipoEquipo.MIXTO);
            destino.agregarJugador(jugador);
            equipos.put(destino.getNombre(), destino);
        } else {
            quitarDeIncompletos(destino);
            destino.agregarJugador(jugador);
        }

        equipoDeJugador.put(jugador.getNickname(), destino);
        enviarAColaOIndexar(destino);
        return destino;
    }

    public Equipo buscarEquipoCercano(int elo) {
        Integer abajo = incompletos.floorKey(elo);
        Integer arriba = incompletos.ceilingKey(elo);

        Integer elegida;
        if (abajo == null && arriba == null) {
            return null;
        } else if (abajo == null) {
            elegida = arriba;
        } else if (arriba == null) {
            elegida = abajo;
        } else {

            elegida = (elo - abajo <= arriba - elo) ? abajo : arriba;
        }

        if (Math.abs(elo - elegida) > DIFERENCIA_MAXIMA_ELO) {
            return null;
        }
        return incompletos.get(elegida).get(0);
    }

    public List<Equipo> listarEquipos() {
        return new ArrayList<>(equipos.values());
    }

    public List<Equipo> listarIncompletos() {
        List<Equipo> lista = new ArrayList<>();
        for (List<Equipo> grupo : incompletos.values()) {
            lista.addAll(grupo);
        }
        return lista;
    }

    public List<Jugador> listarJugadores() {
        return new ArrayList<>(jugadores.values());
    }

    public List<Jugador> listarJugadoresSinEquipo() {
        List<Jugador> libres = new ArrayList<>();
        for (Jugador jugador : jugadores.values()) {
            if (!equipoDeJugador.containsKey(jugador.getNickname())) {
                libres.add(jugador);
            }
        }
        return libres;
    }

    public Equipo buscarEquipo(String nombreEquipo) {
        return equipos.get(limpiar(nombreEquipo));
    }

    public Equipo obtenerEquipoDe(String nickname) {
        return equipoDeJugador.get(limpiar(nickname));
    }

    public String obtenerEstado(Equipo equipo) {
        return equipo.estaCompleto() ? "En cola" : "Incompleto";
    }

    private void enviarAColaOIndexar(Equipo equipo) {
        if (equipo.estaCompleto()) {
            servicioEmparejamiento.encolar(equipo);
        } else {
            agregarAIncompletos(equipo);
        }
    }

    private void agregarAIncompletos(Equipo equipo) {
        int elo = equipo.calcularEloPromedio();
        incompletos.computeIfAbsent(elo, k -> new ArrayList<>()).add(equipo);
    }

    private void quitarDeIncompletos(Equipo equipo) {
        int elo = equipo.calcularEloPromedio();
        List<Equipo> lista = incompletos.get(elo);
        if (lista != null) {
            lista.remove(equipo);
            if (lista.isEmpty()) {
                incompletos.remove(elo);
            }
        }
    }

    private void validarSinEquipo(Jugador jugador) throws JugadorYaAsignadoException {
        Equipo actual = equipoDeJugador.get(jugador.getNickname());
        if (actual != null) {
            throw new JugadorYaAsignadoException(jugador.getNickname(), actual.getNombre());
        }
    }

    private String siguienteNombreMixto() {
        String nombre;
        do {
            contadorMixtos++;
            nombre = "Mixto-" + contadorMixtos;
        } while (equipos.containsKey(nombre));
        return nombre;
    }

    private String limpiar(String texto) {
        return texto == null ? "" : texto.trim();
    }
}

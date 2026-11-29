package modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Equipo {
    public static final int MAX_INTEGRANTES = 5;

    private String nombre;
    private TipoEquipo tipo;
    private List<Jugador> integrantes;
    private LocalDateTime horaCreacion;

    public Equipo(String nombre, TipoEquipo tipo) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.integrantes = new ArrayList<>();
        this.horaCreacion = LocalDateTime.now();
    }

    public Equipo(String nombre, TipoEquipo tipo, List<Jugador> integrantesIniciales) {
        this(nombre, tipo);
        if (integrantesIniciales != null) {
            for (Jugador j : integrantesIniciales) {
                agregarJugador(j);
            }
        }
    }

    public void agregarJugador(Jugador j) {
        if (j == null) {
            throw new IllegalArgumentException("El jugador no puede ser nulo.");
        }
        if (estaCompleto()) {
            throw new IllegalStateException("El equipo " + nombre + " ya tiene " + MAX_INTEGRANTES + " integrantes.");
        }
        if (!integrantes.contains(j)) {
            integrantes.add(j);
        }
    }

    public boolean estaCompleto() {
        return integrantes.size() >= MAX_INTEGRANTES;
    }

    public int cuposLibres() {
        return MAX_INTEGRANTES - integrantes.size();
    }

    public int calcularEloPromedio() {
        if (integrantes.isEmpty()) {
            return 0;
        }
        int suma = 0;
        for (Jugador j : integrantes) {
            suma += j.getEloActual();
        }
        return suma / integrantes.size();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public TipoEquipo getTipo() {
        return tipo;
    }

    public void setTipo(TipoEquipo tipo) {
        this.tipo = tipo;
    }

    public List<Jugador> getIntegrantes() {
        return Collections.unmodifiableList(integrantes);
    }

    public LocalDateTime getHoraCreacion() {
        return horaCreacion;
    }

    @Override
    public String toString() {
        return nombre + " [" + tipo + " | " + integrantes.size() + "/5 | ELO: " + calcularEloPromedio() + "]";
    }
}
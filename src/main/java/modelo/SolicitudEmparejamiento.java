package modelo;

import java.time.LocalDateTime;

public class SolicitudEmparejamiento implements Comparable<SolicitudEmparejamiento> {
    public static final int RANGO_INICIAL = 200;
    public static final int INCREMENTO_RANGO = 50;

    private Equipo equipo;
    private LocalDateTime horaEntrada;
    private int rangoBusqueda;

    public SolicitudEmparejamiento(Equipo equipo) {
        this.equipo = equipo;
        this.horaEntrada = LocalDateTime.now();
        this.rangoBusqueda = RANGO_INICIAL;
    }

    public SolicitudEmparejamiento(Equipo equipo, LocalDateTime horaEntrada) {
        this.equipo = equipo;
        this.horaEntrada = horaEntrada;
        this.rangoBusqueda = RANGO_INICIAL;
    }

    public void ampliarRango() {
        this.rangoBusqueda += INCREMENTO_RANGO;
    }

    @Override
    public int compareTo(SolicitudEmparejamiento o) {
        return this.horaEntrada.compareTo(o.horaEntrada);
    }

    public Equipo getEquipo() {
        return equipo;
    }

    public LocalDateTime getHoraEntrada() {
        return horaEntrada;
    }

    public int getRangoBusqueda() {
        return rangoBusqueda;
    }

    public void setRangoBusqueda(int rangoBusqueda) {
        this.rangoBusqueda = rangoBusqueda;
    }

    @Override
    public String toString() {
        return equipo.getNombre() + " (ELO: " + equipo.calcularEloPromedio() + ", Rango: ±" + rangoBusqueda + ")";
    }
}
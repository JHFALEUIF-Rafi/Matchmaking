package modelo;

import java.time.LocalDateTime;

public class Partida {
    private int id;
    private Equipo equipoA;
    private Equipo equipoB;
    private LocalDateTime fecha;
    private EstadoPartida estado;

    public Partida(int id, Equipo equipoA, Equipo equipoB) {
        this.id = id;
        this.equipoA = equipoA;
        this.equipoB = equipoB;
        this.fecha = LocalDateTime.now();
        this.estado = EstadoPartida.PROGRAMADA;
    }

    public int diferenciaElo() {
        if (equipoA == null || equipoB == null) {
            return 0;
        }
        return Math.abs(equipoA.calcularEloPromedio() - equipoB.calcularEloPromedio());
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Equipo getEquipoA() {
        return equipoA;
    }

    public void setEquipoA(Equipo equipoA) {
        this.equipoA = equipoA;
    }

    public Equipo getEquipoB() {
        return equipoB;
    }

    public void setEquipoB(Equipo equipoB) {
        this.equipoB = equipoB;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public EstadoPartida getEstado() {
        return estado;
    }

    public void setEstado(EstadoPartida estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return "Partida #" + id + ": " + equipoA.getNombre() + " vs " + equipoB.getNombre()
                + " (Dif. ELO: " + diferenciaElo() + " - " + estado + ")";
    }
}
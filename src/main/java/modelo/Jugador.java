package modelo;

import java.util.Objects;

public class Jugador {
    private String nickname;
    private int eloActual;
    private Division division;
    private int partidasJugadas;
    private int partidasGanadas;

    public Jugador(String nickname, int eloActual) {
        this.nickname = nickname;
        this.eloActual = eloActual;
        this.partidasJugadas = 0;
        this.partidasGanadas = 0;
        actualizarDivision();
    }

    public Jugador(String nickname, int eloActual, int partidasJugadas, int partidasGanadas) {
        this.nickname = nickname;
        this.eloActual = eloActual;
        this.partidasJugadas = partidasJugadas;
        this.partidasGanadas = partidasGanadas;
        actualizarDivision();
    }

    public int getEloActual() {
        return eloActual;
    }

    public void setEloActual(int eloActual) {
        this.eloActual = eloActual;
        actualizarDivision();
    }

    public void actualizarDivision() {
        if (eloActual < 800) {
            this.division = Division.HIERRO;
        } else if (eloActual < 1000) {
            this.division = Division.BRONCE;
        } else if (eloActual < 1200) {
            this.division = Division.PLATA;
        } else if (eloActual < 1400) {
            this.division = Division.ORO;
        } else if (eloActual < 1600) {
            this.division = Division.PLATINO;
        } else if (eloActual < 1800) {
            this.division = Division.ESMERALDA;
        } else if (eloActual < 2000) {
            this.division = Division.DIAMANTE;
        } else if (eloActual < 2200) {
            this.division = Division.MAESTRO;
        } else if (eloActual < 2400) {
            this.division = Division.GRAN_MAESTRO;
        } else {
            this.division = Division.RETADOR;
        }
    }

    public double calcularWinrate() {
        if (partidasJugadas == 0) {
            return 0.0;
        }
        return (double) partidasGanadas / partidasJugadas * 100.0;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public Division getDivision() {
        return division;
    }

    public int getPartidasJugadas() {
        return partidasJugadas;
    }

    public void setPartidasJugadas(int partidasJugadas) {
        this.partidasJugadas = partidasJugadas;
    }

    public int getPartidasGanadas() {
        return partidasGanadas;
    }

    public void setPartidasGanadas(int partidasGanadas) {
        this.partidasGanadas = partidasGanadas;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Jugador jugador)) return false;
        return Objects.equals(nickname, jugador.nickname);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nickname);
    }

    @Override
    public String toString() {
        return nickname + " (" + eloActual + " ELO - " + division + ")";
    }
}
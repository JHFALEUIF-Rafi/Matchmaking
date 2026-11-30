package datos;

import excepciones.EquipoDuplicadoException;
import excepciones.EquipoLlenoException;
import excepciones.JugadorNoEncontradoException;
import excepciones.JugadorYaAsignadoException;
import servicio.GestorEquipos;

import java.util.ArrayList;
import java.util.List;

/**
 * Jugadores y equipos precargados para la demostración y los casos de verificación VF01–VF10.
 *
 * Asignado a: Arauz Ariel.
 * Implementado por: Yépez Rafael (coordinador), con asistencia de Claude Code,
 * porque el integrante no pudo completarlo a tiempo.
 */
public final class DatosPrueba {

    private static final String[] ROLES = {"Top", "Jungla", "Mid", "ADC", "Support"};

    private DatosPrueba() {
    }

    public static void cargar(GestorEquipos gestor)
            throws EquipoDuplicadoException, JugadorNoEncontradoException,
                   JugadorYaAsignadoException, EquipoLlenoException {

        // --- Módulo M3: equipos completos. Entran a la cola en este orden (VF07) ---
        registrarEquipo(gestor, "Equipo A", "A", 1150, 1180, 1200, 1220, 1250); // promedio 1200
        registrarEquipo(gestor, "Equipo B", "B", 1200, 1220, 1240, 1260, 1280); // promedio 1240
        registrarEquipo(gestor, "Equipo C", "C", 1550, 1580, 1600, 1620, 1650); // promedio 1600

        // --- Módulo M2: equipos incompletos (VF04 y VF06) ---
        registrarEquipo(gestor, "Quito Gaming", "QG", 1000, 1050, 1100, 1050); // 4 jugadores, promedio 1050
        // "Mixto-1" lo forma el propio sistema con tres agentes libres (promedio 1500)
        agenteLibre(gestor, "Volcan", 1480);
        agenteLibre(gestor, "Nevado", 1500);
        agenteLibre(gestor, "Paramo", 1520);

        // --- Jugadores sin equipo ---
        // VF01: integrantes de "Los Andes" (promedio 1200)
        gestor.registrarJugador("AndesTop", 1100);
        gestor.registrarJugador("AndesJungla", 1150);
        gestor.registrarJugador("AndesMid", 1200);
        gestor.registrarJugador("AndesADC", 1250);
        gestor.registrarJugador("AndesSupport", 1300);
        // VF04, VF05 y VF06: agentes libres
        gestor.registrarJugador("Libre1450", 1450);
        gestor.registrarJugador("Libre2300", 2300);
        gestor.registrarJugador("Libre1000", 1000);
        // Integrantes para armar el "Equipo D" (promedio 1350), usado en VF10
        gestor.registrarJugador("D_Top", 1300);
        gestor.registrarJugador("D_Jungla", 1320);
        gestor.registrarJugador("D_Mid", 1350);
        gestor.registrarJugador("D_ADC", 1380);
        gestor.registrarJugador("D_Support", 1400);
    }

    /** Registra los jugadores con nickname prefijo_rol y forma con ellos un equipo armado. */
    private static void registrarEquipo(GestorEquipos gestor, String nombre, String prefijo, int... elos)
            throws EquipoDuplicadoException, JugadorNoEncontradoException,
                   JugadorYaAsignadoException, EquipoLlenoException {
        List<String> nicks = new ArrayList<>();
        for (int i = 0; i < elos.length; i++) {
            String nick = prefijo + "_" + ROLES[i];
            gestor.registrarJugador(nick, elos[i]);
            nicks.add(nick);
        }
        gestor.registrarEquipoArmado(nombre, nicks);
    }

    /** Registra un jugador y lo ingresa como agente libre. */
    private static void agenteLibre(GestorEquipos gestor, String nick, int elo)
            throws JugadorNoEncontradoException, JugadorYaAsignadoException {
        gestor.registrarJugador(nick, elo);
        gestor.ingresarAgenteLibre(nick);
    }
}

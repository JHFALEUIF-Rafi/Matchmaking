package excepciones;

public class JugadorYaAsignadoException extends Exception {

    public JugadorYaAsignadoException(String nickname, String nombreEquipo) {
        super("El jugador " + nickname + " ya pertenece al equipo " + nombreEquipo + ".");
    }
}

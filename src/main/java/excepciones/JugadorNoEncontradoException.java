package excepciones;

public class JugadorNoEncontradoException extends Exception {

    public JugadorNoEncontradoException(String nickname) {
        super("El jugador " + nickname + " no está registrado.");
    }
}

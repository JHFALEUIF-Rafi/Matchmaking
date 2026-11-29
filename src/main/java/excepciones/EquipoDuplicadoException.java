package excepciones;

public class EquipoDuplicadoException extends Exception {

    public EquipoDuplicadoException(String nombreEquipo) {
        super("Ya existe un equipo llamado " + nombreEquipo + ".");
    }
}

package vista;

import datos.DatosPrueba;
import servicio.GestorEquipos;
import servicio.ServicioEmparejamiento;

import javax.swing.*;

/**
 * Ventana principal del sistema de matchmaking ELO.
 * Crea los servicios una sola vez y los comparte con los paneles de cada módulo,
 * así todos trabajan sobre los mismos datos (mismos equipos, misma cola).
 *
 * El diseño visual está en VentanaPrincipal.form (GUI Designer de IntelliJ).
 */
public class VentanaPrincipal extends JFrame {

    // Componentes enlazados (binding) con VentanaPrincipal.form
    private JPanel panelRaiz;
    private JTabbedPane tabsPrincipal;
    private JLabel lblEstado;
    private JButton btnRefrescar;

    // Lógica compartida: una única instancia de cada servicio
    private final ServicioEmparejamiento servicioEmparejamiento;
    private final GestorEquipos gestorEquipos;

    // Paneles de los módulos (no extienden JPanel; se obtiene su panel con getPanel())
    private final PanelEquipos panelEquipos;
    private final PanelEmparejamiento panelEmparejamiento;

    public VentanaPrincipal() {
        super("Matchmaking ELO - Liga Universitaria LoL Quito");

        // 1. Servicios: el gestor recibe el servicio para enviar a la cola los equipos que llegan a 5
        servicioEmparejamiento = new ServicioEmparejamiento();
        gestorEquipos = new GestorEquipos(servicioEmparejamiento);
        cargarDatosPrueba();

        // 2. Paneles de cada módulo, con los mismos servicios
        panelEquipos = new PanelEquipos(gestorEquipos);
        panelEmparejamiento = new PanelEmparejamiento(servicioEmparejamiento);
        tabsPrincipal.addTab("Conformación de equipos", panelEquipos.getPanel());
        tabsPrincipal.addTab("Emparejamiento de partidas", panelEmparejamiento.getPanel());

        // 3. Eventos: al cambiar de pestaña o pulsar Refrescar se actualiza todo
        tabsPrincipal.addChangeListener(e -> refrescarTodo());
        btnRefrescar.addActionListener(e -> refrescarTodo());

        // 4. Configuración de la ventana
        setContentPane(panelRaiz);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);

        actualizarEstado();
    }

    private void cargarDatosPrueba() {
        try {
            DatosPrueba.cargar(gestorEquipos);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudieron cargar los datos de prueba:\n" + ex.getMessage(),
                    "Datos de prueba", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** Pide a cada panel que vuelva a leer los datos y actualiza la barra de estado. */
    private void refrescarTodo() {
        panelEquipos.refrescar();
        panelEmparejamiento.refrescar();
        actualizarEstado();
    }

    private void actualizarEstado() {
        int equipos = gestorEquipos.listarEquipos().size();
        int enCola = servicioEmparejamiento.tamanoCola();
        lblEstado.setText("Equipos registrados: " + equipos + "   |   Equipos en cola: " + enCola);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Si falla, se usa el look and feel por defecto de Swing
        }
        // Swing debe crearse en el hilo de eventos (EDT)
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}

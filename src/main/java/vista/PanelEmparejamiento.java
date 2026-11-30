package vista;

import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import modelo.Equipo;
import modelo.Partida;
import modelo.SolicitudEmparejamiento;
import servicio.ServicioEmparejamiento;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Pestaña "Emparejamiento" – módulo M3: Emparejamiento de partidas.
 * Muestra la cola de espera y las partidas creadas; permite emparejar y simular la espera.
 * El diseño está en PanelEmparejamiento.form (GUI Designer de IntelliJ).
 *
 * Asignado a: Arauz Ariel.
 * Implementado por: Yépez Rafael (coordinador), con asistencia de Claude Code,
 * porque el integrante no pudo completarlo a tiempo.
 */
public class PanelEmparejamiento {

    private static final long SEGUNDOS_SIMULADOS = 30;

    // Componentes enlazados (binding) con PanelEmparejamiento.form
    private JPanel panelRaiz;
    private JButton btnEmparejar;
    private JButton btnSimularEspera;
    private JTable tablaCola;
    private JTable tablaPartidas;

    private final ServicioEmparejamiento servicio;
    private final DefaultTableModel modeloCola;
    private final DefaultTableModel modeloPartidas;

    public PanelEmparejamiento(ServicioEmparejamiento servicio) {
        this.servicio = servicio;

        modeloCola = crearModelo("Turno", "Equipo", "ELO promedio", "Rango actual", "Tiempo de espera");
        modeloPartidas = crearModelo("Partida", "Equipo 1", "Equipo 2", "Diferencia de ELO", "Estado");
        tablaCola.setModel(modeloCola);
        tablaPartidas.setModel(modeloPartidas);

        btnEmparejar.addActionListener(e -> emparejar());
        btnSimularEspera.addActionListener(e -> simularEspera());

        refrescar();
    }

    public JPanel getPanel() {
        return panelRaiz;
    }

    /** Vuelve a llenar la tabla de cola (en orden de atención) y la de partidas. */
    public void refrescar() {
        modeloCola.setRowCount(0);
        int turno = 1;
        for (SolicitudEmparejamiento solicitud : servicio.obtenerCola()) {
            Equipo equipo = solicitud.getEquipo();
            modeloCola.addRow(new Object[]{
                    turno++,
                    equipo.getNombre(),
                    equipo.calcularEloPromedio(),
                    "±" + solicitud.getRangoBusqueda(),
                    formatearEspera(servicio.segundosEspera(solicitud))
            });
        }

        modeloPartidas.setRowCount(0);
        for (Partida partida : servicio.obtenerPartidas()) {
            modeloPartidas.addRow(new Object[]{
                    "#" + partida.getId(),
                    partida.getEquipoA().getNombre(),
                    partida.getEquipoB().getNombre(),
                    partida.diferenciaElo(),
                    partida.getEstado()
            });
        }
    }

    private void emparejar() {
        if (servicio.tamanoCola() < 2) {
            JOptionPane.showMessageDialog(panelRaiz,
                    "No hay rivales disponibles: se necesitan al menos dos equipos en la cola.",
                    "Emparejamiento", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Partida partida = servicio.emparejar();
        if (partida == null) {
            // El primero de la cola es el que más espera y no encontró rival dentro de su rango
            SolicitudEmparejamiento primero = servicio.obtenerCola().get(0);
            JOptionPane.showMessageDialog(panelRaiz,
                    "El equipo " + primero.getEquipo().getNombre() + " (ELO " + primero.getEquipo().calcularEloPromedio()
                            + ") no tiene rivales dentro de su rango de ±" + primero.getRangoBusqueda() + ".\n"
                            + "Sigue esperando: su rango aumenta 50 puntos por cada 30 s de espera.",
                    "Emparejamiento", JOptionPane.WARNING_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(panelRaiz,
                    "Partida #" + partida.getId() + " creada: " + partida.getEquipoA().getNombre()
                            + " vs. " + partida.getEquipoB().getNombre() + "\n"
                            + "Diferencia de ELO: " + partida.diferenciaElo() + " puntos.",
                    "Emparejamiento", JOptionPane.INFORMATION_MESSAGE);
        }
        refrescar();
    }

    /** Suma 30 s de espera a todos los equipos de la cola, para demostrar la ampliación del rango. */
    private void simularEspera() {
        servicio.simularEspera(SEGUNDOS_SIMULADOS);
        refrescar();
    }

    private static String formatearEspera(long segundos) {
        return String.format("%d min %02d s", segundos / 60, segundos % 60);
    }

    private static DefaultTableModel crearModelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    {
// GUI initializer generated by IntelliJ IDEA GUI Designer
// >>> IMPORTANT!! <<<
// DO NOT EDIT OR ADD ANY CODE HERE!
        $$$setupUI$$$();
    }

    /**
     * Method generated by IntelliJ IDEA GUI Designer
     * >>> IMPORTANT!! <<<
     * DO NOT edit this method OR call it in your code!
     *
     * @noinspection ALL
     */
    private void $$$setupUI$$$() {
        panelRaiz = new JPanel();
        panelRaiz.setLayout(new GridLayoutManager(3, 1, new Insets(10, 10, 10, 10), 10, 10));
        final JPanel panel1 = new JPanel();
        panel1.setLayout(new GridLayoutManager(1, 3, new Insets(0, 0, 0, 0), 10, -1));
        panelRaiz.add(panel1, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        btnEmparejar = new JButton();
        btnEmparejar.setText("Emparejar");
        panel1.add(btnEmparejar, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        btnSimularEspera = new JButton();
        btnSimularEspera.setText("Simular espera (30 s)");
        panel1.add(btnSimularEspera, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label1 = new JLabel();
        label1.setText("Rango inicial ±200; aumenta 50 puntos por cada 30 s de espera.");
        panel1.add(label1, new GridConstraints(0, 2, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_CAN_GROW | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JScrollPane scrollPane1 = new JScrollPane();
        panelRaiz.add(scrollPane1, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        scrollPane1.setBorder(BorderFactory.createTitledBorder(null, "Cola de espera (sale primero el equipo que más espera)", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, null, null));
        tablaCola = new JTable();
        scrollPane1.setViewportView(tablaCola);
        final JScrollPane scrollPane2 = new JScrollPane();
        panelRaiz.add(scrollPane2, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        scrollPane2.setBorder(BorderFactory.createTitledBorder(null, "Partidas creadas", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, null, null));
        tablaPartidas = new JTable();
        scrollPane2.setViewportView(tablaPartidas);
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return panelRaiz;
    }
}

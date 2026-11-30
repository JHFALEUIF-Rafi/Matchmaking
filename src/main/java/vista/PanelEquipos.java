package vista;

import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import excepciones.EquipoDuplicadoException;
import excepciones.EquipoLlenoException;
import excepciones.JugadorNoEncontradoException;
import excepciones.JugadorYaAsignadoException;
import modelo.Equipo;
import modelo.Jugador;
import servicio.GestorEquipos;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Pestaña "Equipos" – módulo M2: Conformación de equipos.
 * Registra equipos armados, ingresa agentes libres y muestra los equipos y los jugadores sin equipo.
 * El diseño está en PanelEquipos.form (GUI Designer de IntelliJ).
 *
 * Asignado a: Murillo Michael.
 * Implementado por: Yépez Rafael (coordinador), con asistencia de Claude Code,
 * porque el integrante no pudo completarlo a tiempo.
 */
public class PanelEquipos {

    // Componentes enlazados (binding) con PanelEquipos.form
    private JPanel panelRaiz;
    private JTextField txtNombreEquipo;
    private JTextField txtNick1;
    private JTextField txtNick2;
    private JTextField txtNick3;
    private JTextField txtNick4;
    private JTextField txtNick5;
    private JButton btnRegistrarEquipo;
    private JTextField txtAgenteLibre;
    private JButton btnIngresarAgente;
    private JTable tablaEquipos;
    private JTable tablaJugadoresLibres;

    private final GestorEquipos gestor;
    private final DefaultTableModel modeloEquipos;
    private final DefaultTableModel modeloLibres;

    public PanelEquipos(GestorEquipos gestor) {
        this.gestor = gestor;

        modeloEquipos = crearModelo("Nombre", "Tipo", "Integrantes", "ELO promedio", "Estado");
        modeloLibres = crearModelo("Nickname", "ELO", "División");
        tablaEquipos.setModel(modeloEquipos);
        tablaJugadoresLibres.setModel(modeloLibres);

        btnRegistrarEquipo.addActionListener(e -> registrarEquipo());
        btnIngresarAgente.addActionListener(e -> ingresarAgente());

        // Doble clic en un jugador sin equipo: copia su nickname al campo de agente libre
        tablaJugadoresLibres.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = tablaJugadoresLibres.getSelectedRow();
                if (e.getClickCount() == 2 && fila >= 0) {
                    txtAgenteLibre.setText(String.valueOf(modeloLibres.getValueAt(fila, 0)));
                }
            }
        });

        refrescar();
    }

    public JPanel getPanel() {
        return panelRaiz;
    }

    /** Vuelve a llenar las dos tablas con los datos actuales del gestor. */
    public void refrescar() {
        modeloEquipos.setRowCount(0);
        for (Equipo equipo : gestor.listarEquipos()) {
            modeloEquipos.addRow(new Object[]{
                    equipo.getNombre(),
                    equipo.getTipo(),
                    equipo.getIntegrantes().size() + "/" + Equipo.MAX_INTEGRANTES,
                    equipo.calcularEloPromedio(),
                    gestor.obtenerEstado(equipo)
            });
        }

        modeloLibres.setRowCount(0);
        List<Jugador> libres = gestor.listarJugadoresSinEquipo();
        libres.sort(Comparator.comparingInt(Jugador::getEloActual));
        for (Jugador jugador : libres) {
            modeloLibres.addRow(new Object[]{jugador.getNickname(), jugador.getEloActual(), jugador.getDivision()});
        }
    }

    private void registrarEquipo() {
        try {
            // Las validaciones (nombre, duplicados, jugadores) las hace GestorEquipos
            Equipo equipo = gestor.registrarEquipoArmado(txtNombreEquipo.getText(), leerNicks());
            String mensaje = "Equipo " + equipo.getNombre() + " registrado (" + equipo.getTipo()
                    + ", ELO promedio " + equipo.calcularEloPromedio() + ").";
            if (equipo.estaCompleto()) {
                mensaje += "\nEstá completo y pasó a la cola de emparejamiento.";
            } else {
                mensaje += "\nTiene " + equipo.getIntegrantes().size() + "/" + Equipo.MAX_INTEGRANTES
                        + " jugadores y queda disponible para agentes libres.";
            }
            mostrarInfo(mensaje);
            limpiarCamposEquipo();
            refrescar();
        } catch (EquipoDuplicadoException | JugadorNoEncontradoException | JugadorYaAsignadoException
                 | EquipoLlenoException | IllegalArgumentException | IllegalStateException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void ingresarAgente() {
        String nick = txtAgenteLibre.getText().trim();
        if (nick.isEmpty()) {
            mostrarError("Ingrese el nickname del agente libre.");
            return;
        }
        try {
            Equipo equipo = gestor.ingresarAgenteLibre(nick);
            String mensaje = nick + " quedó en el equipo " + equipo.getNombre() + " (" + equipo.getTipo() + ", "
                    + equipo.getIntegrantes().size() + "/" + Equipo.MAX_INTEGRANTES
                    + ", ELO promedio " + equipo.calcularEloPromedio() + ").";
            if (equipo.estaCompleto()) {
                mensaje += "\nEl equipo se completó y pasó a la cola de emparejamiento.";
            }
            mostrarInfo(mensaje);
            txtAgenteLibre.setText("");
            refrescar();
        } catch (JugadorNoEncontradoException | JugadorYaAsignadoException | IllegalStateException ex) {
            mostrarError(ex.getMessage());
        }
    }

    /** Lee los cinco campos de nickname e ignora los vacíos. */
    private List<String> leerNicks() {
        List<String> nicks = new ArrayList<>();
        for (JTextField campo : new JTextField[]{txtNick1, txtNick2, txtNick3, txtNick4, txtNick5}) {
            String nick = campo.getText().trim();
            if (!nick.isEmpty()) {
                nicks.add(nick);
            }
        }
        return nicks;
    }

    private void limpiarCamposEquipo() {
        txtNombreEquipo.setText("");
        for (JTextField campo : new JTextField[]{txtNick1, txtNick2, txtNick3, txtNick4, txtNick5}) {
            campo.setText("");
        }
    }

    private static DefaultTableModel crearModelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    private void mostrarInfo(String mensaje) {
        JOptionPane.showMessageDialog(panelRaiz, mensaje, "Conformación de equipos", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(panelRaiz, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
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
        panelRaiz.setLayout(new GridLayoutManager(2, 2, new Insets(10, 10, 10, 10), 10, 10));
        final JPanel panel1 = new JPanel();
        panel1.setLayout(new GridLayoutManager(7, 2, new Insets(5, 5, 5, 5), -1, -1));
        panelRaiz.add(panel1, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_NORTH, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        panel1.setBorder(BorderFactory.createTitledBorder(null, "Equipo armado", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, null, null));
        final JLabel label1 = new JLabel();
        label1.setText("Nombre del equipo:");
        panel1.add(label1, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txtNombreEquipo = new JTextField();
        panel1.add(txtNombreEquipo, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(180, -1), null, 0, false));
        final JLabel label2 = new JLabel();
        label2.setText("Nickname 1:");
        panel1.add(label2, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txtNick1 = new JTextField();
        panel1.add(txtNick1, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(180, -1), null, 0, false));
        final JLabel label3 = new JLabel();
        label3.setText("Nickname 2:");
        panel1.add(label3, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txtNick2 = new JTextField();
        panel1.add(txtNick2, new GridConstraints(2, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(180, -1), null, 0, false));
        final JLabel label4 = new JLabel();
        label4.setText("Nickname 3:");
        panel1.add(label4, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txtNick3 = new JTextField();
        panel1.add(txtNick3, new GridConstraints(3, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(180, -1), null, 0, false));
        final JLabel label5 = new JLabel();
        label5.setText("Nickname 4:");
        panel1.add(label5, new GridConstraints(4, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txtNick4 = new JTextField();
        panel1.add(txtNick4, new GridConstraints(4, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(180, -1), null, 0, false));
        final JLabel label6 = new JLabel();
        label6.setText("Nickname 5:");
        panel1.add(label6, new GridConstraints(5, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txtNick5 = new JTextField();
        panel1.add(txtNick5, new GridConstraints(5, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(180, -1), null, 0, false));
        btnRegistrarEquipo = new JButton();
        btnRegistrarEquipo.setText("Registrar equipo");
        panel1.add(btnRegistrarEquipo, new GridConstraints(6, 0, 1, 2, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JPanel panel2 = new JPanel();
        panel2.setLayout(new GridLayoutManager(3, 2, new Insets(5, 5, 5, 5), -1, -1));
        panelRaiz.add(panel2, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_NORTH, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        panel2.setBorder(BorderFactory.createTitledBorder(null, "Agente libre", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, null, null));
        final JLabel label7 = new JLabel();
        label7.setText("Nickname:");
        panel2.add(label7, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txtAgenteLibre = new JTextField();
        panel2.add(txtAgenteLibre, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(180, -1), null, 0, false));
        btnIngresarAgente = new JButton();
        btnIngresarAgente.setText("Ingresar agente libre");
        panel2.add(btnIngresarAgente, new GridConstraints(1, 0, 1, 2, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label8 = new JLabel();
        label8.setText("Doble clic en un jugador sin equipo para copiar su nickname.");
        panel2.add(label8, new GridConstraints(2, 0, 1, 2, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JScrollPane scrollPane1 = new JScrollPane();
        panelRaiz.add(scrollPane1, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        scrollPane1.setBorder(BorderFactory.createTitledBorder(null, "Equipos registrados", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, null, null));
        tablaEquipos = new JTable();
        scrollPane1.setViewportView(tablaEquipos);
        final JScrollPane scrollPane2 = new JScrollPane();
        panelRaiz.add(scrollPane2, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        scrollPane2.setBorder(BorderFactory.createTitledBorder(null, "Jugadores sin equipo", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, null, null));
        tablaJugadoresLibres = new JTable();
        scrollPane2.setViewportView(tablaJugadoresLibres);
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return panelRaiz;
    }
}

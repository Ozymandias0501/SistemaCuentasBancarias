package vista;

import controlador.ControladorCuentas;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import modelo.Cuenta;
import modelo.CuentaAhorro;

/** Seccion principal: tabla de cuentas, busqueda, detalle y operaciones sobre la cuenta seleccionada. */
public class PanelCuentas extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final Color COLOR_AHORROS = new Color(0, 105, 60);
    private static final Color COLOR_CORRIENTE = new Color(0, 70, 140);

    private final ControladorCuentas controlador;
    private final Consumer<String> alCambiar;
    private final ModeloTablaCuentas modelo = new ModeloTablaCuentas();
    private final JTable tabla = new JTable(modelo);
    private final JTextField campoBusqueda = new JTextField(10);
    private final JTextArea areaDetalle = new JTextArea();
    private final JButton botonDepositar = new JButton("Depositar");
    private final JButton botonRetirar = new JButton("Retirar");

    /** alCambiar se ejecuta despues de cada operacion exitosa (la ventana guarda y actualiza). */
    public PanelCuentas(ControladorCuentas controlador, Consumer<String> alCambiar) {
        this.controlador = controlador;
        this.alCambiar = alCambiar;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(crearBarraBusqueda(), BorderLayout.NORTH);
        add(crearTabla(), BorderLayout.CENTER);
        add(crearDetalle(), BorderLayout.EAST);
        add(crearBotones(), BorderLayout.SOUTH);
        actualizarEstadoBotones();
    }

    // ---------- Construccion de la pantalla ----------

    private JPanel crearBarraBusqueda() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        campoBusqueda.setName("campoBusqueda");
        JButton buscar = new JButton("Buscar");
        buscar.setName("btnBuscar");
        buscar.addActionListener(e -> buscar());
        campoBusqueda.addActionListener(e -> buscar());
        barra.add(new JLabel("Número de cuenta:"));
        barra.add(campoBusqueda);
        barra.add(buscar);
        return barra;
    }

    private JScrollPane crearTabla() {
        tabla.setName("tabla");
        tabla.setRowHeight(24);
        tabla.setAutoCreateRowSorter(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setDefaultRenderer(Double.class, new RenderizadorSaldo());
        tabla.getColumnModel().getColumn(1).setCellRenderer(new RenderizadorTipo());
        tabla.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(170);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(150);
        tabla.getColumnModel().getColumn(6).setPreferredWidth(110);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarDetalle(cuentaSeleccionada());
                actualizarEstadoBotones();
            }
        });
        return new JScrollPane(tabla);
    }

    private JPanel crearDetalle() {
        areaDetalle.setEditable(false);
        areaDetalle.setName("areaDetalle");
        areaDetalle.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        areaDetalle.setBackground(getBackground());
        areaDetalle.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Detalle de la cuenta"));
        panel.setPreferredSize(new Dimension(250, 0));
        panel.add(areaDetalle, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearBotones() {
        JButton nuevaAhorros = new JButton("Nueva cuenta de ahorros");
        nuevaAhorros.setName("btnNuevaAhorros");
        nuevaAhorros.addActionListener(e -> nuevaCuenta(true));
        JButton nuevaCorriente = new JButton("Nueva cuenta corriente");
        nuevaCorriente.setName("btnNuevaCorriente");
        nuevaCorriente.addActionListener(e -> nuevaCuenta(false));
        botonDepositar.setName("btnDepositar");
        botonDepositar.addActionListener(e -> mover(true));
        botonRetirar.setName("btnRetirar");
        botonRetirar.addActionListener(e -> mover(false));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botones.add(nuevaAhorros);
        botones.add(nuevaCorriente);
        botones.add(botonDepositar);
        botones.add(botonRetirar);
        return botones;
    }

    // ---------- Acciones ----------

    public void refrescar() {
        Cuenta seleccionada = cuentaSeleccionada();
        modelo.setCuentas(controlador.getCuentas());
        if (seleccionada != null) {
            seleccionar(seleccionada);
        }
        mostrarDetalle(cuentaSeleccionada());
        actualizarEstadoBotones();
    }

    private void buscar() {
        try {
            seleccionar(controlador.buscarCuenta(campoBusqueda.getText()));
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Búsqueda de cuenta", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void nuevaCuenta(boolean esAhorro) {
        DialogoCuenta dialogo = new DialogoCuenta(ventana(), controlador, esAhorro);
        dialogo.setVisible(true);
        Cuenta nueva = dialogo.getCuentaRegistrada();
        if (nueva != null) {
            alCambiar.accept("Cuenta " + nueva.getNumero() + " registrada");
            seleccionar(nueva);
        }
    }

    private void mover(boolean esDeposito) {
        Cuenta cuenta = cuentaSeleccionada();
        if (cuenta == null) {
            return;
        }
        DialogoMovimiento dialogo = new DialogoMovimiento(ventana(), controlador, cuenta, esDeposito);
        dialogo.setVisible(true);
        if (dialogo.isRealizado()) {
            String accion = esDeposito ? "Depósito" : "Retiro";
            alCambiar.accept(accion + " de $ " + Cuenta.formatearMonto(dialogo.getMontoOperado())
                    + " en la cuenta " + cuenta.getNumero());
        }
    }

    // ---------- Seleccion y detalle ----------

    private Frame ventana() {
        return (Frame) SwingUtilities.getWindowAncestor(this);
    }

    private Cuenta cuentaSeleccionada() {
        int fila = tabla.getSelectedRow();
        return fila < 0 ? null : modelo.getCuenta(tabla.convertRowIndexToModel(fila));
    }

    private void seleccionar(Cuenta cuenta) {
        int indice = modelo.indiceDe(cuenta);
        if (indice >= 0) {
            int fila = tabla.convertRowIndexToView(indice);
            tabla.setRowSelectionInterval(fila, fila);
            tabla.scrollRectToVisible(tabla.getCellRect(fila, 0, true));
        }
    }

    private void actualizarEstadoBotones() {
        boolean hayCuenta = cuentaSeleccionada() != null;
        botonDepositar.setEnabled(hayCuenta);
        botonRetirar.setEnabled(hayCuenta);
    }

    private void mostrarDetalle(Cuenta cuenta) {
        if (cuenta == null) {
            areaDetalle.setText("Seleccione una cuenta\nde la tabla o búsquela\npor su número.");
            return;
        }
        String periodo = cuenta.getUltimoPeriodo() == null ? "ninguno" : cuenta.getUltimoPeriodo().toString();
        areaDetalle.setText("Cuenta N.° " + cuenta.getNumero()
                + "\nTipo: " + cuenta.getTipo()
                + "\n\nTitular:\n" + cuenta.getTitular().getNombre()
                + "\nCédula: " + cuenta.getTitular().getCedula()
                + "\n\nSaldo: $ " + Cuenta.formatearMonto(cuenta.getSaldo())
                + "\n" + cuenta.getEtiquetaPorcentaje() + ": " + cuenta.getPorcentaje() + " %"
                + "\n\nÚltimo periodo\naplicado: " + periodo);
    }

    // ---------- Presentacion de celdas ----------

    /** Colorea el tipo de cuenta para distinguir ahorros de corrientes. */
    private static class RenderizadorTipo extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean seleccionada,
                boolean foco, int fila, int columna) {
            Component c = super.getTableCellRendererComponent(t, valor, seleccionada, foco, fila, columna);
            c.setFont(c.getFont().deriveFont(Font.BOLD));
            if (!seleccionada) {
                c.setForeground(CuentaAhorro.TIPO.equals(valor) ? COLOR_AHORROS : COLOR_CORRIENTE);
            }
            return c;
        }
    }

    private static class RenderizadorSaldo extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        RenderizadorSaldo() {
            setHorizontalAlignment(RIGHT);
        }

        @Override
        protected void setValue(Object valor) {
            setText("$ " + Cuenta.formatearMonto((Double) valor));
        }
    }
}

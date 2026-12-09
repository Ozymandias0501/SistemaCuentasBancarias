package vista;

import controlador.ControladorCuentas;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import modelo.Cuenta;
import modelo.Titular;

/** Formulario para registrar una cuenta de ahorros o corriente junto con su titular. */
public class DialogoCuenta extends JDialog {

    private static final long serialVersionUID = 1L;

    private final ControladorCuentas controlador;
    private final boolean esAhorro;
    private final JTextField campoCedula = new JTextField(16);
    private final JTextField campoNombre = new JTextField(16);
    private final JTextField campoNumero = new JTextField(16);
    private final JTextField campoSaldo = new JTextField(16);
    private final JTextField campoPorcentaje = new JTextField(16);
    private final JLabel etiquetaTitular = new JLabel(" ");
    private final JLabel etiquetaError = new JLabel(" ");
    private Cuenta cuentaRegistrada;

    public DialogoCuenta(Frame propietario, ControladorCuentas controlador, boolean esAhorro) {
        super(propietario, esAhorro ? "Nueva cuenta de ahorros" : "Nueva cuenta corriente", true);
        this.controlador = controlador;
        this.esAhorro = esAhorro;
        construir();
        pack();
        setResizable(false);
        setLocationRelativeTo(propietario);
    }

    /** Devuelve la cuenta registrada o null si el usuario cancelo. */
    public Cuenta getCuentaRegistrada() {
        return cuentaRegistrada;
    }

    private void construir() {
        campoCedula.setName("campoCedula");
        campoNombre.setName("campoNombre");
        campoNumero.setName("campoNumero");
        campoSaldo.setName("campoSaldo");
        campoPorcentaje.setName("campoPorcentaje");
        campoNumero.setText(String.valueOf(controlador.siguienteNumeroCuenta()));
        // Si la cedula ya existe, se reutiliza ese titular
        campoCedula.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                buscarTitularExistente();
            }
        });

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(new EmptyBorder(16, 20, 8, 20));
        agregarFila(formulario, 0, "Cédula del titular:", campoCedula);
        agregarFila(formulario, 1, "Nombre del titular:", campoNombre);
        agregarFila(formulario, 2, "Número de cuenta:", campoNumero);
        agregarFila(formulario, 3, "Saldo inicial ($):", campoSaldo);
        agregarFila(formulario, 4, esAhorro ? "Interés (%):" : "Costo operativo (%):", campoPorcentaje);

        etiquetaTitular.setForeground(new Color(0, 105, 60));
        etiquetaError.setForeground(new Color(176, 0, 32));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(4, 4, 0, 4);
        c.gridy = 5;
        formulario.add(etiquetaTitular, c);
        c.gridy = 6;
        formulario.add(etiquetaError, c);

        JButton registrar = new JButton("Registrar");
        registrar.setName("btnRegistrar");
        registrar.addActionListener(e -> registrar());
        JButton cancelar = new JButton("Cancelar");
        cancelar.addActionListener(e -> dispose());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(cancelar);
        botones.add(registrar);

        setLayout(new BorderLayout());
        add(formulario, BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(registrar);
    }

    private void agregarFila(JPanel panel, int fila, String texto, JComponent campo) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = fila;
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        panel.add(new JLabel(texto), c);
        c.gridx = 1;
        panel.add(campo, c);
    }

    private void buscarTitularExistente() {
        Titular titular = controlador.buscarTitular(campoCedula.getText());
        if (titular != null) {
            campoNombre.setText(titular.getNombre());
            campoNombre.setEditable(false);
            etiquetaTitular.setText("Titular ya registrado: se usarán sus datos");
        } else if (!campoNombre.isEditable()) {
            campoNombre.setText("");
            campoNombre.setEditable(true);
            etiquetaTitular.setText(" ");
        }
    }

    private void registrar() {
        buscarTitularExistente();
        try {
            cuentaRegistrada = controlador.registrarCuenta(esAhorro, campoCedula.getText(), campoNombre.getText(),
                    campoNumero.getText(), campoSaldo.getText(), campoPorcentaje.getText());
            dispose();
        } catch (IllegalArgumentException e) {
            etiquetaError.setText("<html><body style='width:260px'>" + e.getMessage() + "</body></html>");
            pack();
        }
    }
}

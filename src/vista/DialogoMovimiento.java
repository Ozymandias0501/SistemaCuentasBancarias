package vista;

import controlador.ControladorCuentas;
import excepciones.DepositoInsuficienteException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import modelo.Cuenta;

/** Ventana para depositar o retirar de una cuenta. */
public class DialogoMovimiento extends JDialog {

    private static final long serialVersionUID = 1L;

    private final ControladorCuentas controlador;
    private final Cuenta cuenta;
    private final boolean esDeposito;
    private final JTextField campoMonto = new JTextField(12);
    private final JLabel etiquetaError = new JLabel(" ");
    private boolean realizado;
    private double montoOperado;

    public DialogoMovimiento(Frame propietario, ControladorCuentas controlador, Cuenta cuenta, boolean esDeposito) {
        super(propietario, esDeposito ? "Depositar" : "Retirar", true);
        this.controlador = controlador;
        this.cuenta = cuenta;
        this.esDeposito = esDeposito;
        construir();
        pack();
        setResizable(false);
        setLocationRelativeTo(propietario);
    }

    public boolean isRealizado() {
        return realizado;
    }

    public double getMontoOperado() {
        return montoOperado;
    }

    private void construir() {
        JPanel datos = new JPanel(new GridBagLayout());
        datos.setBorder(new EmptyBorder(16, 20, 8, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        datos.add(new JLabel("Cuenta " + cuenta.getNumero() + " (" + cuenta.getTipo() + ")"), c);
        c.gridy = 1;
        datos.add(new JLabel("Titular: " + cuenta.getTitular().getNombre()), c);
        c.gridy = 2;
        JLabel saldo = new JLabel("Saldo actual: $ " + Cuenta.formatearMonto(cuenta.getSaldo()));
        saldo.setName("etiquetaSaldoActual");
        datos.add(saldo, c);

        c.gridy = 3;
        c.gridwidth = 1;
        datos.add(new JLabel(esDeposito ? "Monto a depositar:" : "Monto a retirar:"), c);
        c.gridx = 1;
        campoMonto.setName("campoMonto");
        datos.add(campoMonto, c);

        c.gridx = 0;
        c.gridy = 4;
        c.gridwidth = 2;
        etiquetaError.setForeground(new java.awt.Color(176, 0, 32));
        datos.add(etiquetaError, c);

        JButton aceptar = new JButton(esDeposito ? "Depositar" : "Retirar");
        aceptar.setName("btnAceptar");
        aceptar.addActionListener(e -> aceptar());
        JButton cancelar = new JButton("Cancelar");
        cancelar.addActionListener(e -> dispose());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(cancelar);
        botones.add(aceptar);

        setLayout(new BorderLayout());
        add(datos, BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(aceptar);
    }

    private void aceptar() {
        try {
            if (esDeposito) {
                montoOperado = controlador.depositar(cuenta, campoMonto.getText());
            } else {
                montoOperado = controlador.retirar(cuenta, campoMonto.getText());
            }
            realizado = true;
            dispose();
        } catch (DepositoInsuficienteException | IllegalArgumentException e) {
            etiquetaError.setText("<html><body style='width:240px'>" + e.getMessage() + "</body></html>");
            pack();
        }
    }
}

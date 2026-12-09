package vista;

import controlador.ControladorCuentas;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import modelo.Cuenta;
import modelo.CuentaAhorro;
import modelo.CuentaCorriente;

/** Seccion con las estadisticas generales, organizadas en tarjetas. */
public class PanelEstadisticas extends JPanel {

    private static final long serialVersionUID = 1L;

    private final ControladorCuentas controlador;
    private final JLabel titulares = new JLabel();
    private final JLabel cuentas = new JLabel();
    private final JLabel ahorros = new JLabel();
    private final JLabel corrientes = new JLabel();
    private final JLabel saldoGeneral = new JLabel();
    private final JLabel saldoPromedio = new JLabel();
    private final JLabel mayorSaldo = new JLabel();
    private final JLabel menorSaldo = new JLabel();

    public PanelEstadisticas(ControladorCuentas controlador) {
        this.controlador = controlador;
        setLayout(new GridLayout(4, 2, 12, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        agregarTarjeta("Titulares registrados", titulares, "valorTitulares");
        agregarTarjeta("Cuentas registradas", cuentas, "valorCuentas");
        agregarTarjeta("Cuentas de ahorros", ahorros, "valorAhorros");
        agregarTarjeta("Cuentas corrientes", corrientes, "valorCorrientes");
        agregarTarjeta("Saldo general", saldoGeneral, "valorSaldoGeneral");
        agregarTarjeta("Saldo promedio por cuenta", saldoPromedio, "valorPromedio");
        agregarTarjeta("Mayor saldo", mayorSaldo, "valorMayor");
        agregarTarjeta("Menor saldo", menorSaldo, "valorMenor");
        refrescar();
    }

    private void agregarTarjeta(String titulo, JLabel valor, String nombre) {
        JLabel etiqueta = new JLabel(titulo);
        etiqueta.setForeground(Color.DARK_GRAY);
        valor.setName(nombre);
        valor.setFont(valor.getFont().deriveFont(Font.BOLD, 17f));
        JPanel tarjeta = new JPanel(new BorderLayout(0, 6));
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        tarjeta.add(etiqueta, BorderLayout.NORTH);
        tarjeta.add(valor, BorderLayout.CENTER);
        add(tarjeta);
    }

    public void refrescar() {
        int total = controlador.contarCuentas(null);
        double saldoTotal = controlador.sumarSaldos(null);
        titulares.setText(String.valueOf(controlador.contarTitulares()));
        cuentas.setText(String.valueOf(total));
        ahorros.setText(resumenTipo(CuentaAhorro.TIPO));
        corrientes.setText(resumenTipo(CuentaCorriente.TIPO));
        saldoGeneral.setText(dinero(saldoTotal));
        saldoPromedio.setText(total == 0 ? "—" : dinero(saldoTotal / total));
        mayorSaldo.setText(describir(controlador.cuentaMayorSaldo()));
        menorSaldo.setText(describir(controlador.cuentaMenorSaldo()));
    }

    private String resumenTipo(String tipo) {
        return controlador.contarCuentas(tipo) + "  ·  " + dinero(controlador.sumarSaldos(tipo));
    }

    private String describir(Cuenta cuenta) {
        return cuenta == null ? "—" : "Cuenta " + cuenta.getNumero() + "  ·  " + dinero(cuenta.getSaldo());
    }

    private String dinero(double monto) {
        return "$ " + Cuenta.formatearMonto(monto);
    }
}

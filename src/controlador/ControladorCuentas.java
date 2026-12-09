package controlador;

import excepciones.DepositoInsuficienteException;
import java.io.IOException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import modelo.Cuenta;
import modelo.CuentaAhorro;
import modelo.CuentaCorriente;
import modelo.Titular;
import servicios.GestorCuentas;

/**
 * Intermediario entre las ventanas y GestorCuentas: convierte el texto de los
 * formularios en datos validos y delega las reglas de negocio al gestor y al modelo.
 * No guarda en archivo: eso lo decide la ventana principal despues de cada cambio.
 */
public class ControladorCuentas {

    private final GestorCuentas gestor;

    public ControladorCuentas() {
        this(new GestorCuentas());
    }

    public ControladorCuentas(GestorCuentas gestor) {
        this.gestor = gestor;
    }

    // ---------- Datos y archivo ----------

    /** Carga el archivo y devuelve un aviso para el usuario (vacio si no hay nada que informar). */
    public String cargarDatos() throws IOException {
        gestor.cargar();
        StringBuilder aviso = new StringBuilder();
        if (gestor.isMigracionRealizada()) {
            aviso.append("Se convirtió el archivo del formato anterior: ").append(gestor.getRegistrosMigrados())
                    .append(" registros migrados y ").append(gestor.getRegistrosDescartados()).append(" descartados.\n");
            for (String motivo : gestor.getMotivosDescartados()) {
                aviso.append(" - ").append(motivo).append("\n");
            }
            aviso.append("Copia del archivo original: ").append(gestor.getRutaRespaldo()).append("\n");
        }
        if (gestor.getLineasIgnoradas() > 0) {
            aviso.append("Se ignoraron ").append(gestor.getLineasIgnoradas())
                    .append(" líneas inválidas. Copia del archivo: ").append(gestor.getRutaRespaldo()).append("\n");
        }
        return aviso.toString().trim();
    }

    public void guardar() throws IOException {
        gestor.guardar();
    }

    // ---------- Consultas ----------

    public List<Cuenta> getCuentas() {
        return gestor.getCuentas();
    }

    public int siguienteNumeroCuenta() {
        return gestor.siguienteNumeroCuenta();
    }

    public Titular buscarTitular(String cedula) {
        return gestor.buscarTitular(cedula.trim());
    }

    public Cuenta buscarCuenta(String numeroTexto) {
        int numero = leerEntero(numeroTexto, "número de cuenta");
        Cuenta cuenta = gestor.buscarCuenta(numero);
        if (cuenta == null) {
            throw new IllegalArgumentException("No existe la cuenta " + numero);
        }
        return cuenta;
    }

    public int contarTitulares() {
        return gestor.contarTitulares();
    }

    public int contarCuentas(String tipo) {
        return gestor.contarCuentas(tipo);
    }

    public double sumarSaldos(String tipo) {
        return gestor.sumarSaldos(tipo);
    }

    public Cuenta cuentaMayorSaldo() {
        return gestor.cuentaMayorSaldo();
    }

    public Cuenta cuentaMenorSaldo() {
        return gestor.cuentaMenorSaldo();
    }

    /** Periodos que se pueden aplicar: el mes actual y los 11 anteriores. */
    public List<YearMonth> periodosDisponibles() {
        List<YearMonth> periodos = new ArrayList<YearMonth>();
        YearMonth actual = YearMonth.now();
        for (int i = 0; i < 12; i++) {
            periodos.add(actual.minusMonths(i));
        }
        return periodos;
    }

    // ---------- Operaciones que modifican datos ----------

    public Cuenta registrarCuenta(boolean esAhorro, String cedula, String nombre, String numero,
            String saldo, String porcentaje) {
        String cedulaLimpia = cedula.trim();
        Titular titular = gestor.buscarTitular(cedulaLimpia);
        if (titular == null) {
            titular = new Titular(cedulaLimpia, nombre);
        }
        int numeroCuenta = leerEntero(numero, "número de cuenta");
        double saldoInicial = leerDecimal(saldo, "saldo inicial");
        double valorPorcentaje = leerDecimal(porcentaje, esAhorro ? "interés" : "costo operativo");

        Cuenta cuenta;
        if (esAhorro) {
            cuenta = new CuentaAhorro(numeroCuenta, titular, saldoInicial, valorPorcentaje);
        } else {
            cuenta = new CuentaCorriente(numeroCuenta, titular, saldoInicial, valorPorcentaje);
        }
        gestor.registrar(cuenta);
        return cuenta;
    }

    /** Deposita el monto escrito en el formulario y devuelve el valor depositado. */
    public double depositar(Cuenta cuenta, String montoTexto) throws DepositoInsuficienteException {
        double monto = leerDecimal(montoTexto, "monto");
        cuenta.depositar(monto);
        return monto;
    }

    /** Retira el monto escrito en el formulario y devuelve el valor retirado. */
    public double retirar(Cuenta cuenta, String montoTexto) throws DepositoInsuficienteException {
        double monto = leerDecimal(montoTexto, "monto");
        cuenta.retirar(monto);
        return monto;
    }

    public String aplicarPeriodo(YearMonth periodo) {
        if (periodo == null || periodo.isAfter(YearMonth.now())) {
            throw new IllegalArgumentException("No se puede aplicar un periodo futuro");
        }
        return gestor.aplicarPorcentajes(periodo);
    }

    // ---------- Conversion del texto de los formularios ----------

    private int leerEntero(String texto, String campo) {
        String limpio = texto == null ? "" : texto.trim();
        if (limpio.isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio");
        }
        try {
            return Integer.parseInt(limpio);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo " + campo + " debe ser un número entero válido");
        }
    }

    private double leerDecimal(String texto, String campo) {
        String limpio = texto == null ? "" : texto.trim().replace(',', '.');
        if (limpio.isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio");
        }
        try {
            double valor = Double.parseDouble(limpio);
            if (Double.isNaN(valor) || Double.isInfinite(valor)) {
                throw new NumberFormatException("valor no finito");
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo " + campo + " debe ser un número válido (ejemplo: 125.50)");
        }
    }
}

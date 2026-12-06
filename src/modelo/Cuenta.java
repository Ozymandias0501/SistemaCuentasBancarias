package modelo;

import excepciones.DepositoInsuficienteException;
import interfaces.OperacionesCuenta;
import java.time.YearMonth;
import java.util.Locale;

public abstract class Cuenta implements OperacionesCuenta {

    public static final double SALDO_MAXIMO = 1000000000000.0;

    private int numero;
    private double saldo;
    private Titular titular;
    // Ultimo periodo (mes) en que se aplico el interes o costo; null si nunca se ha aplicado
    private YearMonth ultimoPeriodo;

    public Cuenta() {
        this.numero = 1;
        this.saldo = 0;
        this.titular = new Titular();
    }

    public Cuenta(int numero, Titular titular, double saldo) {
        setNumero(numero);
        setTitular(titular);
        setSaldo(saldo);
    }

    public abstract String getTipo();

    public abstract String getEtiquetaPorcentaje();

    public abstract double getPorcentaje();

    @Override
    public abstract double aplicarPorcentaje() throws DepositoInsuficienteException;

    public static boolean saldoValido(double saldo) {
        return saldo >= 0 && saldo <= SALDO_MAXIMO;
    }

    public static boolean porcentajeValido(double porcentaje) {
        return porcentaje > 0 && porcentaje <= 100;
    }

    public static String formatearMonto(double monto) {
        return String.format(Locale.US, "%.2f", monto);
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        if (numero <= 0) {
            throw new IllegalArgumentException("El numero de cuenta debe ser mayor a cero");
        }
        this.numero = numero;
    }

    public double getSaldo() {
        return saldo;
    }

    public void setSaldo(double saldo) {
        if (!saldoValido(saldo)) {
            throw new IllegalArgumentException("El saldo debe estar entre 0 y " + formatearMonto(SALDO_MAXIMO));
        }
        this.saldo = Math.round(saldo * 100.0) / 100.0;
    }

    public Titular getTitular() {
        return titular;
    }

    public void setTitular(Titular titular) {
        if (titular == null) {
            throw new IllegalArgumentException("La cuenta debe tener un titular");
        }
        this.titular = titular;
    }

    public YearMonth getUltimoPeriodo() {
        return ultimoPeriodo;
    }

    public void setUltimoPeriodo(YearMonth ultimoPeriodo) {
        this.ultimoPeriodo = ultimoPeriodo;
    }

    /** Un periodo ya esta aplicado si no es posterior al ultimo periodo registrado. */
    public boolean periodoAplicado(YearMonth periodo) {
        return ultimoPeriodo != null && !periodo.isAfter(ultimoPeriodo);
    }

    /** Aplica el interes o costo una sola vez por periodo; evita cobros o intereses duplicados. */
    public double aplicarEnPeriodo(YearMonth periodo) throws DepositoInsuficienteException {
        if (periodoAplicado(periodo)) {
            return 0;
        }
        double variacion = aplicarPorcentaje();
        ultimoPeriodo = periodo;
        return variacion;
    }

    private void validarMonto(double monto) throws DepositoInsuficienteException {
        if (!(monto > 0) || Double.isInfinite(monto)) {
            throw new DepositoInsuficienteException("El monto debe ser un numero mayor a cero");
        }
    }

    @Override
    public void depositar(double monto) throws DepositoInsuficienteException {
        validarMonto(monto);
        setSaldo(saldo + monto);
    }

    /** Deposita un porcentaje de una base (por ejemplo, el interes sobre el saldo). */
    public void depositar(double base, double porcentaje) throws DepositoInsuficienteException {
        depositar(base * (porcentaje / 100.0));
    }

    @Override
    public void retirar(double monto) throws DepositoInsuficienteException {
        validarMonto(monto);
        if (monto > saldo) {
            throw new DepositoInsuficienteException("Saldo insuficiente. Saldo disponible: " + formatearMonto(saldo));
        }
        setSaldo(saldo - monto);
    }

    /** Retira un porcentaje de una base (por ejemplo, el costo operativo sobre el saldo). */
    public void retirar(double base, double porcentaje) throws DepositoInsuficienteException {
        retirar(base * (porcentaje / 100.0));
    }

    @Override
    public String toString() {
        return "Cuenta " + numero + " | " + getTipo() + " | " + titular + " | Saldo: " + formatearMonto(saldo)
                + " | " + getEtiquetaPorcentaje() + ": " + getPorcentaje() + "%";
    }
}

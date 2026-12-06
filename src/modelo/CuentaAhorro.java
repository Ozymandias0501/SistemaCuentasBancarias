package modelo;

import excepciones.DepositoInsuficienteException;

public class CuentaAhorro extends Cuenta {

    public static final String TIPO = "AHORROS";

    private double interes;

    public CuentaAhorro() {
        super();
        this.interes = 1;
    }

    public CuentaAhorro(int numero, Titular titular, double saldo, double interes) {
        super(numero, titular, saldo);
        setInteres(interes);
    }

    public double getInteres() {
        return interes;
    }

    public void setInteres(double interes) {
        if (!porcentajeValido(interes)) {
            throw new IllegalArgumentException("El interes debe ser mayor a 0 y menor o igual a 100");
        }
        this.interes = interes;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getEtiquetaPorcentaje() {
        return "Interes";
    }

    @Override
    public double getPorcentaje() {
        return interes;
    }

    /** Regla original: el interes incrementa el saldo. */
    @Override
    public double aplicarPorcentaje() throws DepositoInsuficienteException {
        double antes = getSaldo();
        if (antes > 0) {
            depositar(antes, interes);
        }
        return getSaldo() - antes;
    }
}

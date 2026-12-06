package modelo;

import excepciones.DepositoInsuficienteException;

public class CuentaCorriente extends Cuenta {

    public static final String TIPO = "CORRIENTE";

    private double costoOperaciones;

    public CuentaCorriente() {
        super();
        this.costoOperaciones = 1;
    }

    public CuentaCorriente(int numero, Titular titular, double saldo, double costoOperaciones) {
        super(numero, titular, saldo);
        setCostoOperaciones(costoOperaciones);
    }

    public double getCostoOperaciones() {
        return costoOperaciones;
    }

    public void setCostoOperaciones(double costoOperaciones) {
        if (!porcentajeValido(costoOperaciones)) {
            throw new IllegalArgumentException("El costo operativo debe ser mayor a 0 y menor o igual a 100");
        }
        this.costoOperaciones = costoOperaciones;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getEtiquetaPorcentaje() {
        return "Costo operativo";
    }

    @Override
    public double getPorcentaje() {
        return costoOperaciones;
    }

    /** Regla original: el costo operativo reduce el saldo. */
    @Override
    public double aplicarPorcentaje() throws DepositoInsuficienteException {
        double antes = getSaldo();
        if (antes > 0) {
            retirar(antes, costoOperaciones);
        }
        return getSaldo() - antes;
    }
}

package interfaces;

import excepciones.DepositoInsuficienteException;

/** Operaciones que toda cuenta bancaria debe ofrecer. */
public interface OperacionesCuenta {

    void depositar(double monto) throws DepositoInsuficienteException;

    void retirar(double monto) throws DepositoInsuficienteException;

    /** Aplica el interes (ahorros) o el costo operativo (corriente) y devuelve la variacion del saldo. */
    double aplicarPorcentaje() throws DepositoInsuficienteException;
}

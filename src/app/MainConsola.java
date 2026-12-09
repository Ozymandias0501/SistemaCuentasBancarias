package app;

import excepciones.DepositoInsuficienteException;
import java.io.IOException;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.NoSuchElementException;
import modelo.Cuenta;
import modelo.CuentaAhorro;
import modelo.CuentaCorriente;
import modelo.Titular;
import servicios.GestorCuentas;

public class MainConsola {

    private static final Consola consola = new Consola();
    private static final GestorCuentas gestor = new GestorCuentas();

    public static void main(String[] args) {
        int opcion = -1;
        cargarDatos();
        try {
            do {
                mostrarMenu();
                opcion = consola.leerEntero("Seleccione una opcion: ");
                switch (opcion) {
                    case 1:
                        registrarCuenta(true);
                        break;
                    case 2:
                        registrarCuenta(false);
                        break;
                    case 3:
                        consultarCuentas();
                        break;
                    case 4:
                        buscarCuenta();
                        break;
                    case 5:
                        depositar();
                        break;
                    case 6:
                        retirar();
                        break;
                    case 7:
                        aplicarPorcentajes();
                        break;
                    case 8:
                        mostrarEstadisticas();
                        break;
                    case 0:
                        if (!guardarDatos() && !consola.confirmar("Los cambios no se pudieron guardar. Salir de todas formas?")) {
                            opcion = -1;
                        }
                        break;
                    default:
                        System.out.println("Opcion invalida. Elija un numero entre 0 y 8.");
                }
            } while (opcion != 0);
            System.out.println("Hasta pronto.");
        } catch (NoSuchElementException e) {
            System.out.println("\nEntrada finalizada. Cerrando el programa.");
            guardarDatos();
        } finally {
            consola.cerrar();
        }
    }

    // ---------- Presentacion ----------

    private static void mostrarMenu() {
        System.out.println("\n==============================================");
        System.out.println("        SISTEMA DE CUENTAS BANCARIAS");
        System.out.println("==============================================");
        System.out.println(" 1. Registrar cuenta de ahorros");
        System.out.println(" 2. Registrar cuenta corriente");
        System.out.println(" 3. Consultar todas las cuentas");
        System.out.println(" 4. Buscar cuenta y consultar saldo");
        System.out.println(" 5. Depositar");
        System.out.println(" 6. Retirar");
        System.out.println(" 7. Aplicar intereses y costos");
        System.out.println(" 8. Estadisticas");
        System.out.println(" 0. Salir");
        System.out.println("----------------------------------------------");
    }

    private static void titulo(String texto) {
        System.out.println("\n--- " + texto + " ---");
    }

    // ---------- Datos ----------

    private static void cargarDatos() {
        try {
            gestor.cargar();
            if (gestor.isMigracionRealizada()) {
                System.out.println("Se convirtio el archivo del formato anterior: " + gestor.getRegistrosMigrados()
                        + " registros migrados, " + gestor.getRegistrosDescartados() + " descartados por datos incompletos o invalidos.");
                List<String> motivos = gestor.getMotivosDescartados();
                for (int i = 0; i < motivos.size(); i++) {
                    System.out.println("  - " + motivos.get(i));
                }
                System.out.println("Copia del archivo original: " + gestor.getRutaRespaldo());
            }
            if (gestor.getLineasIgnoradas() > 0) {
                System.out.println("ADVERTENCIA: se ignoraron " + gestor.getLineasIgnoradas()
                        + " lineas invalidas. Copia del archivo: " + gestor.getRutaRespaldo());
            }
            System.out.println("Cuentas cargadas: " + gestor.getCuentas().size());
        } catch (IOException e) {
            System.out.println("ADVERTENCIA: " + e.getMessage());
        }
    }

    /** Guarda los datos; devuelve false si no fue posible. */
    private static boolean guardarDatos() {
        try {
            gestor.guardar();
            return true;
        } catch (IOException e) {
            System.out.println("ADVERTENCIA: " + e.getMessage());
            return false;
        }
    }

    // ---------- Lectura de datos con validacion ----------

    private static String pedirCedula() {
        String cedula = consola.leerTexto("Cedula del titular (10 digitos, 0 = volver): ");
        while (!cedula.equals("0") && !Titular.cedulaValida(cedula)) {
            System.out.println("ERROR: la cedula debe tener exactamente 10 digitos numericos");
            cedula = consola.leerTexto("Cedula del titular (10 digitos, 0 = volver): ");
        }
        return cedula;
    }

    private static String pedirNombre() {
        String nombre = consola.leerTexto("Nombre del titular: ");
        while (!Titular.nombreValido(nombre)) {
            System.out.println("ERROR: minimo 2 caracteres y sin el simbolo ';'");
            nombre = consola.leerTexto("Nombre del titular: ");
        }
        return nombre;
    }

    /** Devuelve el titular existente o uno nuevo; null si el usuario decide volver. */
    private static Titular pedirTitular() {
        String cedula = pedirCedula();
        if (cedula.equals("0")) {
            return null;
        }
        Titular existente = gestor.buscarTitular(cedula);
        if (existente != null) {
            System.out.println("Titular ya registrado: " + existente);
            return existente;
        }
        return new Titular(cedula, pedirNombre());
    }

    private static int pedirNumeroNuevo() {
        int numero = consola.leerEntero("Numero de cuenta (0 = volver): ");
        while (numero < 0 || gestor.buscarCuenta(numero) != null) {
            if (numero < 0) {
                System.out.println("ERROR: el numero no puede ser negativo");
            } else {
                System.out.println("ERROR: ya existe la cuenta " + numero);
            }
            numero = consola.leerEntero("Numero de cuenta (0 = volver): ");
        }
        return numero;
    }

    private static double pedirSaldoInicial() {
        double saldo = consola.leerDecimal("Saldo inicial: ");
        while (!Cuenta.saldoValido(saldo)) {
            System.out.println("ERROR: el saldo debe estar entre 0 y " + Cuenta.formatearMonto(Cuenta.SALDO_MAXIMO));
            saldo = consola.leerDecimal("Saldo inicial: ");
        }
        return saldo;
    }

    private static double pedirPorcentaje(String etiqueta) {
        double porcentaje = consola.leerDecimal(etiqueta + " (% por periodo, mayor a 0 y hasta 100): ");
        while (!Cuenta.porcentajeValido(porcentaje)) {
            System.out.println("ERROR: el porcentaje debe ser mayor a 0 y menor o igual a 100");
            porcentaje = consola.leerDecimal(etiqueta + " (% por periodo, mayor a 0 y hasta 100): ");
        }
        return porcentaje;
    }

    /** Pide el numero de una cuenta existente; null si el usuario decide volver. */
    private static Cuenta pedirCuentaExistente() {
        int numero = consola.leerEntero("Numero de cuenta (0 = volver): ");
        while (numero != 0 && gestor.buscarCuenta(numero) == null) {
            System.out.println("ERROR: no existe la cuenta " + numero);
            numero = consola.leerEntero("Numero de cuenta (0 = volver): ");
        }
        return numero == 0 ? null : gestor.buscarCuenta(numero);
    }

    private static YearMonth pedirPeriodo() {
        YearMonth actual = YearMonth.now();
        YearMonth periodo = null;
        while (periodo == null) {
            String texto = consola.leerTexto("Periodo a aplicar (AAAA-MM, Enter = " + actual + "): ");
            try {
                periodo = texto.isEmpty() ? actual : YearMonth.parse(texto);
                if (periodo.isAfter(actual)) {
                    System.out.println("ERROR: no se puede aplicar un periodo futuro");
                    periodo = null;
                }
            } catch (DateTimeParseException e) {
                System.out.println("ERROR: use el formato AAAA-MM (ejemplo: 2026-12)");
            }
        }
        return periodo;
    }

    // ---------- Operaciones del menu ----------

    private static void registrarCuenta(boolean esAhorro) {
        titulo(esAhorro ? "REGISTRAR CUENTA DE AHORROS" : "REGISTRAR CUENTA CORRIENTE");
        Titular titular = pedirTitular();
        if (titular == null) {
            System.out.println("Operacion cancelada.");
            return;
        }
        int numero = pedirNumeroNuevo();
        if (numero == 0) {
            System.out.println("Operacion cancelada.");
            return;
        }
        double saldo = pedirSaldoInicial();
        Cuenta cuenta;
        if (esAhorro) {
            cuenta = new CuentaAhorro(numero, titular, saldo, pedirPorcentaje("Interes"));
        } else {
            cuenta = new CuentaCorriente(numero, titular, saldo, pedirPorcentaje("Costo operativo"));
        }
        try {
            gestor.registrar(cuenta);
            guardarDatos();
            System.out.println("Cuenta registrada correctamente:\n  " + cuenta);
        } catch (IllegalArgumentException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    private static void consultarCuentas() {
        titulo("CUENTAS REGISTRADAS");
        List<Cuenta> cuentas = gestor.getCuentas();
        if (cuentas.isEmpty()) {
            System.out.println("No hay cuentas registradas.");
            return;
        }
        System.out.println(String.format("%-8s %-10s %-12s %-20s %14s  %s", "Cuenta", "Tipo", "Cedula", "Titular", "Saldo", "Porcentaje"));
        System.out.println("---------------------------------------------------------------------------------");
        for (int i = 0; i < cuentas.size(); i++) {
            Cuenta c = cuentas.get(i);
            System.out.println(String.format("%-8d %-10s %-12s %-20.20s %14s  %s %s%%", c.getNumero(), c.getTipo(),
                    c.getTitular().getCedula(), c.getTitular().getNombre(), Cuenta.formatearMonto(c.getSaldo()),
                    c.getEtiquetaPorcentaje(), c.getPorcentaje()));
        }
        System.out.println("Total de cuentas: " + cuentas.size());
    }

    private static void buscarCuenta() {
        titulo("BUSCAR CUENTA");
        Cuenta cuenta = pedirCuentaExistente();
        if (cuenta == null) {
            System.out.println("Operacion cancelada.");
            return;
        }
        String periodo = cuenta.getUltimoPeriodo() == null ? "ninguno" : cuenta.getUltimoPeriodo().toString();
        System.out.println("Numero de cuenta : " + cuenta.getNumero());
        System.out.println("Tipo             : " + cuenta.getTipo());
        System.out.println("Titular          : " + cuenta.getTitular());
        System.out.println("Saldo disponible : " + Cuenta.formatearMonto(cuenta.getSaldo()));
        System.out.println(String.format("%-17s: %s%%", cuenta.getEtiquetaPorcentaje(), cuenta.getPorcentaje()));
        System.out.println("Ultimo periodo   : " + periodo);
    }

    private static void depositar() {
        titulo("DEPOSITO");
        Cuenta cuenta = pedirCuentaExistente();
        if (cuenta == null) {
            System.out.println("Operacion cancelada.");
            return;
        }
        System.out.println("Saldo actual: " + Cuenta.formatearMonto(cuenta.getSaldo()));
        double monto = consola.leerDecimal("Monto a depositar (0 = cancelar): ");
        if (monto == 0) {
            System.out.println("Operacion cancelada.");
            return;
        }
        try {
            cuenta.depositar(monto);
            guardarDatos();
            System.out.println("Deposito realizado. Nuevo saldo: " + Cuenta.formatearMonto(cuenta.getSaldo()));
        } catch (DepositoInsuficienteException | IllegalArgumentException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    private static void retirar() {
        titulo("RETIRO");
        Cuenta cuenta = pedirCuentaExistente();
        if (cuenta == null) {
            System.out.println("Operacion cancelada.");
            return;
        }
        System.out.println("Saldo actual: " + Cuenta.formatearMonto(cuenta.getSaldo()));
        double monto = consola.leerDecimal("Monto a retirar (0 = cancelar): ");
        if (monto == 0) {
            System.out.println("Operacion cancelada.");
            return;
        }
        try {
            cuenta.retirar(monto);
            guardarDatos();
            System.out.println("Retiro realizado. Nuevo saldo: " + Cuenta.formatearMonto(cuenta.getSaldo()));
        } catch (DepositoInsuficienteException | IllegalArgumentException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    private static void aplicarPorcentajes() {
        titulo("APLICAR INTERESES Y COSTOS");
        if (gestor.getCuentas().isEmpty()) {
            System.out.println("No hay cuentas registradas.");
            return;
        }
        YearMonth periodo = pedirPeriodo();
        if (!consola.confirmar("Aplicar intereses y costos del periodo " + periodo + " a todas las cuentas")) {
            System.out.println("Operacion cancelada.");
            return;
        }
        System.out.println(gestor.aplicarPorcentajes(periodo));
        guardarDatos();
    }

    private static void mostrarEstadisticas() {
        titulo("ESTADISTICAS");
        System.out.println(gestor.estadisticas());
    }
}

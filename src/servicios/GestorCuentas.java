package servicios;

import excepciones.DepositoInsuficienteException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import modelo.Cuenta;
import modelo.CuentaAhorro;
import modelo.CuentaCorriente;
import modelo.Titular;

/** Administra la coleccion de cuentas, sus estadisticas y el archivo de datos. */
public class GestorCuentas {

    public static final String RUTA_POR_DEFECTO = "datos/cuentas.txt";

    private static final String ENCABEZADO = "# Cuentas v2: TIPO;numero;cedula;nombre;saldo;porcentaje;ultimoPeriodo";
    private static final String SIN_PERIODO = "-";
    private static final String MARCA_FORMATO_ANTERIOR = "REGISTRO";

    private final String ruta;
    private final ArrayList<Cuenta> cuentas = new ArrayList<Cuenta>();
    private int lineasIgnoradas;
    private int registrosMigrados;
    private int registrosDescartados;
    private boolean migracionRealizada;
    private String rutaRespaldo = "";
    private final ArrayList<String> motivosDescartados = new ArrayList<String>();

    public GestorCuentas() {
        this(RUTA_POR_DEFECTO);
    }

    public GestorCuentas(String ruta) {
        this.ruta = ruta;
    }

    public List<Cuenta> getCuentas() {
        return Collections.unmodifiableList(cuentas);
    }

    public int getLineasIgnoradas() {
        return lineasIgnoradas;
    }

    public int getRegistrosMigrados() {
        return registrosMigrados;
    }

    public int getRegistrosDescartados() {
        return registrosDescartados;
    }

    public List<String> getMotivosDescartados() {
        return Collections.unmodifiableList(motivosDescartados);
    }

    public boolean isMigracionRealizada() {
        return migracionRealizada;
    }

    public String getRutaRespaldo() {
        return rutaRespaldo;
    }

    // ---------- Operaciones sobre la coleccion ----------

    /** Devuelve la cuenta con ese numero o null si no existe. */
    public Cuenta buscarCuenta(int numero) {
        for (int i = 0; i < cuentas.size(); i++) {
            if (cuentas.get(i).getNumero() == numero) {
                return cuentas.get(i);
            }
        }
        return null;
    }

    /** Devuelve el titular con esa cedula (de cualquiera de sus cuentas) o null si no existe. */
    public Titular buscarTitular(String cedula) {
        for (int i = 0; i < cuentas.size(); i++) {
            if (cuentas.get(i).getTitular().getCedula().equals(cedula)) {
                return cuentas.get(i).getTitular();
            }
        }
        return null;
    }

    /** Sugiere el siguiente numero libre: el mayor numero existente mas uno. */
    public int siguienteNumeroCuenta() {
        int mayor = 0;
        for (int i = 0; i < cuentas.size(); i++) {
            if (cuentas.get(i).getNumero() > mayor) {
                mayor = cuentas.get(i).getNumero();
            }
        }
        return mayor + 1;
    }

    public void registrar(Cuenta cuenta) {
        if (buscarCuenta(cuenta.getNumero()) != null) {
            throw new IllegalArgumentException("Ya existe la cuenta " + cuenta.getNumero());
        }
        Titular existente = buscarTitular(cuenta.getTitular().getCedula());
        if (existente != null && !existente.getNombre().equals(cuenta.getTitular().getNombre())) {
            throw new IllegalArgumentException("La cédula " + existente.getCedula()
                    + " ya pertenece a " + existente.getNombre());
        }
        cuentas.add(cuenta);
    }

    /** Aplica intereses y costos del periodo a todas las cuentas y devuelve un informe. */
    public String aplicarPorcentajes(YearMonth periodo) {
        StringBuilder informe = new StringBuilder();
        double intereses = 0;
        double costos = 0;
        int aplicadas = 0;
        int omitidas = 0;
        for (int i = 0; i < cuentas.size(); i++) {
            Cuenta cuenta = cuentas.get(i);
            if (cuenta.periodoAplicado(periodo)) {
                omitidas++;
                informe.append("Cuenta ").append(cuenta.getNumero()).append(": omitida, ya tiene aplicado el periodo ")
                        .append(cuenta.getUltimoPeriodo()).append(System.lineSeparator());
                continue;
            }
            try {
                double variacion = cuenta.aplicarEnPeriodo(periodo);
                if (variacion > 0) {
                    intereses += variacion;
                } else {
                    costos -= variacion;
                }
                aplicadas++;
                informe.append(String.format(Locale.US, "Cuenta %d (%s): %+.2f -> saldo %s%n", cuenta.getNumero(),
                        cuenta.getTipo(), variacion, Cuenta.formatearMonto(cuenta.getSaldo())));
            } catch (DepositoInsuficienteException e) {
                informe.append("Cuenta ").append(cuenta.getNumero()).append(": ERROR ").append(e.getMessage())
                        .append(System.lineSeparator());
            }
        }
        informe.append("Periodo ").append(periodo).append(" | Aplicadas: ").append(aplicadas)
                .append(" | Omitidas: ").append(omitidas)
                .append(" | Intereses: ").append(Cuenta.formatearMonto(intereses))
                .append(" | Costos: ").append(Cuenta.formatearMonto(costos));
        return informe.toString();
    }

    /** Cuenta las cuentas de un tipo (null = todas). */
    public int contarCuentas(String tipo) {
        int total = 0;
        for (int i = 0; i < cuentas.size(); i++) {
            if (tipo == null || tipo.equals(cuentas.get(i).getTipo())) {
                total++;
            }
        }
        return total;
    }

    /** Suma los saldos de un tipo de cuenta (null = todas). */
    public double sumarSaldos(String tipo) {
        double suma = 0;
        for (int i = 0; i < cuentas.size(); i++) {
            if (tipo == null || tipo.equals(cuentas.get(i).getTipo())) {
                suma += cuentas.get(i).getSaldo();
            }
        }
        return suma;
    }

    public int contarTitulares() {
        ArrayList<String> cedulas = new ArrayList<String>();
        for (int i = 0; i < cuentas.size(); i++) {
            if (!cedulas.contains(cuentas.get(i).getTitular().getCedula())) {
                cedulas.add(cuentas.get(i).getTitular().getCedula());
            }
        }
        return cedulas.size();
    }

    /** Devuelve la cuenta de mayor saldo o null si no hay cuentas. */
    public Cuenta cuentaMayorSaldo() {
        Cuenta mayor = null;
        for (int i = 0; i < cuentas.size(); i++) {
            if (mayor == null || cuentas.get(i).getSaldo() > mayor.getSaldo()) {
                mayor = cuentas.get(i);
            }
        }
        return mayor;
    }

    /** Devuelve la cuenta de menor saldo o null si no hay cuentas. */
    public Cuenta cuentaMenorSaldo() {
        Cuenta menor = null;
        for (int i = 0; i < cuentas.size(); i++) {
            if (menor == null || cuentas.get(i).getSaldo() < menor.getSaldo()) {
                menor = cuentas.get(i);
            }
        }
        return menor;
    }

    public String estadisticas() {
        String sep = System.lineSeparator();
        StringBuilder resumen = new StringBuilder();
        resumen.append("Titulares: ").append(contarTitulares()).append(sep);
        resumen.append("Cuentas: ").append(cuentas.size()).append(" (ahorros: ").append(contarCuentas(CuentaAhorro.TIPO))
                .append(", corrientes: ").append(contarCuentas(CuentaCorriente.TIPO)).append(")");
        if (!cuentas.isEmpty()) {
            double total = sumarSaldos(null);
            Cuenta mayor = cuentaMayorSaldo();
            Cuenta menor = cuentaMenorSaldo();
            resumen.append(sep).append("Saldo en ahorros: ").append(Cuenta.formatearMonto(sumarSaldos(CuentaAhorro.TIPO)));
            resumen.append(sep).append("Saldo en corrientes: ").append(Cuenta.formatearMonto(sumarSaldos(CuentaCorriente.TIPO)));
            resumen.append(sep).append("Saldo general: ").append(Cuenta.formatearMonto(total));
            resumen.append(sep).append("Saldo promedio por cuenta: ").append(Cuenta.formatearMonto(total / cuentas.size()));
            resumen.append(sep).append("Mayor saldo: cuenta ").append(mayor.getNumero())
                    .append(" (").append(Cuenta.formatearMonto(mayor.getSaldo())).append(")");
            resumen.append(sep).append("Menor saldo: cuenta ").append(menor.getNumero())
                    .append(" (").append(Cuenta.formatearMonto(menor.getSaldo())).append(")");
        }
        return resumen.toString();
    }

    // ---------- Persistencia ----------

    public void guardar() throws IOException {
        File archivo = new File(ruta);
        File carpeta = archivo.getAbsoluteFile().getParentFile();
        if (carpeta != null && !carpeta.exists() && !carpeta.mkdirs()) {
            throw new IOException("No se pudo crear la carpeta " + carpeta.getPath());
        }
        BufferedWriter escritor = null;
        try {
            escritor = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8));
            escritor.write(ENCABEZADO);
            escritor.newLine();
            for (int i = 0; i < cuentas.size(); i++) {
                escritor.write(formatearRegistro(cuentas.get(i)));
                escritor.newLine();
            }
            escritor.flush();
        } catch (IOException e) {
            throw new IOException("No se pudo guardar el archivo " + ruta + ": " + e.getMessage(), e);
        } finally {
            cerrar(escritor);
        }
    }

    public void cargar() throws IOException {
        cuentas.clear();
        lineasIgnoradas = 0;
        registrosMigrados = 0;
        registrosDescartados = 0;
        motivosDescartados.clear();
        migracionRealizada = false;
        File archivo = new File(ruta);
        if (!archivo.exists()) {
            return;
        }
        List<String> lineas = leerLineas(archivo);
        if (esFormatoAnterior(lineas)) {
            migrarFormatoAnterior(lineas);
        } else {
            cargarFormatoActual(lineas);
        }
    }

    private List<String> leerLineas(File archivo) throws IOException {
        ArrayList<String> lineas = new ArrayList<String>();
        BufferedReader lector = null;
        try {
            lector = new BufferedReader(new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8));
            String linea = lector.readLine();
            while (linea != null) {
                lineas.add(linea);
                linea = lector.readLine();
            }
        } catch (IOException e) {
            throw new IOException("No se pudo leer el archivo " + ruta + ": " + e.getMessage(), e);
        } finally {
            cerrar(lector);
        }
        return lineas;
    }

    private void cargarFormatoActual(List<String> lineas) throws IOException {
        for (int i = 0; i < lineas.size(); i++) {
            String linea = lineas.get(i).trim();
            if (!linea.isEmpty() && !linea.startsWith("#")) {
                try {
                    registrar(leerRegistro(linea));
                } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException | DateTimeParseException e) {
                    lineasIgnoradas++;
                }
            }
        }
        if (lineasIgnoradas > 0) {
            respaldar("cuentas_lineas_invalidas.txt", true);
        }
    }

    private String formatearRegistro(Cuenta cuenta) {
        String periodo = cuenta.getUltimoPeriodo() == null ? SIN_PERIODO : cuenta.getUltimoPeriodo().toString();
        return cuenta.getTipo() + ";" + cuenta.getNumero() + ";" + cuenta.getTitular().getCedula() + ";"
                + cuenta.getTitular().getNombre() + ";" + cuenta.getSaldo() + ";" + cuenta.getPorcentaje() + ";" + periodo;
    }

    private Cuenta leerRegistro(String linea) {
        String[] p = linea.split(";", -1);
        Cuenta cuenta = crearCuenta(p[0], Integer.parseInt(p[1]), obtenerTitular(p[2], p[3]),
                Double.parseDouble(p[4]), Double.parseDouble(p[5]));
        if (!p[6].equals(SIN_PERIODO)) {
            cuenta.setUltimoPeriodo(YearMonth.parse(p[6]));
        }
        return cuenta;
    }

    private Cuenta crearCuenta(String tipo, int numero, Titular titular, double saldo, double porcentaje) {
        if (CuentaAhorro.TIPO.equals(tipo)) {
            return new CuentaAhorro(numero, titular, saldo, porcentaje);
        }
        if (CuentaCorriente.TIPO.equals(tipo)) {
            return new CuentaCorriente(numero, titular, saldo, porcentaje);
        }
        throw new IllegalArgumentException("Tipo de cuenta desconocido: " + tipo);
    }

    /** Reutiliza el titular ya registrado con esa cedula; registrar() detecta si el nombre no coincide. */
    private Titular obtenerTitular(String cedula, String nombre) {
        Titular existente = buscarTitular(cedula);
        if (existente != null && existente.getNombre().equals(nombre.trim())) {
            return existente;
        }
        return new Titular(cedula, nombre);
    }

    // ---------- Migracion del formato anterior (bloques "REGISTRO" con "Campo: valor") ----------

    private boolean esFormatoAnterior(List<String> lineas) {
        for (int i = 0; i < lineas.size(); i++) {
            String linea = lineas.get(i).trim();
            if (!linea.isEmpty()) {
                return linea.equals(MARCA_FORMATO_ANTERIOR);
            }
        }
        return false;
    }

    private void migrarFormatoAnterior(List<String> lineas) throws IOException {
        respaldar("cuentas_formato_anterior.txt", false);
        Map<String, String> campos = new HashMap<String, String>();
        int numeroRegistro = 0;
        // Una pasada extra (i == size) cierra el ultimo registro del archivo
        for (int i = 0; i <= lineas.size(); i++) {
            String linea = i < lineas.size() ? lineas.get(i).trim() : MARCA_FORMATO_ANTERIOR;
            if (linea.equals(MARCA_FORMATO_ANTERIOR)) {
                if (!campos.isEmpty()) {
                    numeroRegistro++;
                    convertirRegistroAnterior(campos, numeroRegistro);
                }
                campos.clear();
            } else {
                int pos = linea.indexOf(':');
                if (pos > 0) {
                    campos.put(linea.substring(0, pos).trim(), linea.substring(pos + 1).trim());
                }
            }
        }
        migracionRealizada = true;
        guardar();
    }

    private void convertirRegistroAnterior(Map<String, String> campos, int numeroRegistro) {
        try {
            String tipo = requerido(campos, "Tipo de cuenta");
            String claveRegla = CuentaAhorro.TIPO.equals(tipo) ? "Interes" : "Costo operativo";
            double porcentaje = Double.parseDouble(requerido(campos, claveRegla).replace("%", "").trim());
            Titular titular = obtenerTitular(requerido(campos, "Cedula"), requerido(campos, "Titular"));
            registrar(crearCuenta(tipo, Integer.parseInt(requerido(campos, "Numero de cuenta")), titular,
                    Double.parseDouble(requerido(campos, "Saldo")), porcentaje));
            registrosMigrados++;
        } catch (IllegalArgumentException e) {
            registrosDescartados++;
            motivosDescartados.add("Registro " + numeroRegistro + ": " + e.getMessage());
        }
    }

    private String requerido(Map<String, String> campos, String clave) {
        String valor = campos.get(clave);
        if (valor == null) {
            throw new IllegalArgumentException("Falta el campo " + clave);
        }
        return valor;
    }

    // ---------- Utilidades de archivo ----------

    private void respaldar(String nombre, boolean sobrescribir) throws IOException {
        File origen = new File(ruta).getAbsoluteFile();
        File copia = new File(origen.getParentFile(), nombre);
        if (sobrescribir || !copia.exists()) {
            Files.copy(origen.toPath(), copia.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
        rutaRespaldo = copia.getPath();
    }

    private void cerrar(Closeable recurso) {
        if (recurso != null) {
            try {
                recurso.close();
            } catch (IOException e) {
                System.err.println("Aviso: no se pudo cerrar el archivo " + ruta);
            }
        }
    }
}

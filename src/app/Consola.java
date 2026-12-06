package app;

import java.util.Scanner;

/** Unica puerta de entrada por teclado: un solo Scanner con lecturas validadas. */
public class Consola {

    private final Scanner sc = new Scanner(System.in);

    public String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return sc.nextLine().trim();
    }

    public int leerEntero(String mensaje) {
        int valor = 0;
        boolean valido;
        do {
            valido = true;
            try {
                valor = Integer.parseInt(leerTexto(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("ERROR: ingrese un numero entero valido");
                valido = false;
            }
        } while (!valido);
        return valor;
    }

    public double leerDecimal(String mensaje) {
        double valor = 0;
        boolean valido;
        do {
            valido = true;
            try {
                valor = Double.parseDouble(leerTexto(mensaje).replace(',', '.'));
                if (Double.isNaN(valor) || Double.isInfinite(valor)) {
                    throw new NumberFormatException("valor no finito");
                }
            } catch (NumberFormatException e) {
                System.out.println("ERROR: ingrese un numero valido (ejemplo: 125.50)");
                valido = false;
            }
        } while (!valido);
        return valor;
    }

    /** Pregunta si/no; devuelve true para S y false para N. */
    public boolean confirmar(String mensaje) {
        String respuesta = leerTexto(mensaje + " (S/N): ").toUpperCase();
        while (!respuesta.equals("S") && !respuesta.equals("N")) {
            System.out.println("ERROR: responda S o N");
            respuesta = leerTexto(mensaje + " (S/N): ").toUpperCase();
        }
        return respuesta.equals("S");
    }

    public void cerrar() {
        sc.close();
    }
}

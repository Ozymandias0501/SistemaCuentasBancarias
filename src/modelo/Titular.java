package modelo;

public class Titular {

    private String cedula;
    private String nombre;

    public Titular() {
        this.cedula = "0000000000";
        this.nombre = "Sin nombre";
    }

    public Titular(String cedula, String nombre) {
        setCedula(cedula);
        setNombre(nombre);
    }

    public static boolean cedulaValida(String cedula) {
        return cedula != null && cedula.matches("\\d{10}");
    }

    public static boolean nombreValido(String nombre) {
        return nombre != null && nombre.trim().length() >= 2 && nombre.indexOf(';') < 0;
    }

    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        if (!cedulaValida(cedula)) {
            throw new IllegalArgumentException("La cédula debe tener exactamente 10 dígitos numéricos");
        }
        this.cedula = cedula;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (!nombreValido(nombre)) {
            throw new IllegalArgumentException("El nombre debe tener al menos 2 caracteres y no puede contener ';'");
        }
        this.nombre = nombre.trim();
    }

    @Override
    public String toString() {
        return nombre + " (CI " + cedula + ")";
    }
}

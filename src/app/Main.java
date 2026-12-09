package app;

import controlador.ControladorCuentas;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import vista.VentanaPrincipal;

/** Punto de entrada de la aplicacion de escritorio (la version de consola es MainConsola). */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Si el estilo del sistema no esta disponible se usa el predeterminado de Swing
            }
            new VentanaPrincipal(new ControladorCuentas()).iniciar();
        });
    }
}

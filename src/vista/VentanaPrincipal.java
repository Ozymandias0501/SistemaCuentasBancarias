package vista;

import controlador.ControladorCuentas;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;

/** Ventana principal: organiza las secciones en pestanas y centraliza el guardado de datos. */
public class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    private final ControladorCuentas controlador;
    private final PanelCuentas panelCuentas;
    private final PanelEstadisticas panelEstadisticas;
    private final JLabel etiquetaEstado = new JLabel("Listo");

    public VentanaPrincipal(ControladorCuentas controlador) {
        super("Sistema de Cuentas Bancarias");
        this.controlador = controlador;
        panelCuentas = new PanelCuentas(controlador, this::cambioRealizado);
        PanelPeriodo panelPeriodo = new PanelPeriodo(controlador, this::cambioRealizado);
        panelEstadisticas = new PanelEstadisticas(controlador);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Cuentas", panelCuentas);
        pestanas.addTab("Intereses y costos", panelPeriodo);
        pestanas.addTab("Estadísticas", panelEstadisticas);

        etiquetaEstado.setName("etiquetaEstado");
        etiquetaEstado.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        setLayout(new BorderLayout());
        add(pestanas, BorderLayout.CENTER);
        add(etiquetaEstado, BorderLayout.SOUTH);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cerrar();
            }
        });
        setMinimumSize(new Dimension(820, 480));
        setSize(1000, 560);
        setLocationRelativeTo(null);
    }

    /** Muestra la ventana y carga los datos guardados. */
    public void iniciar() {
        setVisible(true);
        try {
            String aviso = controlador.cargarDatos();
            if (!aviso.isEmpty()) {
                JOptionPane.showMessageDialog(this, aviso, "Datos cargados", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "No se pudieron cargar los datos", JOptionPane.ERROR_MESSAGE);
        }
        refrescar();
        etiquetaEstado.setText("Datos cargados: " + controlador.getCuentas().size() + " cuentas");
    }

    /** Se llama despues de cada operacion exitosa: guarda el archivo y actualiza la pantalla. */
    private void cambioRealizado(String mensaje) {
        try {
            controlador.guardar();
            etiquetaEstado.setText(mensaje + "  |  Datos guardados");
        } catch (IOException e) {
            etiquetaEstado.setText(mensaje + "  |  ATENCIÓN: los datos no se guardaron");
            JOptionPane.showMessageDialog(this, "La operación se realizó, pero no se pudo guardar el archivo:\n"
                    + e.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
        } finally {
            refrescar();
        }
    }

    private void refrescar() {
        panelCuentas.refrescar();
        panelEstadisticas.refrescar();
    }

    private void cerrar() {
        try {
            controlador.guardar();
            dispose();
        } catch (IOException e) {
            int respuesta = JOptionPane.showConfirmDialog(this, "No se pudieron guardar los datos:\n" + e.getMessage()
                    + "\n¿Cerrar de todas formas?", "Cerrar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (respuesta == JOptionPane.YES_OPTION) {
                dispose();
            }
        }
    }
}

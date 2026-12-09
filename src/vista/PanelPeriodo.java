package vista;

import controlador.ControladorCuentas;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.YearMonth;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/** Seccion para aplicar intereses (ahorros) y costos operativos (corrientes) por periodo. */
public class PanelPeriodo extends JPanel {

    private static final long serialVersionUID = 1L;

    private final ControladorCuentas controlador;
    private final Consumer<String> alCambiar;
    private final JComboBox<YearMonth> comboPeriodo = new JComboBox<YearMonth>();
    private final JTextArea areaInforme = new JTextArea();

    public PanelPeriodo(ControladorCuentas controlador, Consumer<String> alCambiar) {
        this.controlador = controlador;
        this.alCambiar = alCambiar;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel explicacion = new JLabel("<html>Los intereses se acreditan a las cuentas de ahorros y los costos operativos "
                + "se debitan de las cuentas corrientes.<br>Cada cuenta se procesa una sola vez por periodo: "
                + "los periodos ya aplicados se omiten.</html>");
        for (YearMonth periodo : controlador.periodosDisponibles()) {
            comboPeriodo.addItem(periodo);
        }
        comboPeriodo.setName("comboPeriodo");
        JButton aplicar = new JButton("Aplicar intereses y costos");
        aplicar.setName("btnAplicar");
        aplicar.addActionListener(e -> aplicar());

        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        fila.add(new JLabel("Periodo (AAAA-MM):"));
        fila.add(comboPeriodo);
        fila.add(aplicar);
        JPanel arriba = new JPanel(new BorderLayout(0, 10));
        arriba.add(explicacion, BorderLayout.NORTH);
        arriba.add(fila, BorderLayout.CENTER);

        areaInforme.setEditable(false);
        areaInforme.setName("areaInforme");
        areaInforme.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        areaInforme.setText("Aquí aparecerá el resultado de la aplicación del periodo.");
        JScrollPane scroll = new JScrollPane(areaInforme);
        scroll.setBorder(BorderFactory.createTitledBorder("Resultado"));

        add(arriba, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private void aplicar() {
        YearMonth periodo = (YearMonth) comboPeriodo.getSelectedItem();
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Aplicar intereses y costos del periodo " + periodo + " a todas las cuentas?",
                "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            areaInforme.setText(controlador.aplicarPeriodo(periodo));
            alCambiar.accept("Periodo " + periodo + " procesado");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Periodo no válido", JOptionPane.WARNING_MESSAGE);
        }
    }
}

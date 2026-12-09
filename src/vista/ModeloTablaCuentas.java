package vista;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
import modelo.Cuenta;

/** Adapta la lista de cuentas para mostrarla en un JTable. */
public class ModeloTablaCuentas extends AbstractTableModel {

    private static final long serialVersionUID = 1L;
    private static final String[] COLUMNAS = {"N.°", "Tipo", "Cédula", "Titular", "Saldo", "Porcentaje", "Último periodo"};

    private List<Cuenta> cuentas = new ArrayList<Cuenta>();

    public void setCuentas(List<Cuenta> nuevas) {
        cuentas = new ArrayList<Cuenta>(nuevas);
        fireTableDataChanged();
    }

    public Cuenta getCuenta(int fila) {
        return cuentas.get(fila);
    }

    public int indiceDe(Cuenta cuenta) {
        return cuentas.indexOf(cuenta);
    }

    @Override
    public int getRowCount() {
        return cuentas.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNAS.length;
    }

    @Override
    public String getColumnName(int columna) {
        return COLUMNAS[columna];
    }

    @Override
    public Class<?> getColumnClass(int columna) {
        if (columna == 0) {
            return Integer.class;
        }
        if (columna == 4) {
            return Double.class;
        }
        return String.class;
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        Cuenta cuenta = cuentas.get(fila);
        switch (columna) {
            case 0:
                return cuenta.getNumero();
            case 1:
                return cuenta.getTipo();
            case 2:
                return cuenta.getTitular().getCedula();
            case 3:
                return cuenta.getTitular().getNombre();
            case 4:
                return cuenta.getSaldo();
            case 5:
                return cuenta.getEtiquetaPorcentaje() + " " + cuenta.getPorcentaje() + " %";
            default:
                return cuenta.getUltimoPeriodo() == null ? "—" : cuenta.getUltimoPeriodo().toString();
        }
    }
}

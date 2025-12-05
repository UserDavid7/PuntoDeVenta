package vista;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import modelo.Producto;

public class PanelListadoProductos extends JPanel {
    private final JTable tablaProductos;
    private final DefaultTableModel modeloTabla;

    // CORRECCIÓN: La primera columna debe ser el Código (ID)
    private final String[] columnas = {"Código", "Producto", "Stock", "Precio"};

    public PanelListadoProductos() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createTitledBorder("Inventario Disponible"));

        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaProductos = new JTable(modeloTabla);
        tablaProductos.setFillsViewportHeight(true);
        tablaProductos.setPreferredScrollableViewportSize(new Dimension(300, 200));

        add(new JScrollPane(tablaProductos), BorderLayout.CENTER);
    }

    public void actualizarTabla(List<Producto> productos) {
        modeloTabla.setRowCount(0);
        for (Producto p : productos) {
            // CORRECCIÓN: Incluir el código del producto como primer elemento
            modeloTabla.addRow(new Object[]{
                p.getCodigo(), // <--- ESTO FALTABA
                p.getNombre(),
                p.getStock(),
                String.format("%.2f", p.getPrecio())
            });
        }
    }
}
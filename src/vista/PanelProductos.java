package vista; // Solo el nombre de la carpeta

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import modelo.Producto;

public class PanelProductos extends JPanel {
    private final JTable tablaProductos;
    private final DefaultTableModel modeloTabla;
    private final JButton btnAgregar;

    private final String[] columnas = {"ID", "Producto", "Precio", "Cantidad", "Modificar", "Eliminar"};

    public PanelProductos() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titulo = new JLabel("Productos", SwingConstants.LEFT);
        titulo.setFont(new Font("Arial", Font.BOLD, 24));
        add(titulo, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column >= 4;
            }
        };
        tablaProductos = new JTable(modeloTabla);

        tablaProductos.setRowHeight(30);
        tablaProductos.getTableHeader().setReorderingAllowed(false);

        add(new JScrollPane(tablaProductos), BorderLayout.CENTER);

        btnAgregar = new JButton("Agregar Nuevo Producto");
        btnAgregar.setActionCommand("AGREGAR_PRODUCTO");

        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelSur.add(btnAgregar);
        add(panelSur, BorderLayout.SOUTH);
    }

    /** Muestra los datos obtenidos del Modelo en la tabla */
    public void actualizarTabla(List<Producto> productos) {
        modeloTabla.setRowCount(0); // Limpiar filas existentes
        for (Producto p : productos) {
            modeloTabla.addRow(p.toObjectArray());
        }
    }

    // Getters para el Controlador
    public JButton getBtnAgregar() {
        return btnAgregar;
    }

    public JTable getTablaProductos() {
        return tablaProductos;
    }
}
package vista;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import modelo.Venta;

public class PanelListadoVentas extends JPanel {

    private JTable tablaVentas;
    private DefaultTableModel modelo;
    private DateTimeFormatter formatter;
    private JLabel lblTotalVentas;
    private JLabel lblTotalMonto;

    public PanelListadoVentas() {
        setLayout(new BorderLayout());

        lblTotalVentas = new JLabel("Total de ventas: 0");
        lblTotalMonto = new JLabel("Total vendido: $0.00");

        JPanel panelTotales = new JPanel(new GridLayout(2, 1));
        panelTotales.add(lblTotalVentas);
        panelTotales.add(lblTotalMonto);

        this.add(panelTotales, BorderLayout.SOUTH);

        JLabel titulo = new JLabel("Listado de Ventas", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titulo.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(titulo, BorderLayout.NORTH);

        modelo = new DefaultTableModel(new Object[]{"ID Venta", "Fecha", "Total", "Productos"}, 0);
        tablaVentas = new JTable(modelo);

        JScrollPane scroll = new JScrollPane(tablaVentas);
        add(scroll, BorderLayout.CENTER);

        formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    }

    public void actualizarTotales(List<Venta> ventas) {
        int totalVentas = ventas.size();
        BigDecimal totalMonto = BigDecimal.ZERO;

        for (Venta v : ventas) {
            totalMonto = totalMonto.add(BigDecimal.valueOf(v.getTotal()));
        }

        lblTotalVentas.setText("Total de ventas: " + totalVentas);
        lblTotalMonto.setText("Total vendido: $" + totalMonto);
    }

    public void actualizarTabla(List<Venta> ventas) {
        modelo.setRowCount(0);

        if (ventas == null || ventas.isEmpty()) {
            modelo.addRow(new Object[]{"-", "No hay ventas registradas", "-", "-"});
            return;
        }

        for (Venta venta : ventas) {

            String fechaFormateada = venta.getFecha().format(formatter);

            StringBuilder productos = new StringBuilder();
            venta.getProductos().forEach(p -> {
                productos.append(p.getNombre())
                        .append(" x")
                        .append(p.getCantidadEnVenta())
                        .append("  ");
            });

            modelo.addRow(new Object[]{
                    venta.getId(),
                    fechaFormateada,
                    "$" + venta.getTotal(),
                    productos.toString()
            });
        }
    }
}

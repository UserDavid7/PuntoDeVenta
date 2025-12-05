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

public class PanelCaja extends JPanel {

    private JTable tablaCaja;
    private DefaultTableModel modelo;
    private DateTimeFormatter formatter;

    private JLabel lblTotalVentas;
    private JLabel lblTotalMonto;

    public PanelCaja() {
        setLayout(new BorderLayout());

        JLabel titulo = new JLabel("Caja - Resumen del Día", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titulo.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(titulo, BorderLayout.NORTH);

        modelo = new DefaultTableModel(new Object[]{"ID Venta", "Fecha", "Total"}, 0);
        tablaCaja = new JTable(modelo);

        JScrollPane scroll = new JScrollPane(tablaCaja);
        add(scroll, BorderLayout.CENTER);

        formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

        lblTotalVentas = new JLabel("Total de ventas: 0");
        lblTotalMonto = new JLabel("Total vendido: $0.00");

        JPanel panelTotales = new JPanel(new GridLayout(2,1));
        panelTotales.add(lblTotalVentas);
        panelTotales.add(lblTotalMonto);

        add(panelTotales, BorderLayout.SOUTH);
    }

    public void actualizarCaja(List<Venta> ventas) {
        modelo.setRowCount(0);

        if (ventas == null || ventas.isEmpty()) {
            modelo.addRow(new Object[]{"-", "No hay ventas", "-"});
            lblTotalVentas.setText("Total de ventas: 0");
            lblTotalMonto.setText("Total vendido: $0.00");
            return;
        }

        BigDecimal total = BigDecimal.ZERO;

        for (Venta venta : ventas) {
            modelo.addRow(new Object[]{
                    venta.getId(),
                    venta.getFecha().format(formatter),
                    "$" + venta.getTotal()
            });

            total = total.add(BigDecimal.valueOf(venta.getTotal()));
        }

        lblTotalVentas.setText("Total de ventas: " + ventas.size());
        lblTotalMonto.setText("Total vendido: $" + total);
    }
}

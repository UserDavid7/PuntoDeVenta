package vista;

import controlador.VentasController;
import modelo.Producto;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;

public class PanelVentaActual extends JPanel {

    // Componentes de Entrada
    private final JTextField txtCodigo;
    private final JTextField txtCantidad;
    private final JButton btnAgregar;

    // Componentes de Tabla
    private final JTable tabla;
    private final DefaultTableModel modelo;

    // Componentes de Totales y Pago
    private final JLabel lblSubtotal;
    private final JLabel lblIVA;
    private final JLabel lblTotal;
    private final JTextField txtPagoCon;
    private final JLabel lblCambio;

    // Botones de Acción
    private final JButton btnQuitar;       // Botón para eliminar un producto
    private final JButton btnCancelarVenta;
    private final JButton btnFinalizar;

    private final VentasController controller;

    public PanelVentaActual(VentasController controller) {
        this.controller = controller;
        this.setLayout(new BorderLayout(10, 10));
        this.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ----------------------------------------------------
        // 1. PANEL SUPERIOR (Entrada de Producto)
        // ----------------------------------------------------
        JPanel panelEntrada = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panelEntrada.setBorder(BorderFactory.createTitledBorder("Entrada de Producto"));
        
        txtCodigo = new JTextField(12);
        txtCantidad = new JTextField("1", 5);
        btnAgregar = new JButton("Agregar Producto");
        btnAgregar.setActionCommand("AGREGAR_ITEM");
        btnAgregar.setBackground(new Color(70, 130, 180)); // Azul acero
        btnAgregar.setForeground(Color.WHITE);

        panelEntrada.add(new JLabel("Código:"));
        panelEntrada.add(txtCodigo);
        panelEntrada.add(new JLabel("Cantidad:"));
        panelEntrada.add(txtCantidad);
        panelEntrada.add(btnAgregar);
        
        this.add(panelEntrada, BorderLayout.NORTH);

        // ----------------------------------------------------
        // 2. PANEL CENTRAL (Tabla de Productos)
        // ----------------------------------------------------
        // Modelo no editable
        modelo = new DefaultTableModel(
                new Object[]{"Código", "Nombre", "Precio Unit.", "Cant.", "Subtotal"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; 
            }
        };
        
        tabla = new JTable(modelo);
        tabla.setRowHeight(25);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // Solo seleccionar uno a la vez
        
        JScrollPane scrollTabla = new JScrollPane(tabla);
        this.add(scrollTabla, BorderLayout.CENTER);

        // ----------------------------------------------------
        // 3. PANEL INFERIOR (Cálculos y Botones)
        // ----------------------------------------------------
        JPanel panelSur = new JPanel(new BorderLayout(10, 10));
        panelSur.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        // --- Panel de Totales (Derecha Superior) ---
        JPanel panelCalculos = new JPanel(new GridLayout(5, 2, 10, 5));
        
        // Etiquetas
        lblSubtotal = new JLabel("$0.00");
        lblIVA = new JLabel("$0.00");
        lblTotal = new JLabel("$0.00", SwingConstants.RIGHT);
        lblTotal.setFont(new Font("Arial", Font.BOLD, 18));
        lblTotal.setForeground(new Color(0, 100, 0)); // Verde oscuro
        
        txtPagoCon = new JTextField(8);
        lblCambio = new JLabel("$0.00");
        lblCambio.setForeground(Color.BLUE);

        // Añadir al grid
        panelCalculos.add(new JLabel("Subtotal:")); panelCalculos.add(lblSubtotal);
        panelCalculos.add(new JLabel("IVA (16%):")); panelCalculos.add(lblIVA);
        panelCalculos.add(new JLabel("TOTAL A PAGAR:")); panelCalculos.add(lblTotal);
        panelCalculos.add(new JLabel("Pago con ($):")); panelCalculos.add(txtPagoCon);
        panelCalculos.add(new JLabel("Cambio:")); panelCalculos.add(lblCambio);

        // --- Panel de Botones de Acción (Abajo) ---
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        
        // Botón Quitar (Rojo suave)
        btnQuitar = new JButton("Quitar Seleccionado");
        btnQuitar.setBackground(new Color(220, 53, 69)); 
        btnQuitar.setForeground(Color.WHITE);
        
        // Botón Cancelar (Gris)
        btnCancelarVenta = new JButton("Cancelar Venta");
        btnCancelarVenta.setBackground(Color.GRAY);
        btnCancelarVenta.setForeground(Color.WHITE);
        
        // Botón Finalizar (Verde)
        btnFinalizar = new JButton("Finalizar Venta");
        btnFinalizar.setBackground(new Color(40, 167, 69));
        btnFinalizar.setForeground(Color.WHITE);
        btnFinalizar.setFont(new Font("Arial", Font.BOLD, 14));
        btnFinalizar.setPreferredSize(new Dimension(150, 40));
        
        panelBotones.add(btnQuitar);
        panelBotones.add(btnCancelarVenta);
        panelBotones.add(btnFinalizar);

        // Armar el panel Sur
        // Usamos un panel contenedor para alinear los cálculos a la derecha
        JPanel contenedorDerecho = new JPanel(new BorderLayout());
        contenedorDerecho.add(panelCalculos, BorderLayout.NORTH);
        contenedorDerecho.add(panelBotones, BorderLayout.SOUTH);
        
        panelSur.add(contenedorDerecho, BorderLayout.EAST);
        
        this.add(panelSur, BorderLayout.SOUTH);

        // Asignar Listeners del Controlador
        controller.agregarListeners(this);
        
        // Inicializar estado
        resetearVista();
    }

    // ----------------------------------------------------
    // GETTERS (Para el Controlador)
    // ----------------------------------------------------
    public JTextField getTxtCodigo() { return txtCodigo; }
    public JTextField getTxtCantidad() { return txtCantidad; }
    public JTextField getTxtPagoCon() { return txtPagoCon; }
    
    public JButton getBtnAgregar() { return btnAgregar; }
    public JButton getBtnQuitar() { return btnQuitar; }
    public JButton getBtnCancelarVenta() { return btnCancelarVenta; }
    public JButton getBtnFinalizar() { return btnFinalizar; }
    
    public JTable getTabla() { return tabla; } // Necesario para getSelectedRow()

    // ----------------------------------------------------
    // MÉTODOS DE ACTUALIZACIÓN VISUAL
    // ----------------------------------------------------
    
    public void actualizarTotales(BigDecimal subtotal, BigDecimal iva, BigDecimal total, BigDecimal cambio) {
        lblSubtotal.setText(String.format("$%.2f", subtotal));
        lblIVA.setText(String.format("$%.2f", iva));
        lblTotal.setText(String.format("$%.2f", total));
        lblCambio.setText(String.format("$%.2f", cambio));
    }
    
    public void agregarFilaProducto(Producto p) {
         modelo.addRow(new Object[]{
            p.getCodigo(),
            p.getNombre(),
            String.format("%.2f", p.getPrecio()),
            p.getCantidadEnVenta(),
            String.format("%.2f", p.getPrecio().multiply(BigDecimal.valueOf(p.getCantidadEnVenta())))
        });
    }
    
    // Método para eliminar una fila específica de la tabla visual
    public void eliminarFila(int fila) {
        if (fila >= 0 && fila < modelo.getRowCount()) {
            modelo.removeRow(fila);
        }
    }

    public void resetearVista() {
        modelo.setRowCount(0);
        txtCodigo.setText("");
        txtCantidad.setText("1");
        txtPagoCon.setText("");
        actualizarTotales(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        txtCodigo.requestFocus();
    }
}
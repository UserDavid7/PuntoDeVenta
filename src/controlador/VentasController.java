package controlador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JOptionPane;

import modelo.Producto;
import modelo.ProductoDAO;
import modelo.Venta;
import modelo.VentaDAO;
import util.ReporteUtil; 
import vista.MainFrame;
import vista.PanelVentaActual;

public class VentasController implements ActionListener {

    private final MainFrame mainFrame;
    private final MainController mainController;
    private final ProductoDAO productoDAO; 
    private final VentaDAO ventaDAO = new VentaDAO();

    private final PanelVentaActual panelVentaActual;

    // Lista en memoria de los productos que se están vendiendo actualmente
    private List<Producto> productosVenta = new ArrayList<>();
    
    // Constante para el IVA (16%)
    private static final BigDecimal TASA_IVA = new BigDecimal("0.16");

    public VentasController(MainFrame frame, MainController mainController, ProductoDAO productoDAO) {
        this.mainFrame = frame;
        this.mainController = mainController;
        this.productoDAO = productoDAO;
        this.panelVentaActual = new PanelVentaActual(this);
    }

    public PanelVentaActual getPanelVentaActual() {
        return panelVentaActual;
    }

    /** Asigna todos los ActionListeners a los componentes de la vista */
    public void agregarListeners(PanelVentaActual vista) {
        vista.getBtnAgregar().addActionListener(this);
        vista.getBtnFinalizar().addActionListener(this);
        vista.getBtnCancelarVenta().addActionListener(this);
        vista.getTxtPagoCon().addActionListener(this); // Al dar Enter en el campo de pago
        
        // 🔑 Listener para el botón de quitar producto
        vista.getBtnQuitar().addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();

        if ("AGREGAR_ITEM".equals(command)) {
            agregarProductoAVenta();
        } else if (e.getSource() == panelVentaActual.getTxtPagoCon()) {
            calcularCambio();
        } else if (e.getSource() == panelVentaActual.getBtnFinalizar()) {
            finalizarVenta();
        } else if (e.getSource() == panelVentaActual.getBtnCancelarVenta()) {
            cancelarVenta();
        } else if (e.getSource() == panelVentaActual.getBtnQuitar()) {
            // 🔑 Lógica para quitar el producto seleccionado
            eliminarProductoDeLaLista();
        }
    }

    // ----------------------------------------------------
    // Lógica de Adición de Producto
    // ----------------------------------------------------
    private void agregarProductoAVenta() {
        try {
            String codigoStr = panelVentaActual.getTxtCodigo().getText().trim();
            int cantidad = Integer.parseInt(panelVentaActual.getTxtCantidad().getText().trim());

            if (codigoStr.isEmpty() || cantidad <= 0) {
                JOptionPane.showMessageDialog(mainFrame, "Ingrese código y cantidad válida.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 1. Buscar producto en la base de datos
            Producto productoBase = productoDAO.buscarPorCodigo(codigoStr);

            if (productoBase == null) {
                JOptionPane.showMessageDialog(mainFrame, "Producto no encontrado.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 2. Validar stock (stock >= cantidad solicitada)
            if (productoBase.getStock() < cantidad) {
                JOptionPane.showMessageDialog(mainFrame, "Stock insuficiente. Solo quedan: " + productoBase.getStock(), "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 3. Crear item de venta (copia del producto con la cantidad de la venta)
            Producto productoVendido = new Producto(
                productoBase.getCodigo(), 
                productoBase.getNombre(), 
                productoBase.getPrecio(), 
                productoBase.getStock()
            );
            productoVendido.setCantidadEnVenta(cantidad);

            // Añadir a la lista lógica y a la tabla visual
            productosVenta.add(productoVendido);
            panelVentaActual.agregarFilaProducto(productoVendido);

            // 4. Recalcular totales y limpiar campos
            recalcularTotales();
            panelVentaActual.getTxtCodigo().setText("");
            panelVentaActual.getTxtCantidad().setText("1");
            panelVentaActual.getTxtCodigo().requestFocus(); // Regresar el foco al código

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(mainFrame, "La cantidad debe ser un número entero.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ----------------------------------------------------
    // 🔑 Lógica de Eliminación de Producto
    // ----------------------------------------------------
    private void eliminarProductoDeLaLista() {
        // 1. Obtener la fila seleccionada en la tabla visual
        int filaSeleccionada = panelVentaActual.getTabla().getSelectedRow();

        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(mainFrame, 
                "Selecciona un producto de la tabla para quitarlo.", 
                "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 2. Eliminar de la lista lógica (productosVenta)
        // La lista y la tabla están sincronizadas por índice (0, 1, 2...)
        try {
            // Removemos el objeto de la lista
            productosVenta.remove(filaSeleccionada);
            
            // 3. Eliminar de la tabla visual
            panelVentaActual.eliminarFila(filaSeleccionada);
            
            // 4. Recalcular totales (esencial para actualizar el precio final)
            recalcularTotales();
            
        } catch (IndexOutOfBoundsException ex) {
            JOptionPane.showMessageDialog(mainFrame, "Error al eliminar el item.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ----------------------------------------------------
    // Lógica de Cálculos Matemáticos
    // ----------------------------------------------------

    private void recalcularTotales() {
        BigDecimal subtotal = getCalculatedSubtotal();
        BigDecimal iva = getCalculatedIVA();
        BigDecimal total = getCalculatedTotal();
        
        // Actualizamos la vista con 0.00 en cambio, hasta que el usuario pague
        panelVentaActual.actualizarTotales(subtotal, iva, total, BigDecimal.ZERO); 
        
        // Si ya había un pago escrito, intentamos recalcular el cambio automáticamente
        calcularCambio();
    }

    private void calcularCambio() {
        try {
            String pagoStr = panelVentaActual.getTxtPagoCon().getText().trim();
            if (pagoStr.isEmpty()) return;

            BigDecimal montoPago = new BigDecimal(pagoStr);
            BigDecimal total = getCalculatedTotal();
            BigDecimal subtotal = getCalculatedSubtotal();
            BigDecimal iva = getCalculatedIVA();

            BigDecimal cambio = montoPago.subtract(total).setScale(2, RoundingMode.HALF_UP);

            // Actualizar vista con el cambio calculado
            panelVentaActual.actualizarTotales(subtotal, iva, total, cambio);

        } catch (Exception ex) {
            // Si el campo tiene letras o es inválido, ignoramos y dejamos cambio en 0
            panelVentaActual.actualizarTotales(getCalculatedSubtotal(), getCalculatedIVA(), getCalculatedTotal(), BigDecimal.ZERO);
        }
    }

    // --- Métodos Auxiliares de Cálculo ---

    private BigDecimal getCalculatedSubtotal() {
        return productosVenta.stream()
            .map(p -> p.getPrecio().multiply(BigDecimal.valueOf(p.getCantidadEnVenta())))
            .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal getCalculatedTotal() {
        BigDecimal subtotal = getCalculatedSubtotal();
        // Total = Subtotal + IVA
        return subtotal.add(subtotal.multiply(TASA_IVA)).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal getCalculatedIVA() {
        BigDecimal subtotal = getCalculatedSubtotal();
        return subtotal.multiply(TASA_IVA).setScale(2, RoundingMode.HALF_UP);
    }

    // ----------------------------------------------------
    // Lógica de Finalización (Venta + Ticket)
    // ----------------------------------------------------

    private void finalizarVenta() {
        if (productosVenta.isEmpty()) {
            JOptionPane.showMessageDialog(mainFrame, "No hay productos en la venta.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        BigDecimal total = getCalculatedTotal();
        BigDecimal montoPago;

        // Validar el pago
        try {
            String pagoTexto = panelVentaActual.getTxtPagoCon().getText().trim();
            if (pagoTexto.isEmpty()) throw new Exception("Campo vacío");
            montoPago = new BigDecimal(pagoTexto);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(mainFrame, "Ingrese un monto de pago válido.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (montoPago.compareTo(total) < 0) {
            JOptionPane.showMessageDialog(mainFrame, "El monto de pago es insuficiente. Faltan $" + total.subtract(montoPago), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        BigDecimal cambio = montoPago.subtract(total).setScale(2, RoundingMode.HALF_UP);

        int confirm = JOptionPane.showConfirmDialog(
                mainFrame,
                String.format("Total: $%.2f\nPago con: $%.2f\nCambio: $%.2f\n¿Desea confirmar la venta?", total, montoPago, cambio),
                "Confirmar Venta",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // 1. Crear Objeto Venta
        Venta venta = new Venta(
                0, // ID placeholder (la DB lo genera)
                LocalDateTime.now(),
                new ArrayList<>(productosVenta),
                total.doubleValue() 
        );

        // 2. Guardar en Base de Datos (Actualiza Stock y Tablas)
        int idVentaGenerado = ventaDAO.guardarVenta(venta); 

        if (idVentaGenerado > 0) {

            // 3. Generar Ticket con JasperReports
            Map<String, Object> parametros = new HashMap<>();
            parametros.put("ID_VENTA", idVentaGenerado); 
            parametros.put("PAGO_CON", montoPago);       
            parametros.put("CAMBIO", cambio);             

            ReporteUtil.generarReporteConParametros(mainFrame, "reports/TicketVenta.jasper", parametros);

            JOptionPane.showMessageDialog(mainFrame, "Venta registrada con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            
            // 4. Limpiar para la siguiente venta
            resetearVenta();
        } else {
            JOptionPane.showMessageDialog(mainFrame, "Error crítico: La venta no pudo guardarse en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cancelarVenta() {
        if (productosVenta.isEmpty()) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            mainFrame,
            "¿Desea cancelar la venta actual y limpiar la lista?",
            "Confirmar Cancelación",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            resetearVenta();
            JOptionPane.showMessageDialog(mainFrame, "Venta cancelada.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public void resetearVenta() {
        productosVenta.clear();
        panelVentaActual.resetearVista();
    }
}
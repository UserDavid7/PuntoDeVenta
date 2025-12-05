package controlador;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import modelo.Producto;
import modelo.ProductoDAO;
import modelo.Venta;
import modelo.VentaDAO;
import vista.MainFrame;
import vista.PanelCaja;
import vista.PanelListadoProductos;
import vista.PanelListadoVentas;
import vista.PanelVentaActual;

public class MainController implements ActionListener {

    private final MainFrame mainFrame;
    private final PanelListadoProductos panelInventario;
    private final VentasController ventasController;
    private final ProductosController productosController;
    private final ReportesController reportesController;

    private final LocalDateTime horaInicioTurno; 

    private final ProductoDAO productoDAO = new ProductoDAO();
    private final VentaDAO ventaDAO = new VentaDAO();

    public MainController(MainFrame mainFrame) {
        this.horaInicioTurno = LocalDateTime.now(); 
        
        this.mainFrame = mainFrame;
        this.mainFrame.agregarListenerMenu(this);

        this.panelInventario = new PanelListadoProductos();
        this.ventasController = new VentasController(mainFrame, this, productoDAO);
        this.productosController = new ProductosController(mainFrame, productoDAO);
        this.reportesController = new ReportesController(mainFrame);

        mostrarPanelVentaConInventario();
    }

    public void mostrarPanelVentaConInventario() {
        JPanel panelCombinado = new JPanel(new BorderLayout(15, 15));
        panelCombinado.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        PanelVentaActual panelTPV = ventasController.getPanelVentaActual();

        List<Producto> productos = productoDAO.obtenerTodos();
        panelInventario.actualizarTabla(productos);

        panelInventario.setPreferredSize(new Dimension(350, 0));

        panelCombinado.add(panelTPV, BorderLayout.CENTER);
        panelCombinado.add(panelInventario, BorderLayout.EAST);

        mainFrame.mostrarPanel(panelCombinado);
        ventasController.resetearVenta();
    }
    
    public LocalDateTime getHoraInicioTurno() {
        return horaInicioTurno;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String comando = e.getActionCommand();

        SwingUtilities.invokeLater(() -> {
            switch (comando) {
                case "Inicio":
                    mostrarPanelVentaConInventario(); 
                    break;
                
                case "Ventas":
                    // 🔑 CORREGIDO: Llama a la vista de ventas filtrando por el turno actual
                    mostrarPanelListadoVentas(); 
                    break;

                case "Productos":
                    productosController.mostrarVistaProductos(); 
                    break;
                
                case "Clientes":
                    // Lógica Clientes...
                    break;

                case "Caja":
                    mostrarPanelCaja(); 
                    break;

                case "Reportes":
                    reportesController.mostrarVistaReportes();
                    break;

                case "Cerrar Sesion":
                    mainFrame.dispose();
                    break;
            }
        });
    }

    private void mostrarPanelListadoVentas() {
        // 1. Obtener la hora de inicio del turno
        LocalDateTime inicioTurno = this.getHoraInicioTurno(); 
        
        // 🔑 CORREGIDO: Obtener SOLO las ventas desde esa hora (Ventas del Turno/Sesión)
        List<Venta> ventas = ventaDAO.obtenerVentasDesde(inicioTurno); 

        PanelListadoVentas panelVentas = new PanelListadoVentas();

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.add(panelVentas, BorderLayout.CENTER);

        if (!ventas.isEmpty()) {
            panelVentas.actualizarTabla(ventas);
            panelVentas.actualizarTotales(ventas);
        } else {
            // Manejar caso de lista vacía
            panelVentas.actualizarTabla(ventas);
            panelVentas.actualizarTotales(ventas);
        }

        mainFrame.mostrarPanel(contenedor);
    }

    private void mostrarPanelCaja() {
        LocalDateTime inicioTurno = this.getHoraInicioTurno(); 
        
        // Esta lógica ya estaba bien para la Caja
        List<Venta> ventasDelTurno = ventaDAO.obtenerVentasDesde(inicioTurno); 
        
        PanelCaja panelCaja = new PanelCaja();
        panelCaja.actualizarCaja(ventasDelTurno); 

        mainFrame.mostrarPanel(panelCaja);
    }
}
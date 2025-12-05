package controlador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.JTable;

import modelo.Producto;
import modelo.ProductoDAO;
import vista.MainFrame;
import vista.PanelProductos;

public class ProductosController implements ActionListener {

    private final MainFrame mainFrame;
    private final PanelProductos panelProductos;
    private final ProductoDAO productoDAO;

    // Constructor que recibe la DAO
    public ProductosController(MainFrame mainFrame, ProductoDAO productoDAO) {
        this.mainFrame = mainFrame;
        this.productoDAO = productoDAO;
        this.panelProductos = new PanelProductos();

        // Asignación de Listeners
        panelProductos.getBtnAgregar().addActionListener(this);

        // Listener para clicks en la tabla (Modificar/Eliminar)
        panelProductos.getTablaProductos().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                clicEnTabla(e);
            }
        });
    }

    public void mostrarVistaProductos() {
        mainFrame.mostrarPanel(panelProductos);
        cargarProductos();
    }

    public void cargarProductos() {
        List<Producto> productos = productoDAO.obtenerTodos();
        panelProductos.actualizarTabla(productos);
    }

    private void clicEnTabla(MouseEvent e) {
        JTable tabla = panelProductos.getTablaProductos();
        int fila = tabla.rowAtPoint(e.getPoint());
        int columna = tabla.columnAtPoint(e.getPoint());

        if (fila >= 0) {
            // El ID (Código) del producto está en la primera columna (índice 0)
            String codigo = (String) tabla.getValueAt(fila, 0);

            if (columna == 4) { // Columna "Modificar"
                manejarModificar(codigo);
            } else if (columna == 5) { // Columna "Eliminar"
                manejarEliminar(codigo);
            }
        }
    }

    // ----------------------------------------------------
    // Lógica de Modificación
    // ----------------------------------------------------

    private void manejarModificar(String codigo) {
        Producto p = productoDAO.buscarPorCodigo(codigo);

        if (p == null) {
             JOptionPane.showMessageDialog(mainFrame, "Producto no encontrado.", "Error", JOptionPane.ERROR_MESSAGE);
             return;
        }

        // Solicitar nuevos datos
        String nuevoNombre = JOptionPane.showInputDialog(mainFrame, "Nuevo Nombre:", p.getNombre());
        String nuevoPrecioStr = JOptionPane.showInputDialog(mainFrame, "Nuevo Precio:", p.getPrecio().toString());
        String nuevoStockStr = JOptionPane.showInputDialog(mainFrame, "Nuevo Stock:", String.valueOf(p.getStock()));

        try {
            if (nuevoNombre != null && nuevoPrecioStr != null && nuevoStockStr != null) {
                BigDecimal nuevoPrecio = new BigDecimal(nuevoPrecioStr);
                int nuevoStock = Integer.parseInt(nuevoStockStr);

                // Actualizar el objeto producto
                p.setNombre(nuevoNombre);
                p.setPrecio(nuevoPrecio);
                p.setStock(nuevoStock);

                // Guardar/Actualizar en la base de datos
                if (productoDAO.guardarOActualizar(p)) {
                    cargarProductos();
                    JOptionPane.showMessageDialog(mainFrame, "Producto modificado con éxito.");
                } else {
                    JOptionPane.showMessageDialog(mainFrame, "Error al guardar en DB.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(mainFrame, "Error: Precio o Stock deben ser números válidos.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ----------------------------------------------------
    // Lógica de Eliminación
    // ----------------------------------------------------

 // ... dentro de ProductosController.java

 // ... dentro de ProductosController.java

    private void manejarEliminar(String codigo) {
        int confirmacion = JOptionPane.showConfirmDialog(mainFrame, 
            "¿Seguro que desea eliminar el producto ID: " + codigo + "?", 
            "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);

        if (confirmacion == JOptionPane.YES_OPTION) {
            
            // El DAO debe capturar la excepción y devolver false si falla
            boolean eliminado = productoDAO.eliminar(codigo);
            
            if (eliminado) {
                cargarProductos();
                JOptionPane.showMessageDialog(mainFrame, "Producto eliminado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            } else {
                // 🛑 MENSAJE AMIGABLE PARA EL USUARIO
                JOptionPane.showMessageDialog(mainFrame, 
                    "No se puede eliminar este producto porque ya tiene historial de ventas.\n" +
                    "Esto es necesario para mantener la integridad de los reportes.", 
                    "Operación Bloqueada", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    // ----------------------------------------------------
    // Lógica de Agregar (ya corregida en el DAO)
    // ----------------------------------------------------

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getActionCommand().equals("AGREGAR_PRODUCTO")) {

            // NOTA: No solicitamos 'código' ya que la DB lo genera automáticamente (Identity).
            // Pero si la clase Producto sigue requiriendo 'codigo' en su constructor,
            // le pasaremos null o una cadena vacía.

            String nombre = JOptionPane.showInputDialog(mainFrame, "Ingrese Nombre del producto:");
            if (nombre == null || nombre.trim().isEmpty()) {
				return;
			}

            String precioStr = JOptionPane.showInputDialog(mainFrame, "Ingrese Precio:");
            String stockStr = JOptionPane.showInputDialog(mainFrame, "Ingrese Stock inicial:");

            try {
                BigDecimal precio = new BigDecimal(precioStr);
                int stock = Integer.parseInt(stockStr);

                // El ID se dejará en null o 0 ya que la DB lo autogenera.
                // Usamos '0' como marcador de posición para un producto nuevo.
                Producto nuevo = new Producto("0", nombre, precio, stock);

                if (productoDAO.guardarOActualizar(nuevo)) {
                    cargarProductos();
                    JOptionPane.showMessageDialog(mainFrame, "Producto agregado: " + nombre, "Éxito", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(mainFrame, "Error al guardar en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(mainFrame, "Error: Precio o Stock deben ser números válidos.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
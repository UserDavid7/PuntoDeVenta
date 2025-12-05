package modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import conexion.Conexion;

public class VentaDAO {

    // 🔑 CORRECCIÓN: Usamos una fecha segura que SQL Server acepta, en lugar de LocalDateTime.MIN (año 0).
    private static final LocalDateTime MIN_SQL_DATETIME = LocalDateTime.of(1753, 1, 1, 0, 0, 0);

    private void actualizarStock(Connection conn, List<Producto> productosVendidos) throws SQLException {
        String sql = "UPDATE Productos SET stock = stock - ? WHERE id_producto = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            
            for (Producto p : productosVendidos) {
                ps.setInt(1, p.getCantidadEnVenta());
                ps.setString(2, p.getCodigo()); 
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public int guardarVenta(Venta venta) {
        String sqlVenta = "INSERT INTO Ventas(fecha, total) VALUES(?, ?)";
        String sqlDetalle = "INSERT INTO DetalleVenta(id_venta, id_producto, cantidad, subtotal) VALUES(?, ?, ?, ?)";

        try (Connection conn = Conexion.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement psVenta = conn.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS)) {

                psVenta.setTimestamp(1, Timestamp.valueOf(venta.getFecha()));
                psVenta.setBigDecimal(2, BigDecimal.valueOf(venta.getTotal()));
                psVenta.executeUpdate();

                try (ResultSet rs = psVenta.getGeneratedKeys()) {
                    if (rs.next()) {

                        int idVenta = rs.getInt(1);

                        try (PreparedStatement psDet = conn.prepareStatement(sqlDetalle)) {

                            for (Producto p : venta.getProductos()) {
                                BigDecimal subtotalItem = p.getPrecio().multiply(BigDecimal.valueOf(p.getCantidadEnVenta()));

                                psDet.setInt(1, idVenta);
                                psDet.setString(2, p.getCodigo());
                                psDet.setInt(3, p.getCantidadEnVenta());
                                psDet.setBigDecimal(4, subtotalItem);
                                psDet.addBatch();
                            }

                            psDet.executeBatch();
                        }
                        
                        actualizarStock(conn, venta.getProductos());

                        conn.commit();
                        return idVenta; 

                    } else {
                        conn.rollback();
                        return -1;
                    }
                }
            } catch (Exception e) {
                conn.rollback();
                e.printStackTrace();
                return -1;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    // 🔑 NUEVO: Método público que usa el filtro seguro
    public List<Venta> obtenerTodas() {
        // Llama a obtenerVentasDesde con la fecha mínima segura para SQL Server.
        return obtenerVentasDesde(MIN_SQL_DATETIME); 
    }

    // Método principal de filtrado de ventas
    public List<Venta> obtenerVentasDesde(LocalDateTime fechaInicio) {
        List<Venta> lista = new ArrayList<>();
        
        String sql = "SELECT id_venta, fecha, total FROM Ventas WHERE fecha >= ? ORDER BY id_venta"; 

        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // 🔑 El error ocurría aquí porque fechaInicio era el año 0.
            ps.setTimestamp(1, Timestamp.valueOf(fechaInicio)); 

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id_venta");
                    Timestamp ts = rs.getTimestamp("fecha");
                    double total = rs.getBigDecimal("total").doubleValue();

                    List<Producto> detalles = obtenerDetallesPorVenta(id); 

                    lista.add(new Venta(id, ts.toLocalDateTime(), detalles, total));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }
    
    // El método obtenerDetallesPorVenta se mantiene como estaba
    public List<Producto> obtenerDetallesPorVenta(int idVenta) {
        // ... (Contenido del método sin cambios) ...
        List<Producto> lista = new ArrayList<>();

        String sql = """
            SELECT d.id_producto, d.cantidad, d.subtotal,
                   p.nombre, p.stock
            FROM DetalleVenta d
            LEFT JOIN Productos p ON p.id_producto = d.id_producto
            WHERE d.id_venta = ?
            """;

        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idVenta);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    String codigo = rs.getString("id_producto");
                    int cantidad = rs.getInt("cantidad");
                    BigDecimal subtotalItem = rs.getBigDecimal("subtotal");

                    BigDecimal precioUnitario = (cantidad > 0)
                        ? subtotalItem.divide(BigDecimal.valueOf(cantidad), 2, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO;

                    String nombre = rs.getString("nombre");
                    int stock = rs.getInt("stock");

                    Producto p = new Producto(
                            codigo,
                            nombre != null ? nombre : codigo,
                            precioUnitario, 
                            stock
                    );

                    p.setCantidadEnVenta(cantidad);

                    lista.add(p);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return lista;
    }
}
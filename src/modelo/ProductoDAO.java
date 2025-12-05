package modelo;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import conexion.Conexion;

public class ProductoDAO {

    public List<Producto> obtenerTodos() {
        List<Producto> lista = new ArrayList<>();
        // Nota: La columna en la DB es 'id_producto'
        String sql = "SELECT id_producto, nombre, precio, stock FROM Productos";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String codigo = rs.getString("id_producto");
                String nombre = rs.getString("nombre");
                BigDecimal precio = rs.getBigDecimal("precio");
                int stock = rs.getInt("stock");
                lista.add(new Producto(codigo, nombre, precio, stock));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    public Producto buscarPorCodigo(String codigoBuscado) {
        String sql = "SELECT id_producto, nombre, precio, stock FROM Productos WHERE id_producto = ?";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoBuscado);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String codigo = rs.getString("id_producto");
                    String nombre = rs.getString("nombre");
                    BigDecimal precio = rs.getBigDecimal("precio");
                    int stock = rs.getInt("stock");
                    return new Producto(codigo, nombre, precio, stock);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean guardarOActualizar(Producto p) {
        // La consulta de verificación busca si el ID/código ya existe
        String existsSql = "SELECT 1 FROM Productos WHERE id_producto = ?";

        // 🔑 CORRECCIÓN CLAVE: Excluir 'id_producto' del INSERT para que SQL Server lo genere
        String insertSql = "INSERT INTO Productos(nombre, precio, stock) VALUES(?, ?, ?)";

        // El UPDATE sí usa el ID para saber qué fila modificar
        String updateSql = "UPDATE Productos SET nombre=?, precio=?, stock=? WHERE id_producto=?";

        try (Connection conn = Conexion.getConnection();
             PreparedStatement psCheck = conn.prepareStatement(existsSql)) {

            psCheck.setString(1, p.getCodigo()); // Usar el código para buscar

            try (ResultSet rs = psCheck.executeQuery()) {
                if (rs.next()) {
                    // Lógica de ACTUALIZACIÓN (Si el producto existe)
                    try (PreparedStatement psUpd = conn.prepareStatement(updateSql)) {
                        psUpd.setString(1, p.getNombre());
                        psUpd.setBigDecimal(2, p.getPrecio());
                        psUpd.setInt(3, p.getStock());
                        psUpd.setString(4, p.getCodigo()); // Usar el ID en la cláusula WHERE
                        psUpd.executeUpdate();
                    }
                } else {
                    // Lógica de INSERCIÓN (Si el producto NO existe)
                    try (PreparedStatement psIns = conn.prepareStatement(insertSql)) {

                        // 🔑 CAMBIO DE ÍNDICES: Solo enviamos 3 valores (nombre, precio, stock)
                        psIns.setString(1, p.getNombre());     // 1
                        psIns.setBigDecimal(2, p.getPrecio()); // 2
                        psIns.setInt(3, p.getStock());         // 3

                        psIns.executeUpdate();

                        // NOTA: Si necesitas recuperar el nuevo ID autogenerado,
                        // lo harías aquí con psIns.getGeneratedKeys()
                    }
                }
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminar(String codigo) {
        String sql = "DELETE FROM Productos WHERE id_producto = ?";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
package conexion;

import java.sql.Connection;
import java.sql.DriverManager;

public class Conexion {

    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=TaqueriaDB;encrypt=false;";
    private static final String USER = "sa";
    private static final String PASS = "123456";

    // ESTE es el método que te está pidiendo el DAO
    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (Exception e) {
            throw new RuntimeException("Error al conectar a SQL Server: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        try (Connection conn = Conexion.getConnection()) {
            if (conn != null) {
                System.out.println("✅ Conexión exitosa a SQL Server!");
            }
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

}

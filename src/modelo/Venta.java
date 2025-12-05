package modelo;

import java.time.LocalDateTime;
import java.util.List;

public class Venta {

    private int id;
    private LocalDateTime fecha;
    private List<Producto> productos;
    private double total;

    public Venta(int id, LocalDateTime fecha, List<Producto> productos, double total) {
        this.id = id;
        this.fecha = fecha;
        this.productos = productos;
        this.total = total;
    }

    // --- Getters y Setters ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    public List<Producto> getProductos() { return productos; }
    public void setProductos(List<Producto> productos) { this.productos = productos; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
}

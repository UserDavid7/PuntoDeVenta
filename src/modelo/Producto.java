package modelo;

import java.math.BigDecimal;
import java.util.Vector;

public class Producto {
    private String codigo;
    private String nombre;
    private BigDecimal precio;
    private int stock;
    private int cantidadEnVenta;

    public Producto(String codigo, String nombre, BigDecimal precio, int stock) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.precio = precio;
        this.stock = stock;
        this.cantidadEnVenta = 0;
    }

    // --- Getters y Setters reales ---

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public BigDecimal getPrecio() { return precio; }
    public int getStock() { return stock; }
    public int getCantidadEnVenta() { return cantidadEnVenta; }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public void setCantidadEnVenta(int cantidadEnVenta) {
        this.cantidadEnVenta = cantidadEnVenta;
    }

    public void setNombre(String nuevoNombre) {
        this.nombre = nuevoNombre;
    }

    public void setPrecio(BigDecimal nuevoPrecio) {
        this.precio = nuevoPrecio;
    }

    // --- Método que la tabla usa para imprimir los datos ---
    public Vector<Object> toObjectArray() {
        Vector<Object> fila = new Vector<>();
        fila.add(codigo);
        fila.add(nombre);
        fila.add(precio);
        fila.add(stock);
        fila.add("Modificar");
        fila.add("Eliminar");
        return fila;
    }

    // --- Para ventas ---
    public Producto clonarParaVenta() {
        return new Producto(this.codigo, this.nombre, this.precio, this.stock);
    }

    public Object getId() {
        return codigo;
    }

    public Object getCantidad() {
        return cantidadEnVenta;
    }
}

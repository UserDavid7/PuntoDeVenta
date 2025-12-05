package modelo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class DatosSimulados {

    private static final List<Producto> listaProductos = new ArrayList<>();
    private static final List<Venta> listaVentas = new ArrayList<>();
    private static int proximoIdVenta = 1001;

    static {
        listaProductos.add(new Producto("T01", "Taco de bistec", new BigDecimal("18.00"), 200));
        listaProductos.add(new Producto("T02", "Taco de trompo", new BigDecimal("16.00"), 200));
        listaProductos.add(new Producto("T03", "Taco de barbacoa", new BigDecimal("20.00"), 150));

        listaProductos.add(new Producto("G01", "Gordita de chicharrón", new BigDecimal("25.00"), 100));
        listaProductos.add(new Producto("G02", "Gordita de frijoles", new BigDecimal("22.00"), 100));
        listaProductos.add(new Producto("G03", "Gordita de picadillo", new BigDecimal("25.00"), 100));

        listaProductos.add(new Producto("R01", "Refresco Coca-Cola", new BigDecimal("18.00"), 80));
        listaProductos.add(new Producto("R02", "Refresco Sprite", new BigDecimal("18.00"), 80));

        listaProductos.add(new Producto("A01", "Agua de horchata", new BigDecimal("15.00"), 120));
        listaProductos.add(new Producto("A02", "Agua de jamaica", new BigDecimal("15.00"), 120));
    }

    public static int generarNuevoIdVenta() {
        return proximoIdVenta++;
    }

    public static void guardarNuevaVenta(Venta venta) {
        for (Producto detalle : venta.getProductos()) {

            Producto productoOriginal = buscarProductoPorCodigo(detalle.getCodigo());
            if (productoOriginal != null) {
                productoOriginal.setStock(
                        productoOriginal.getStock() - detalle.getCantidadEnVenta()
                );
            }
        }
        listaVentas.add(venta);
    }

    public static List<Venta> obtenerTodasVentas() {
        return new ArrayList<>(listaVentas);
    }

    public static List<Producto> obtenerTodosProductos() {
        return new ArrayList<>(listaProductos);
    }

    public static Producto buscarProductoPorCodigo(String codigo) {
        return listaProductos.stream()
                .filter(p -> p.getCodigo().equals(codigo))
                .findFirst()
                .orElse(null);
    }

    public static void actualizarProducto(Producto p) {
        for (int i = 0; i < listaProductos.size(); i++) {
            if (listaProductos.get(i).getCodigo().equals(p.getCodigo())) {
                listaProductos.set(i, p);
                return;
            }
        }
        listaProductos.add(p);
    }

    public static void eliminarProducto(String codigo) {
        listaProductos.removeIf(p -> p.getCodigo().equals(codigo));
    }

    public static boolean verificarCredenciales(String username, String password) {
        return "david".equals(username) && "1234".equals(password);
    }

    public static void imprimirVentasEnConsola() {
        System.out.println("---- Ventas registradas ----");
        for (Venta v : listaVentas) {
            System.out.println("Venta ID: " + v.getId() +
                " | Total: " + v.getTotal() +
                " | Items: " + v.getProductos().size());
        }
    }
}

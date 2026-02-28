package inventario.sistema;

import inventario.modelo.Producto;
import inventario.modelo.Vendedor;
import inventario.modelo.Venta;
import inventario.reportes.Reportes;
import inventario.util.Validaciones;

import java.time.LocalDate;
import java.util.*;

public class Inventario {

    // FIX #4: singleton thread-safe con inicialización estática
    private static final Inventario instancia = new Inventario();

    private Map<String, Producto> catalogoProductos;
    private Map<String, Vendedor> registroVendedores;
    private List<Venta> historialVentas;

    private int contadorVentas;
    private double gananciasTotales;

    private Inventario() {
        catalogoProductos = new HashMap<>();
        registroVendedores = new HashMap<>();
        historialVentas = new ArrayList<>();
        contadorVentas = 0;
        gananciasTotales = 0.0;
    }

    public static Inventario getInstancia() {
        return instancia;
    }

    // ================= PRODUCTOS =================

    public boolean agregarProducto(Producto producto) {
        if (producto == null) return false;

        String id = producto.getIdProducto();
        if (catalogoProductos.containsKey(id)) {
            System.out.println("Error: Ya existe producto con ID " + id);
            return false;
        }

        catalogoProductos.put(id, producto);
        return true;
    }

    public Producto consultarProducto(String id) {
        return catalogoProductos.get(id);
    }

    public List<Producto> obtenerTodosLosProductos() {
        return new ArrayList<>(catalogoProductos.values());
    }

    public List<Producto> buscarProductosPorNombre(String nombre) {
        List<Producto> resultados = new ArrayList<>();
        if (nombre == null) return resultados;

        String busqueda = nombre.toLowerCase();
        for (Producto p : catalogoProductos.values()) {
            if (p.getNombre().toLowerCase().contains(busqueda)) {
                resultados.add(p);
            }
        }
        return resultados;
    }

    public boolean actualizarStock(String idProducto, int cantidad, boolean esAgregar) {
        Producto producto = catalogoProductos.get(idProducto);

        if (producto == null || cantidad <= 0) {
            System.out.println("Error: Datos inválidos");
            return false;
        }

        if (esAgregar) {
            producto.aumentarStock(cantidad);
        } else {
            if (!producto.hayStock(cantidad)) {
                System.out.println("Stock insuficiente");
                return false;
            }
            producto.reducirStock(cantidad);
        }
        return true;
    }

    // ================= VENDEDORES =================

    public boolean registrarVendedor(Vendedor vendedor) {
        if (vendedor == null) return false;

        String id = vendedor.getIdVendedor();
        if (registroVendedores.containsKey(id)) {
            System.out.println("Ya existe vendedor con ID " + id);
            return false;
        }

        registroVendedores.put(id, vendedor);
        return true;
    }

    public Vendedor consultarVendedor(String id) {
        return registroVendedores.get(id);
    }

    public List<Vendedor> obtenerTodosLosVendedores() {
        return new ArrayList<>(registroVendedores.values());
    }

    // ================= VENTAS =================

    public Venta realizarVenta(String idVendedor, String cliente, String metodoPago) {
        Vendedor vendedor = registroVendedores.get(idVendedor);

        if (vendedor == null) {
            System.out.println("Vendedor no encontrado");
            return null;
        }

        if (!vendedor.puedeVender()) {
            System.out.println("Vendedor inactivo");
            return null;
        }

        if (!Validaciones.validarMetodoPago(metodoPago)) {
            System.out.println("Método de pago inválido");
            return null;
        }

        contadorVentas++;
        String idVenta = "V" + String.format("%04d", contadorVentas);

        return new Venta(idVenta, vendedor, cliente, metodoPago);
    }

    /**
     * FIX #1: Solo Inventario descuenta el stock, una única vez.
     * Venta.agregarProducto() ya NO hace reducirStock().
     */
    public boolean agregarProductoAVenta(Venta venta, String idProducto, int cantidad) {
        if (venta == null || cantidad <= 0) return false;

        if (venta.isFinalizada()) {
            System.out.println("Error: La venta ya fue finalizada");
            return false;
        }

        Producto producto = catalogoProductos.get(idProducto);
        if (producto == null) {
            System.out.println("Producto no encontrado");
            return false;
        }

        if (!producto.hayStock(cantidad)) {
            System.out.println("Stock insuficiente. Disponible: " + producto.getStockActual());
            return false;
        }

        // Primero descontar stock
        producto.reducirStock(cantidad);

        // Luego registrar en la venta (sin que Venta vuelva a descontar)
        boolean agregado = venta.agregarProducto(producto, cantidad);

        if (!agregado) {
            // Si falla el registro en la venta, devolver el stock
            producto.aumentarStock(cantidad);
            return false;
        }

        return true;
    }

    /**
     * FIX #2: verifica flag finalizada para evitar doble registro.
     */
    public void finalizarVenta(Venta venta) {
        if (venta == null) {
            System.out.println("Venta inválida");
            return;
        }

        if (venta.isFinalizada()) {
            System.out.println("Error: La venta ya fue finalizada anteriormente");
            return;
        }

        if (venta.getProductosVendidos().isEmpty()) {
            System.out.println("No se puede finalizar venta vacía");
            return;
        }

        venta.finalizar(); // marca como finalizada antes de registrar
        historialVentas.add(venta);
        gananciasTotales += venta.calcularGanancia();

        System.out.println(venta.generarFactura());
        System.out.println("Venta finalizada correctamente");
    }

    public Venta consultarVenta(String idVenta) {
        for (Venta v : historialVentas) {
            if (v.getIdVenta().equals(idVenta)) {
                return v;
            }
        }
        return null;
    }

    public List<Venta> obtenerTodasLasVentas() {
        return new ArrayList<>(historialVentas);
    }

    // ================= REPORTES =================

    public void reporteInventario() {
        Reportes.reporteInventario(obtenerTodosLosProductos());
    }

    public void reporteVentasDiarias() {
        Reportes.reporteVentasDiarias(historialVentas);
    }

    public void reporteGanancias(LocalDate inicio, LocalDate fin) {
        Reportes.reporteGanancias(historialVentas, inicio, fin);
    }

    public void alertasStockBajo() {
        Reportes.alertaStockBajo(obtenerTodosLosProductos());
    }

    public void productosMasVendidos(int topN) {
        Reportes.reporteProductosMasVendidos(historialVentas, topN);
    }

    public void reporteGeneral() {
        System.out.println("\n========== REPORTE GENERAL ==========");
        System.out.println("Productos: " + catalogoProductos.size());
        System.out.println("Vendedores: " + registroVendedores.size());
        System.out.println("Ventas realizadas: " + historialVentas.size());
        System.out.printf("Ganancias totales: $%.2f\n", gananciasTotales);
        System.out.println("=====================================");
        alertasStockBajo();
    }
}

package inventario.modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Clase que representa una venta de productos
 */
public class Venta {

    private String idVenta;
    private LocalDateTime fechaVenta;
    private Vendedor vendedor;
    private Map<Producto, Integer> productosVendidos;
    private double total;
    private String metodoPago;
    private String cliente;
    // FIX #2: flag para evitar finalizar la misma venta dos veces
    private boolean finalizada;

    public Venta(String idVenta, Vendedor vendedor, String cliente, String metodoPago) {

        if (idVenta == null || idVenta.isBlank()) {
            throw new IllegalArgumentException("El ID de la venta es obligatorio");
        }

        if (vendedor == null || !vendedor.puedeVender()) {
            throw new IllegalArgumentException("El vendedor no es válido o está inactivo");
        }

        if (cliente == null || cliente.isBlank()) {
            throw new IllegalArgumentException("El cliente es obligatorio");
        }

        if (metodoPago == null || metodoPago.isBlank()) {
            throw new IllegalArgumentException("El método de pago es obligatorio");
        }

        this.idVenta = idVenta;
        this.fechaVenta = LocalDateTime.now();
        this.vendedor = vendedor;
        this.cliente = cliente;
        // FIX #3: normalizar método de pago a mayúsculas al guardar
        this.metodoPago = metodoPago.trim().toUpperCase();
        this.productosVendidos = new HashMap<>();
        this.total = 0.0;
        this.finalizada = false;
    }

    // =========================
    // Getters
    // =========================

    public String getIdVenta() { return idVenta; }
    public LocalDateTime getFechaVenta() { return fechaVenta; }
    public Vendedor getVendedor() { return vendedor; }
    public double getTotal() { return total; }
    public String getMetodoPago() { return metodoPago; }
    public String getCliente() { return cliente; }
    public boolean isFinalizada() { return finalizada; }

    public Map<Producto, Integer> getProductosVendidos() {
        return new HashMap<>(productosVendidos);
    }

    // =========================
    // Métodos de negocio
    // =========================

    /**
     * Agrega un producto a la venta.
     * FIX #1: ya NO reduce el stock aquí; eso lo hace Inventario.agregarProductoAVenta()
     * para evitar el doble descuento.
     */
    public boolean agregarProducto(Producto producto, int cantidad) {

        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo");
        }

        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }

        if (!vendedor.puedeVender()) {
            throw new IllegalStateException("El vendedor está inactivo");
        }

        if (finalizada) {
            throw new IllegalStateException("No se pueden agregar productos a una venta finalizada");
        }

        // Solo registra la cantidad; Inventario se encarga de descontar el stock
        productosVendidos.put(producto,
                productosVendidos.getOrDefault(producto, 0) + cantidad);
        calcularTotal();
        return true;
    }

    /**
     * Marca la venta como finalizada.
     * FIX #2: impide que se finalice más de una vez.
     */
    public void finalizar() {
        if (finalizada) {
            throw new IllegalStateException("La venta ya fue finalizada anteriormente");
        }
        this.finalizada = true;
    }

    private void calcularTotal() {
        total = 0.0;
        for (Map.Entry<Producto, Integer> entry : productosVendidos.entrySet()) {
            total += entry.getKey().getPrecioVenta() * entry.getValue();
        }
    }

    public double calcularGanancia() {
        double ganancia = 0.0;
        for (Map.Entry<Producto, Integer> entry : productosVendidos.entrySet()) {
            ganancia += entry.getKey().calcularGananciaUnitaria() * entry.getValue();
        }
        return ganancia;
    }

    public String generarFactura() {

        if (productosVendidos.isEmpty()) {
            throw new IllegalStateException("No se puede generar factura sin productos");
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        StringBuilder factura = new StringBuilder();

        factura.append("\n==========================================");
        factura.append("\n             FACTURA DE VENTA");
        factura.append("\n==========================================");
        factura.append("\nFolio: ").append(idVenta);
        factura.append("\nFecha: ").append(fechaVenta.format(formatter));
        factura.append("\nVendedor: ").append(vendedor.getNombre());
        factura.append("\nCliente: ").append(cliente);
        factura.append("\n------------------------------------------");
        factura.append("\nPRODUCTOS:");

        for (Map.Entry<Producto, Integer> entry : productosVendidos.entrySet()) {
            Producto p = entry.getKey();
            int cant = entry.getValue();
            double subtotal = p.getPrecioVenta() * cant;
            factura.append(String.format(
                    "\n%-30s %3d x $%7.2f = $%8.2f",
                    p.getNombre(), cant, p.getPrecioVenta(), subtotal));
        }

        factura.append("\n------------------------------------------");
        factura.append(String.format("\nTOTAL: $%.2f", total));
        factura.append(String.format("\nMétodo de pago: %s", metodoPago));
        factura.append("\n==========================================");

        return factura.toString();
    }

    public String consultar() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return "Venta: " + idVenta +
                "\nFecha: " + fechaVenta.format(formatter) +
                "\nVendedor: " + vendedor.getNombre() +
                "\nCliente: " + cliente +
                "\nProductos distintos: " + productosVendidos.size() +
                "\nTotal: $" + String.format("%.2f", total) +
                "\nGanancia: $" + String.format("%.2f", calcularGanancia()) +
                "\nEstado: " + (finalizada ? "Finalizada" : "En curso");
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return idVenta + " - " + fechaVenta.format(formatter) +
                " - $" + String.format("%.2f", total);
    }
}

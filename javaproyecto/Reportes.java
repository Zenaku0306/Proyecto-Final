package inventario.reportes;

import inventario.modelo.Producto;
import inventario.modelo.Venta;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Clase para generar reportes del sistema
 * Clase utilitaria (no instanciable)
 */
public final class Reportes {

    private Reportes() {
        throw new UnsupportedOperationException("Clase utilitaria");
    }

    // ==============================
    // REPORTE INVENTARIO
    // ==============================
    public static void reporteInventario(List<Producto> productos) {

        if (productos == null || productos.isEmpty()) {
            System.out.println("\nNo hay productos registrados.");
            return;
        }

        System.out.println("\n========== REPORTE DE INVENTARIO ==========");

        int totalProductos = productos.size();
        int totalUnidades = 0;
        double valorInventario = 0.0;
        double gananciaPotencial = 0.0;
        int productosStockBajo = 0;

        for (Producto p : productos) {

            if (p == null) continue;

            totalUnidades += p.getStockActual();
            valorInventario += p.getPrecioCompra() * p.getStockActual();
            gananciaPotencial += p.calcularGananciaUnitaria() * p.getStockActual();

            if (p.necesitaReposicion()) {
                productosStockBajo++;
            }
        }

        System.out.println("Total de productos distintos: " + totalProductos);
        System.out.println("Total de unidades en inventario: " + totalUnidades);
        System.out.printf("Valor del inventario (costo): $%.2f\n", valorInventario);
        System.out.printf("Ganancia potencial: $%.2f\n", gananciaPotencial);
        System.out.println("Productos con stock bajo: " + productosStockBajo);

        if (productosStockBajo > 0) {
            System.out.println("\nPRODUCTOS QUE NECESITAN REPOSICIÓN:");
            productos.stream()
                    .filter(Objects::nonNull)
                    .filter(Producto::necesitaReposicion)
                    .forEach(p ->
                            System.out.printf("  - %s (Stock: %d / Mínimo: %d)\n",
                                    p.getNombre(),
                                    p.getStockActual(),
                                    p.getStockMinimo())
                    );
        }

        System.out.println("============================================");
    }

    // ==============================
    // REPORTE VENTAS DIARIAS
    // ==============================
    public static void reporteVentasDiarias(List<Venta> ventas) {

        if (ventas == null || ventas.isEmpty()) {
            System.out.println("\nNo hay ventas registradas.");
            return;
        }

        LocalDate hoy = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        System.out.println("\n========== VENTAS DEL DÍA " + hoy.format(formatter) + " ==========");

        List<Venta> ventasHoy = ventas.stream()
                .filter(Objects::nonNull)
                .filter(v -> v.getFechaVenta().toLocalDate().equals(hoy))
                .collect(Collectors.toList());

        if (ventasHoy.isEmpty()) {
            System.out.println("No hay ventas registradas hoy.");
            return;
        }

        double totalVentas = 0.0;
        double totalGanancias = 0.0;
        int contador = 1;

        for (Venta v : ventasHoy) {
            System.out.println("\nVenta #" + contador++);
            System.out.println(v.consultar());
            System.out.println("--------------------");

            totalVentas += v.getTotal();
            totalGanancias += v.calcularGanancia();
        }

        System.out.println("\nRESUMEN:");
        System.out.printf("Total de ventas: %d\n", ventasHoy.size());
        System.out.printf("Monto total: $%.2f\n", totalVentas);
        System.out.printf("Ganancia del día: $%.2f\n", totalGanancias);
        System.out.println("============================================");
    }

    // ==============================
    // REPORTE GANANCIAS POR PERIODO
    // ==============================
    public static void reporteGanancias(List<Venta> ventas,
                                        LocalDate inicio,
                                        LocalDate fin) {

        if (ventas == null || ventas.isEmpty()) {
            System.out.println("\nNo hay ventas registradas.");
            return;
        }

        if (inicio == null || fin == null || inicio.isAfter(fin)) {
            throw new IllegalArgumentException("Rango de fechas inválido");
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        System.out.println("\n========== REPORTE DE GANANCIAS ==========");
        System.out.println("Período: " + inicio.format(formatter)
                + " - " + fin.format(formatter));

        List<Venta> ventasPeriodo = ventas.stream()
                .filter(Objects::nonNull)
                .filter(v -> {
                    LocalDate fecha = v.getFechaVenta().toLocalDate();
                    return (!fecha.isBefore(inicio) && !fecha.isAfter(fin));
                })
                .collect(Collectors.toList());

        if (ventasPeriodo.isEmpty()) {
            System.out.println("No hay ventas en este período.");
            return;
        }

        double totalVentas = 0.0;
        double totalGanancias = 0.0;

        for (Venta v : ventasPeriodo) {
            totalVentas += v.getTotal();
            totalGanancias += v.calcularGanancia();
        }

        double totalCostos = totalVentas - totalGanancias;
        double margenGanancia = totalVentas > 0
                ? (totalGanancias / totalVentas) * 100
                : 0;

        System.out.printf("Ventas totales: $%.2f\n", totalVentas);
        System.out.printf("Costo total: $%.2f\n", totalCostos);
        System.out.printf("Ganancia total: $%.2f\n", totalGanancias);
        System.out.printf("Margen de ganancia: %.1f%%\n", margenGanancia);
        System.out.printf("Número de ventas: %d\n", ventasPeriodo.size());
        System.out.println("============================================");
    }

    // ==============================
    // ALERTA STOCK BAJO
    // ==============================
    public static void alertaStockBajo(List<Producto> productos) {

        if (productos == null || productos.isEmpty()) {
            System.out.println("\nNo hay productos registrados.");
            return;
        }

        List<Producto> productosBajoStock = productos.stream()
                .filter(Objects::nonNull)
                .filter(Producto::necesitaReposicion)
                .collect(Collectors.toList());

        if (productosBajoStock.isEmpty()) {
            System.out.println("\nNo hay productos con stock bajo.");
            return;
        }

        System.out.println("\n¡¡¡ ALERTAS DE STOCK BAJO !!!");

        productosBajoStock.forEach(p ->
                System.out.printf("  • %s - Stock actual: %d (Mínimo: %d)\n",
                        p.getNombre(),
                        p.getStockActual(),
                        p.getStockMinimo())
        );
    }

    // ==============================
    // PRODUCTOS MÁS VENDIDOS
    // ==============================
    public static void reporteProductosMasVendidos(List<Venta> ventas, int topN) {

        if (ventas == null || ventas.isEmpty()) {
            System.out.println("\nNo hay ventas registradas.");
            return;
        }

        if (topN <= 0) {
            throw new IllegalArgumentException("topN debe ser mayor que cero");
        }

        System.out.println("\n========== PRODUCTOS MÁS VENDIDOS ==========");

        Map<Producto, Integer> ventasPorProducto = new HashMap<>();

        for (Venta venta : ventas) {
            if (venta == null) continue;

            for (Map.Entry<Producto, Integer> entry :
                    venta.getProductosVendidos().entrySet()) {

                ventasPorProducto.merge(
                        entry.getKey(),
                        entry.getValue(),
                        Integer::sum
                );
            }
        }

        if (ventasPorProducto.isEmpty()) {
            System.out.println("No hay productos vendidos.");
            return;
        }

        List<Map.Entry<Producto, Integer>> listaOrdenada =
                ventasPorProducto.entrySet()
                        .stream()
                        .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                        .limit(topN)
                        .collect(Collectors.toList());

        int posicion = 1;
        for (Map.Entry<Producto, Integer> entry : listaOrdenada) {
            System.out.printf("%d. %s - %d unidades vendidas\n",
                    posicion++,
                    entry.getKey().getNombre(),
                    entry.getValue());
        }

        System.out.println("==============================================");
    }
}
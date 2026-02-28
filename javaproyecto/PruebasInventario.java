package inventario.pruebas;

import inventario.sistema.Inventario;
import inventario.modelo.Producto;
import inventario.modelo.Vendedor;
import inventario.modelo.Venta;
import inventario.util.Validaciones;

/**
 * Clase para pruebas automatizadas del sistema
 */
public class PruebasInventario {

    private static final Inventario inventario = Inventario.getInstancia();

    public static void main(String[] args) {

        System.out.println("=== PRUEBAS DEL SISTEMA DE INVENTARIO ===\n");

        ejecutarPrueba("Validaciones", PruebasInventario::pruebaValidaciones);
        ejecutarPrueba("Agregar Producto", PruebasInventario::pruebaAgregarProducto);
        ejecutarPrueba("Registrar Vendedor", PruebasInventario::pruebaRegistrarVendedor);
        ejecutarPrueba("Realizar Venta", PruebasInventario::pruebaRealizarVenta);
        ejecutarPrueba("Límite de Stock", PruebasInventario::pruebaLimiteStock);
        ejecutarPrueba("Reportes", PruebasInventario::pruebaReportes);

        System.out.println("\n=== PRUEBAS COMPLETADAS ===");
    }

    // ==============================
    // MÉTODO GENERAL PARA EJECUTAR PRUEBAS
    // ==============================
    private static void ejecutarPrueba(String nombre, Runnable prueba) {
        System.out.println("\n--- PRUEBA: " + nombre + " ---");
        try {
            prueba.run();
            System.out.println("Resultado: OK");
        } catch (Exception e) {
            System.out.println("Resultado: FAIL");
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ==============================
    // PRUEBA 1
    // ==============================
    private static void pruebaValidaciones() {

        if (!Validaciones.validarEmail("test@email.com"))
            throw new RuntimeException("Email válido falló");

        if (Validaciones.validarEmail("test@invalido"))
            throw new RuntimeException("Email inválido pasó");

        if (!Validaciones.validarMetodoPago("Efectivo"))
            throw new RuntimeException("Método de pago válido falló");
    }

    // ==============================
    // PRUEBA 2
    // ==============================
    private static void pruebaAgregarProducto() {

        Producto p = new Producto(
                "TEST01",
                "Producto Test",
                "Descripción",
                100,
                200,
                10,
                2,
                "Pruebas"
        );

        if (!inventario.agregarProducto(p))
            throw new RuntimeException("No se pudo agregar producto");

        if (inventario.consultarProducto("TEST01") == null)
            throw new RuntimeException("No se pudo consultar producto");
    }

    // ==============================
    // PRUEBA 3
    // ==============================
    private static void pruebaRegistrarVendedor() {

        Vendedor v = new Vendedor(
                "VTEST01",
                "Vendedor Test",
                "test@vendedor.com",
                "555-0000",
                "Pruebas"
        );

        if (!inventario.registrarVendedor(v))
            throw new RuntimeException("No se pudo registrar vendedor");
    }

    // ==============================
    // PRUEBA 4
    // ==============================
    private static void pruebaRealizarVenta() {

        Venta venta = inventario.realizarVenta(
                "VTEST01",
                "Cliente Prueba",
                "Efectivo"
        );

        if (venta == null)
            throw new RuntimeException("No se pudo crear la venta");

        if (!inventario.agregarProductoAVenta(venta, "TEST01", 2))
            throw new RuntimeException("No se pudo agregar producto a venta");

        if (venta.getTotal() <= 0)
            throw new RuntimeException("Total incorrecto");

        inventario.finalizarVenta(venta);
    }

    // ==============================
    // PRUEBA 5
    // ==============================
    private static void pruebaLimiteStock() {

        Producto p = inventario.consultarProducto("TEST01");
        if (p == null)
            throw new RuntimeException("Producto no encontrado");

        int stockInicial = p.getStockActual();

        Venta venta = inventario.realizarVenta(
                "VTEST01",
                "Cliente Prueba2",
                "Tarjeta"
        );

        if (venta == null)
            throw new RuntimeException("No se pudo crear venta");

        boolean resultado = inventario.agregarProductoAVenta(
                venta,
                "TEST01",
                stockInicial + 5
        );

        if (resultado)
            throw new RuntimeException("Permitió vender más del stock disponible");
    }

    // ==============================
    // PRUEBA 6
    // ==============================
    private static void pruebaReportes() {

        inventario.reporteInventario();
        inventario.reporteVentasDiarias();
        inventario.alertasStockBajo();
        inventario.productosMasVendidos(3);
    }
}
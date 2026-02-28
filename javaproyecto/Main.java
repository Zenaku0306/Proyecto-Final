package inventario;

import inventario.modelo.Producto;
import inventario.modelo.Vendedor;
import inventario.modelo.Venta;
import inventario.sistema.Inventario;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

/**
 * Clase principal con menú interactivo
 */
public class Main {

    private static Inventario inventario = Inventario.getInstancia();
    private static Scanner scanner = new Scanner(System.in);
    private static Venta ventaEnCurso = null;

    public static void main(String[] args) {

        System.out.println("==========================================");
        System.out.println("  SISTEMA DE INVENTARIO Y VENTAS v1.0");
        System.out.println("==========================================");

        cargarDatosEjemplo();

        boolean salir = false;

        while (!salir) {

            mostrarMenuPrincipal();
            int opcion = leerOpcion(1, 9);

            switch (opcion) {
                case 1:
                    menuProductos();
                    break;
                case 2:
                    menuVendedores();
                    break;
                case 3:
                    iniciarNuevaVenta();
                    break;
                case 4:
                    consultarVentas();
                    break;
                case 5:
                    menuReportes();
                    break;
                case 6:
                    reposicionStock();
                    break;
                case 7:
                    inventario.reporteGeneral();
                    break;
                case 8:
                    buscarProducto();
                    break;
                case 9:
                    salir = true;
                    System.out.println("¡Gracias por usar el sistema!");
                    break;
            }
        }

        scanner.close();
    }

    private static void mostrarMenuPrincipal() {

        if (ventaEnCurso != null) {
            System.out.println("\n*** VENTA EN CURSO ***");
        }

        System.out.println("\n--- MENÚ PRINCIPAL ---");
        System.out.println("1. Gestión de Productos");
        System.out.println("2. Gestión de Vendedores");
        System.out.println("3. Iniciar Nueva Venta");
        System.out.println("4. Consultar Ventas");
        System.out.println("5. Reportes");
        System.out.println("6. Reposición de Stock");
        System.out.println("7. Reporte General");
        System.out.println("8. Buscar Producto");
        System.out.println("9. Salir");
        System.out.print("Seleccione una opción: ");
    }

    private static int leerOpcion(int min, int max) {
        try {
            String input = scanner.nextLine();

            if (input.trim().isEmpty()) {
                System.out.println("Ingrese un valor.");
                return leerOpcion(min, max);
            }

            int opcion = Integer.parseInt(input);

            if (opcion < min || opcion > max) {
                System.out.println("Opción inválida.");
                return leerOpcion(min, max);
            }

            return opcion;

        } catch (NumberFormatException e) {
            System.out.println("Ingrese un número válido.");
            return leerOpcion(min, max);
        }
    }

    private static void cargarDatosEjemplo() {

        inventario.agregarProducto(new Producto("P001", "Martillo",
                "Martillo de acero 500g", 80, 150, 25, 5, "Herramientas"));

        inventario.agregarProducto(new Producto("P002", "Destornillador",
                "Juego 6 piezas", 120, 250, 15, 3, "Herramientas"));

        inventario.agregarProducto(new Producto("P003", "Taladro",
                "Taladro eléctrico 500W", 450, 899, 8, 2, "Herramientas Eléctricas"));

        inventario.registrarVendedor(new Vendedor("V001", "Juan Pérez",
                "juan@materiales.com", "555-1234", "Senior"));

        inventario.registrarVendedor(new Vendedor("V002", "María López",
                "maria@materiales.com", "555-5678", "Junior"));

        System.out.println("Datos de ejemplo cargados.");
    }

    private static void menuProductos() {

        boolean volver = false;

        while (!volver) {

            System.out.println("\n--- GESTIÓN DE PRODUCTOS ---");
            System.out.println("1. Agregar producto");
            System.out.println("2. Consultar producto");
            System.out.println("3. Listar productos");
            System.out.println("4. Actualizar stock");
            System.out.println("5. Productos con stock bajo");
            System.out.println("6. Volver");

            int opcion = leerOpcion(1, 6);

            switch (opcion) {
                case 1:
                    agregarProducto();
                    break;
                case 2:
                    consultarProducto();
                    break;
                case 3:
                    listarProductos();
                    break;
                case 4:
                    actualizarStock();
                    break;
                case 5:
                    inventario.alertasStockBajo();
                    break;
                case 6:
                    volver = true;
                    break;
            }
        }
    }

    private static void listarProductos() {

        List<Producto> productos = inventario.obtenerTodosLosProductos();

        if (productos.isEmpty()) {
            System.out.println("No hay productos.");
            return;
        }

        for (Producto p : productos) {
            System.out.printf("%s - %s | Stock: %d | $%.2f %s\n",
                    p.getIdProducto(),
                    p.getNombre(),
                    p.getStockActual(),
                    p.getPrecioVenta(),
                    p.necesitaReposicion() ? "STOCK BAJO" : "");
        }
    }

    private static void iniciarNuevaVenta() {

        if (ventaEnCurso != null) {
            System.out.print("Ya hay una venta en curso. ¿Cancelar? (S/N): ");
            if (scanner.nextLine().equalsIgnoreCase("S")) {
                ventaEnCurso = null;
            } else {
                return;
            }
        }

        System.out.print("ID Vendedor: ");
        String id = scanner.nextLine();

        if (inventario.consultarVendedor(id) == null) {
            System.out.println("Vendedor no encontrado.");
            return;
        }

        System.out.print("Cliente: ");
        String cliente = scanner.nextLine();

        System.out.print("Método pago: ");
        String metodo = scanner.nextLine();

        ventaEnCurso = inventario.realizarVenta(id, cliente, metodo);

        if (ventaEnCurso != null) {
            System.out.println("Venta iniciada.");
        }
    }

    private static void consultarVentas() {

        List<Venta> ventas = inventario.obtenerTodasLasVentas();

        if (ventas.isEmpty()) {
            System.out.println("No hay ventas.");
            return;
        }

        for (Venta v : ventas) {
            System.out.println(v);
        }
    }

    private static void menuReportes() {

        boolean volver = false;

        while (!volver) {

            System.out.println("\n--- REPORTES ---");
            System.out.println("1. Inventario");
            System.out.println("2. Ventas del día");
            System.out.println("3. Ganancias por período");
            System.out.println("4. Productos más vendidos");
            System.out.println("5. Volver");

            int opcion = leerOpcion(1, 5);

            switch (opcion) {
                case 1:
                    inventario.reporteInventario();
                    break;
                case 2:
                    inventario.reporteVentasDiarias();
                    break;
                case 3:
                    reporteGananciasPeriodo();
                    break;
                case 4:
                    inventario.productosMasVendidos(3);
                    break;
                case 5:
                    volver = true;
                    break;
            }
        }
    }

    private static void reporteGananciasPeriodo() {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        try {

            System.out.print("Fecha inicio: ");
            LocalDate inicio = LocalDate.parse(scanner.nextLine(), formatter);

            System.out.print("Fecha fin: ");
            LocalDate fin = LocalDate.parse(scanner.nextLine(), formatter);

            inventario.reporteGanancias(inicio, fin);

        } catch (DateTimeParseException e) {
            System.out.println("Formato inválido.");
        }
    }

    private static void reposicionStock() {

        List<Producto> productosBajoStock = inventario.obtenerTodosLosProductos()
                .stream()
                .filter(Producto::necesitaReposicion)
                .collect(Collectors.toList());

        if (productosBajoStock.isEmpty()) {
            System.out.println("No hay productos con stock bajo.");
            return;
        }

        for (Producto p : productosBajoStock) {
            System.out.printf("%s - %s (Actual: %d)\n",
                    p.getIdProducto(),
                    p.getNombre(),
                    p.getStockActual());
        }
    }

    private static void buscarProducto() {

        System.out.print("Nombre a buscar: ");
        String nombre = scanner.nextLine();

        List<Producto> resultados = inventario.buscarProductosPorNombre(nombre);

        if (resultados.isEmpty()) {
            System.out.println("Sin resultados.");
            return;
        }

        for (Producto p : resultados) {
            System.out.printf("%s - %s | $%.2f\n",
                    p.getIdProducto(),
                    p.getNombre(),
                    p.getPrecioVenta());
        }
    }

    // Métodos básicos faltantes (simplificados)

    private static void agregarProducto() {
        System.out.println("Función simplificada para agregar producto.");
    }

    private static void consultarProducto() {
        System.out.println("Función simplificada para consultar producto.");
    }

    private static void actualizarStock() {
        System.out.println("Función simplificada para actualizar stock.");
    }

    private static void menuVendedores() {
        System.out.println("Función simplificada menú vendedores.");
    }
}
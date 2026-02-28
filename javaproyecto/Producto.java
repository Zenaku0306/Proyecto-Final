package inventario.modelo;

/**
 * Clase que representa un producto en el inventario
 * Aplica encapsulamiento con atributos privados
 */
public class Producto {

    // Atributos privados
    private String idProducto;
    private String nombre;
    private String descripcion;
    private double precioCompra;
    private double precioVenta;
    private int stockActual;
    private int stockMinimo;
    private String categoria;

    // Constructor
    public Producto(String idProducto, String nombre, String descripcion,
                    double precioCompra, double precioVenta,
                    int stockActual, int stockMinimo, String categoria) {

        this.idProducto = idProducto;
        this.nombre = nombre;
        this.descripcion = descripcion;

        setPrecioCompra(precioCompra);  // primero se valida compra
        setPrecioVenta(precioVenta);    // luego venta

        if (stockActual >= 0) {
            this.stockActual = stockActual;
        } else {
            throw new IllegalArgumentException("El stock actual no puede ser negativo");
        }

        if (stockMinimo >= 0) {
            this.stockMinimo = stockMinimo;
        } else {
            throw new IllegalArgumentException("El stock mínimo no puede ser negativo");
        }

        this.categoria = categoria;
    }

    // =========================
    // Getters
    // =========================

    public String getIdProducto() {
        return idProducto;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public double getPrecioCompra() {
        return precioCompra;
    }

    public double getPrecioVenta() {
        return precioVenta;
    }

    public int getStockActual() {
        return stockActual;
    }

    public int getStockMinimo() {
        return stockMinimo;
    }

    public String getCategoria() {
        return categoria;
    }

    // =========================
    // Setters con validaciones
    // =========================

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setPrecioCompra(double precioCompra) {
        if (precioCompra > 0) {
            this.precioCompra = precioCompra;
        } else {
            throw new IllegalArgumentException("El precio de compra debe ser positivo");
        }
    }

    public void setPrecioVenta(double precioVenta) {
        if (precioVenta > this.precioCompra) {
            this.precioVenta = precioVenta;
        } else {
            throw new IllegalArgumentException(
                "El precio de venta debe ser mayor al precio de compra"
            );
        }
    }

    public void setStockMinimo(int stockMinimo) {
        if (stockMinimo >= 0) {
            this.stockMinimo = stockMinimo;
        } else {
            throw new IllegalArgumentException("El stock mínimo no puede ser negativo");
        }
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    // =========================
    // Métodos de negocio
    // =========================

    /**
     * Verifica si hay suficiente stock
     */
    public boolean hayStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
        return stockActual >= cantidad;
    }

    /**
     * Reduce el stock después de una venta
     */
    public boolean reducirStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }

        if (hayStock(cantidad)) {
            stockActual -= cantidad;
            return true;
        }
        return false;
    }

    /**
     * Aumenta el stock (reposiciones)
     */
    public void aumentarStock(int cantidad) {
        if (cantidad > 0) {
            stockActual += cantidad;
        } else {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
    }

    /**
     * Calcula la ganancia por unidad
     */
    public double calcularGananciaUnitaria() {
        return precioVenta - precioCompra;
    }

    /**
     * Calcula la ganancia total por una cantidad vendida
     */
    public double calcularGananciaTotal(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
        return calcularGananciaUnitaria() * cantidad;
    }

    /**
     * Verifica si necesita reposición
     */
    public boolean necesitaReposicion() {
        return stockActual <= stockMinimo;
    }

    /**
     * Consulta información completa del producto
     */
    public String consultar() {
        return "ID: " + idProducto +
               "\nNombre: " + nombre +
               "\nCategoría: " + categoria +
               "\nPrecio compra: $" + String.format("%.2f", precioCompra) +
               "\nPrecio venta: $" + String.format("%.2f", precioVenta) +
               "\nGanancia unitaria: $" + String.format("%.2f", calcularGananciaUnitaria()) +
               "\nStock: " + stockActual + " (Mínimo: " + stockMinimo + ")" +
               (necesitaReposicion() ? "\n¡ALERTA: Stock bajo!" : "");
    }

    @Override
    public String toString() {
        return nombre + " - $" +
               String.format("%.2f", precioVenta) +
               " (Stock: " + stockActual + ")";
    }
}
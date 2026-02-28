package inventario.util;

import java.util.Set;
import java.util.regex.Pattern;

/**
 * Clase utilitaria para validaciones del sistema
 * No debe instanciarse
 */
public final class Validaciones {

    // Expresión regular compilada una sola vez (más eficiente)
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$"
    );

    // Métodos de pago permitidos
    private static final Set<String> METODOS_VALIDOS = Set.of(
        "EFECTIVO",
        "TARJETA",
        "TRANSFERENCIA",
        "CRÉDITO"
    );

    // Constructor privado para evitar instanciación
    private Validaciones() {
        throw new UnsupportedOperationException("Clase utilitaria, no debe instanciarse");
    }

    /**
     * Valida formato de email
     */
    public static boolean validarEmail(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Valida que un precio sea positivo
     */
    public static boolean validarPrecio(double precio) {
        return precio > 0;
    }

    /**
     * Valida que una cantidad de stock sea válida
     */
    public static boolean validarStock(int stock) {
        return stock >= 0;
    }

    /**
     * Valida que un texto no esté vacío
     */
    public static boolean validarTextoNoVacio(String texto) {
        return texto != null && !texto.isBlank();
    }

    /**
     * Valida método de pago permitido
     */
    public static boolean validarMetodoPago(String metodo) {
        if (metodo == null || metodo.isBlank()) {
            return false;
        }
        return METODOS_VALIDOS.contains(metodo.trim().toUpperCase());
    }
}
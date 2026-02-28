package inventario.modelo;

import inventario.util.Validaciones;

/**
 * Clase que representa un vendedor del sistema
 * Aplica encapsulamiento y validaciones
 */
public class Vendedor {

    // Atributos privados
    private String idVendedor;
    private String nombre;
    private String email;
    private String telefono;
    private String cargo;
    private boolean activo;

    // Constructor
    public Vendedor(String idVendedor, String nombre, String email,
                     String telefono, String cargo) {

        if (idVendedor == null || idVendedor.isBlank()) {
            throw new IllegalArgumentException("El ID del vendedor es obligatorio");
        }

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }

        if (cargo == null || cargo.isBlank()) {
            throw new IllegalArgumentException("El cargo es obligatorio");
        }

        this.idVendedor = idVendedor;
        this.nombre = nombre;
        setEmail(email);       // valida email
        setTelefono(telefono); // valida teléfono
        this.cargo = cargo;
        this.activo = true;    // por defecto activo
    }

    // =========================
    // Getters
    // =========================

    public String getIdVendedor() {
        return idVendedor;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCargo() {
        return cargo;
    }

    public boolean isActivo() {
        return activo;
    }

    // =========================
    // Setters con validaciones
    // =========================

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        this.nombre = nombre;
    }

    public void setEmail(String email) {
        if (email == null || !Validaciones.validarEmail(email)) {
            throw new IllegalArgumentException("Email no válido");
        }
        this.email = email;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            throw new IllegalArgumentException("El teléfono es obligatorio");
        }
        this.telefono = telefono;
    }

    public void setCargo(String cargo) {
        if (cargo == null || cargo.isBlank()) {
            throw new IllegalArgumentException("El cargo no puede estar vacío");
        }
        this.cargo = cargo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    // =========================
    // Métodos de negocio
    // =========================

    /**
     * Verifica si el vendedor puede realizar ventas
     */
    public boolean puedeVender() {
        return activo;
    }

    /**
     * Desactiva el vendedor
     */
    public void desactivar() {
        this.activo = false;
    }

    /**
     * Activa el vendedor
     */
    public void activar() {
        this.activo = true;
    }

    /**
     * Consulta información del vendedor
     */
    public String consultar() {
        return "ID: " + idVendedor +
               "\nNombre: " + nombre +
               "\nEmail: " + email +
               "\nTeléfono: " + telefono +
               "\nCargo: " + cargo +
               "\nEstado: " + (activo ? "Activo" : "Inactivo");
    }

    @Override
    public String toString() {
        return nombre + " (" + cargo + ") - " +
               (activo ? "Activo" : "Inactivo");
    }
}
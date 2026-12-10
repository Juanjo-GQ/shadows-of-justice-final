package model;

/**
 * Excepción personalizada para controlar errores de validación
 * y reglas de negocio dentro de Shadows of Justice.
 */
public class DatosInvalidosException extends Exception {

    public DatosInvalidosException(String mensaje) {
        super(mensaje);
    }
}

package model;

/**
 * Enumeración de habilidades tácticas disponibles para el superhéroe.
 */
public enum Habilidad {
    CURACION("Curación Avanzada", "Recupera el 40% de la vida máxima de forma inmediata."),
    AUMENTO_FUERZA("Aumento de Fuerza", "Duplica tu fuerza de ataque durante 3 turnos."),
    AUMENTO_SUERTE("Aumento de Suerte", "Aumenta +30% tu suerte (críticos y esquivo) durante 3 turnos.");

    private final String nombre;
    private final String descripcion;

    Habilidad(String nombre, String descripcion) {
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }
}

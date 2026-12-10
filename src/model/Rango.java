package model;

/**
 * Representa los rangos que puede alcanzar un superhéroe
 * a medida que supera niveles infinitos en la partida.
 */
public enum Rango {
    BRONCE("Bronce", 1, 0, 0, 0),
    PLATA("Plata", 3, 4, 20, 5),
    ORO("Oro", 6, 8, 40, 10),
    PLATINO("Platino", 10, 14, 70, 15),
    DIAMANTE("Diamante", 15, 22, 110, 20),
    LEYENDA("Leyenda", 22, 35, 160, 25);

    private final String nombreVisible;
    private final int nivelMinimo;
    private final int bonoFuerza;
    private final int bonoVida;
    private final int bonoSuerte;

    Rango(String nombreVisible, int nivelMinimo, int bonoFuerza, int bonoVida, int bonoSuerte) {
        this.nombreVisible = nombreVisible;
        this.nivelMinimo = nivelMinimo;
        this.bonoFuerza = bonoFuerza;
        this.bonoVida = bonoVida;
        this.bonoSuerte = bonoSuerte;
    }

    public String getNombreVisible() {
        return nombreVisible;
    }

    public int getNivelMinimo() {
        return nivelMinimo;
    }

    public int getBonoFuerza() {
        return bonoFuerza;
    }

    public int getBonoVida() {
        return bonoVida;
    }

    public int getBonoSuerte() {
        return bonoSuerte;
    }

    /**
     * Determina el rango correspondiente a un nivel dado.
     */
    public static Rango obtenerPorNivel(int nivel) {
        Rango rangoAlcanzado = BRONCE;
        for (Rango rango : Rango.values()) {
            if (nivel >= rango.nivelMinimo) {
                rangoAlcanzado = rango;
            }
        }
        return rangoAlcanzado;
    }

    /**
     * Devuelve el siguiente rango disponible o null si ya alcanzó el rango máximo.
     */
    public Rango obtenerSiguienteRango() {
        Rango[] rangos = Rango.values();
        int siguienteIndice = this.ordinal() + 1;
        if (siguienteIndice < rangos.length) {
            return rangos[siguienteIndice];
        }
        return null;
    }

    /**
     * Busca un rango por su nombre de enumeración o nombre visible.
     */
    public static Rango desdeTexto(String texto) throws DatosInvalidosException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new DatosInvalidosException("El rango no puede estar vacío.");
        }
        String limpio = texto.trim();
        for (Rango rango : Rango.values()) {
            if (rango.name().equalsIgnoreCase(limpio) || rango.nombreVisible.equalsIgnoreCase(limpio)) {
                return rango;
            }
        }
        throw new DatosInvalidosException("Rango no reconocido: " + texto);
    }
}

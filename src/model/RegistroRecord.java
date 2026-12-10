package model;

/**
 * Representa un registro histórico de récord local almacenado en archivo CSV.
 */
public class RegistroRecord implements Comparable<RegistroRecord> {

    private static final String SEPARADOR = ";";

    private String nombreJugador;
    private String nombreHeroe;
    private int nivelAlcanzado;
    private String rangoAlcanzado;
    private int puntaje;
    private long tiempoSegundos;
    private String fecha;

    public RegistroRecord(String nombreJugador, String nombreHeroe, int nivelAlcanzado,
                          String rangoAlcanzado, int puntaje, long tiempoSegundos, String fecha) {
        this.nombreJugador = limpiarTextoCsv(nombreJugador);
        this.nombreHeroe = limpiarTextoCsv(nombreHeroe);
        this.nivelAlcanzado = Math.max(1, nivelAlcanzado);
        this.rangoAlcanzado = limpiarTextoCsv(rangoAlcanzado);
        this.puntaje = Math.max(0, puntaje);
        this.tiempoSegundos = Math.max(0L, tiempoSegundos);
        this.fecha = limpiarTextoCsv(fecha);
    }

    private String limpiarTextoCsv(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace(SEPARADOR, ",").trim();
    }

    /**
     * Convierte el registro en una línea lista para guardar en archivo CSV.
     */
    public String aLineaCsv() {
        return nombreJugador + SEPARADOR
                + nombreHeroe + SEPARADOR
                + nivelAlcanzado + SEPARADOR
                + rangoAlcanzado + SEPARADOR
                + puntaje + SEPARADOR
                + tiempoSegundos + SEPARADOR
                + fecha;
    }

    /**
     * Reconstruye un RegistroRecord a partir de una línea del archivo CSV.
     */
    public static RegistroRecord desdeLineaCsv(String linea) throws DatosInvalidosException {
        if (linea == null || linea.trim().isEmpty()) {
            throw new DatosInvalidosException("Línea de récord vacía.");
        }
        String[] partes = linea.split(SEPARADOR);
        if (partes.length < 7) {
            throw new DatosInvalidosException("Formato inválido en línea de récord: " + linea);
        }
        try {
            int nivel = Integer.parseInt(partes[2].trim());
            int puntos = Integer.parseInt(partes[4].trim());
            long tiempo = Long.parseLong(partes[5].trim());
            return new RegistroRecord(
                    partes[0].trim(),
                    partes[1].trim(),
                    nivel,
                    partes[3].trim(),
                    puntos,
                    tiempo,
                    partes[6].trim()
            );
        } catch (NumberFormatException e) {
            throw new DatosInvalidosException("Error al leer números del récord: " + e.getMessage());
        }
    }

    @Override
    public int compareTo(RegistroRecord otro) {
        // Mayor puntaje primero
        int comparacionPuntaje = Integer.compare(otro.puntaje, this.puntaje);
        if (comparacionPuntaje != 0) {
            return comparacionPuntaje;
        }
        // En empate, mayor nivel alcanzado primero
        int comparacionNivel = Integer.compare(otro.nivelAlcanzado, this.nivelAlcanzado);
        if (comparacionNivel != 0) {
            return comparacionNivel;
        }
        // En empate, menor tiempo primero
        return Long.compare(this.tiempoSegundos, otro.tiempoSegundos);
    }

    // Getters

    public String getNombreJugador() {
        return nombreJugador;
    }

    public String getNombreHeroe() {
        return nombreHeroe;
    }

    public int getNivelAlcanzado() {
        return nivelAlcanzado;
    }

    public String getRangoAlcanzado() {
        return rangoAlcanzado;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public long getTiempoSegundos() {
        return tiempoSegundos;
    }

    public String getFecha() {
        return fecha;
    }
}

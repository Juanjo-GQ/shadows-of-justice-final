package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Encapsula el estado completo de una partida en curso o guardada,
 * incluyendo el héroe, el nivel infinito actual, el puntaje y el tiempo transcurrido.
 */
public class Partida {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private String nombreJugador;
    private Superheroe heroe;
    private int nivelActual;
    private int enemigosDerrotados;
    private int puntaje;
    private long tiempoAcumuladoSegundos;
    private long marcaInicioSesionMillis;
    private String fechaGuardado;
    private boolean activa;

    public Partida(String nombreJugador, Superheroe heroe) {
        this.nombreJugador = nombreJugador;
        this.heroe = heroe;
        this.nivelActual = 1;
        this.enemigosDerrotados = 0;
        this.puntaje = 0;
        this.tiempoAcumuladoSegundos = 0;
        this.marcaInicioSesionMillis = System.currentTimeMillis();
        this.fechaGuardado = LocalDateTime.now().format(FORMATO_FECHA);
        this.activa = true;
    }

    /**
     * Reinicia el punto de referencia del reloj cuando se empieza o reanuda la partida.
     */
    public void iniciarCronometro() {
        this.marcaInicioSesionMillis = System.currentTimeMillis();
    }

    /**
     * Suma al tiempo acumulado los segundos transcurridos desde la última marca.
     */
    public void actualizarTiempoAcumulado() {
        long ahora = System.currentTimeMillis();
        if (this.marcaInicioSesionMillis > 0 && ahora >= this.marcaInicioSesionMillis) {
            long transcurrido = (ahora - this.marcaInicioSesionMillis) / 1000L;
            this.tiempoAcumuladoSegundos += transcurrido;
        }
        this.marcaInicioSesionMillis = ahora;
    }

    /**
     * Calcula el tiempo total de partida en segundos sin perder precisión.
     */
    public long obtenerTiempoTotalSegundos() {
        if (!this.activa || this.marcaInicioSesionMillis <= 0) {
            return this.tiempoAcumuladoSegundos;
        }
        long ahora = System.currentTimeMillis();
        long sesionActual = Math.max(0L, (ahora - this.marcaInicioSesionMillis) / 1000L);
        return this.tiempoAcumuladoSegundos + sesionActual;
    }

    /**
     * Devuelve el tiempo total en formato mm:ss o hh:mm:ss.
     */
    public String obtenerTiempoFormateado() {
        return formatearSegundos(obtenerTiempoTotalSegundos());
    }

    /**
     * Utilidad estática para formatear segundos en texto legible.
     */
    public static String formatearSegundos(long totalSegundos) {
        long seguro = Math.max(0L, totalSegundos);
        long horas = seguro / 3600;
        long minutos = (seguro % 3600) / 60;
        long segundos = seguro % 60;
        if (horas > 0) {
            return String.format("%02d:%02d:%02d", horas, minutos, segundos);
        }
        return String.format("%02d:%02d", minutos, segundos);
    }

    /**
     * Registra la victoria contra un enemigo y actualiza el contador y puntaje.
     */
    public void registrarVictoriaEnemigo(int puntosGanados) {
        this.enemigosDerrotados++;
        this.puntaje += Math.max(0, puntosGanados);
        this.nivelActual++;
    }

    public void actualizarFechaGuardado() {
        this.fechaGuardado = LocalDateTime.now().format(FORMATO_FECHA);
    }

    // Getters y setters

    public String getNombreJugador() {
        return nombreJugador;
    }

    public void setNombreJugador(String nombreJugador) {
        this.nombreJugador = nombreJugador;
    }

    public Superheroe getHeroe() {
        return heroe;
    }

    public void setHeroe(Superheroe heroe) {
        this.heroe = heroe;
    }

    public int getNivelActual() {
        return nivelActual;
    }

    public void setNivelActual(int nivelActual) {
        this.nivelActual = Math.max(1, nivelActual);
    }

    public int getEnemigosDerrotados() {
        return enemigosDerrotados;
    }

    public void setEnemigosDerrotados(int enemigosDerrotados) {
        this.enemigosDerrotados = Math.max(0, enemigosDerrotados);
    }

    public int getPuntaje() {
        return puntaje;
    }

    public void setPuntaje(int puntaje) {
        this.puntaje = Math.max(0, puntaje);
    }

    public long getTiempoAcumuladoSegundos() {
        return tiempoAcumuladoSegundos;
    }

    public void setTiempoAcumuladoSegundos(long tiempoAcumuladoSegundos) {
        this.tiempoAcumuladoSegundos = Math.max(0L, tiempoAcumuladoSegundos);
    }

    public String getFechaGuardado() {
        return fechaGuardado;
    }

    public void setFechaGuardado(String fechaGuardado) {
        this.fechaGuardado = fechaGuardado;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }
}

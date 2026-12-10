package model;

import java.util.Random;

/**
 * Clase base abstracta que representa a cualquier combatiente del juego
 * (superhéroes y villanos) con sus atributos compartidos y acciones comunes.
 */
public abstract class Personaje {

    protected static final int MIN_VIDA = 0;
    protected static final int MAX_SUERTE = 90;
    protected static final int MAX_PROBABILIDAD_ESQUIVO_BASE = 55;
    protected static final int MAX_PROBABILIDAD_ESQUIVO_ACTIVO = 80;
    protected static final int BONO_POSTURA_ESQUIVO = 30;
    protected static final int CURACION_BASICA = 15;

    protected String nombre;
    protected int fuerza;
    protected int velocidad;
    protected int vidaActual;
    protected int vidaMaxima;
    protected int suerte;
    protected boolean defendiendo;
    protected boolean esquivando;

    public Personaje(String nombre, int fuerza, int velocidad, int vidaMaxima, int suerte) {
        this.nombre = nombre;
        this.fuerza = Math.max(1, fuerza);
        this.velocidad = Math.max(1, velocidad);
        this.vidaMaxima = Math.max(10, vidaMaxima);
        this.vidaActual = this.vidaMaxima;
        this.suerte = Math.max(0, Math.min(suerte, MAX_SUERTE));
        this.defendiendo = false;
        this.esquivando = false;
    }

    /**
     * Activa la postura defensiva para reducir a la mitad el siguiente golpe recibido.
     */
    public void activarDefensa() {
        this.defendiendo = true;
    }

    /**
     * Activa la postura de esquivo para aumentar la probabilidad de evadir el próximo golpe.
     */
    public void activarPosturaEsquivo() {
        this.esquivando = true;
    }

    /**
     * Calcula si el personaje logra esquivar un ataque según su velocidad, suerte y postura.
     */
    public boolean intentarEsquivar(Random random) {
        int probabilidadBase = (this.velocidad / 3) + (obtenerSuerteEfectiva() / 4);
        int probabilidadFinal;
        if (this.esquivando) {
            probabilidadFinal = Math.min(probabilidadBase + BONO_POSTURA_ESQUIVO, MAX_PROBABILIDAD_ESQUIVO_ACTIVO);
            this.esquivando = false;
        } else {
            probabilidadFinal = Math.min(probabilidadBase, MAX_PROBABILIDAD_ESQUIVO_BASE);
        }
        return random.nextInt(100) < probabilidadFinal;
    }

    /**
     * Aplica daño al personaje considerando si estaba defendiendo.
     * Devuelve el daño real recibido.
     */
    public int recibirDanio(int danioBase) {
        int danioSeguro = Math.max(0, danioBase);
        int danioAplicado = danioSeguro;

        if (this.defendiendo) {
            danioAplicado = Math.max(1, danioSeguro / 2);
            this.defendiendo = false;
        }

        this.vidaActual = Math.max(MIN_VIDA, this.vidaActual - danioAplicado);
        return danioAplicado;
    }

    /**
     * Recupera puntos de vida sin superar el límite de vidaMaxima.
     * Devuelve la cantidad real de vida recuperada.
     */
    public int recuperarVida(int cantidad) {
        if (cantidad <= 0 || this.vidaActual >= this.vidaMaxima) {
            return 0;
        }
        int vidaAnterior = this.vidaActual;
        this.vidaActual = Math.min(this.vidaActual + cantidad, this.vidaMaxima);
        return this.vidaActual - vidaAnterior;
    }

    /**
     * Recuperación básica compartida por todos los personajes.
     */
    public int recuperarBasico() {
        return recuperarVida(CURACION_BASICA);
    }

    /**
     * Indica si el personaje sigue en pie.
     */
    public boolean estaVivo() {
        return this.vidaActual > MIN_VIDA;
    }

    /**
     * Permite a las subclases modificar la suerte efectiva si tienen mejoras activas.
     */
    public int obtenerSuerteEfectiva() {
        return this.suerte;
    }

    /**
     * Genera un resumen textual con las estadísticas actuales del personaje.
     */
    public String obtenerResumenEstadisticas() {
        return String.format("%s [%s] | HP: %d/%d | Fuerza: %d | Velocidad: %d | Suerte: %d%%",
                this.nombre, obtenerTipo(), this.vidaActual, this.vidaMaxima,
                this.fuerza, this.velocidad, obtenerSuerteEfectiva());
    }

    public abstract int atacar(Personaje oponente, Random random);

    public abstract int ataqueEspecial(Personaje oponente, Random random);

    public abstract String obtenerTipo();

    // Getters y setters encapsulados

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getFuerza() {
        return fuerza;
    }

    public void setFuerza(int fuerza) {
        this.fuerza = Math.max(1, fuerza);
    }

    public int getVelocidad() {
        return velocidad;
    }

    public void setVelocidad(int velocidad) {
        this.velocidad = Math.max(1, velocidad);
    }

    public int getVidaActual() {
        return vidaActual;
    }

    public void setVidaActual(int vidaActual) {
        this.vidaActual = Math.max(MIN_VIDA, Math.min(vidaActual, this.vidaMaxima));
    }

    public int getVidaMaxima() {
        return vidaMaxima;
    }

    public void setVidaMaxima(int vidaMaxima) {
        this.vidaMaxima = Math.max(10, vidaMaxima);
        if (this.vidaActual > this.vidaMaxima) {
            this.vidaActual = this.vidaMaxima;
        }
    }

    public int getSuerte() {
        return suerte;
    }

    public void setSuerte(int suerte) {
        this.suerte = Math.max(0, Math.min(suerte, MAX_SUERTE));
    }

    public boolean isDefendiendo() {
        return defendiendo;
    }

    public void setDefendiendo(boolean defendiendo) {
        this.defendiendo = defendiendo;
    }

    public boolean isEsquivando() {
        return esquivando;
    }

    public void setEsquivando(boolean esquivando) {
        this.esquivando = esquivando;
    }
}

package model;

import java.util.Random;

/**
 * Representa al superhéroe controlado por el jugador.
 * Hereda de Personaje e incorpora progresión por niveles, rangos,
 * habilidades tácticas y mejoras acumulables.
 */
public class Superheroe extends Personaje {

    public static final int BONO_ATAQUE_ESPECIAL = 25;
    public static final int DURACION_HABILIDAD_TURNOS = 3;
    public static final int BONO_SUERTE_HABILIDAD = 30;
    public static final int ENFRIAMIENTO_ESPECIAL_TURNOS = 3;
    public static final int USOS_INICIALES_HABILIDAD = 2;

    private static final int MEJORA_VIDA = 25;
    private static final int MEJORA_FUERZA = 6;
    private static final int MEJORA_VELOCIDAD = 8;
    private static final int MEJORA_SUERTE = 8;
    private static final double PORCENTAJE_CURACION_AVANZADA = 0.40;

    private int nivel;
    private Rango rango;
    private int usosCuracion;
    private int usosAumentoFuerza;
    private int usosAumentoSuerte;
    private int turnosFuerzaAumentada;
    private int turnosSuerteAumentada;
    private int enfriamientoEspecial;
    private int mejorasAplicadas;
    private boolean ultimoGolpeCritico;

    public Superheroe(String nombre, int fuerza, int velocidad, int vidaMaxima, int suerte) {
        super(nombre, fuerza, velocidad, vidaMaxima, suerte);
        this.nivel = 1;
        this.rango = Rango.BRONCE;
        this.usosCuracion = USOS_INICIALES_HABILIDAD;
        this.usosAumentoFuerza = USOS_INICIALES_HABILIDAD;
        this.usosAumentoSuerte = USOS_INICIALES_HABILIDAD;
        this.turnosFuerzaAumentada = 0;
        this.turnosSuerteAumentada = 0;
        this.enfriamientoEspecial = 0;
        this.mejorasAplicadas = 0;
        this.ultimoGolpeCritico = false;
    }

    /**
     * Calcula la fuerza efectiva actual considerando la habilidad Aumento de Fuerza.
     */
    public int obtenerFuerzaEfectiva() {
        return (this.turnosFuerzaAumentada > 0) ? this.fuerza * 2 : this.fuerza;
    }

    @Override
    public int obtenerSuerteEfectiva() {
        int total = this.suerte + ((this.turnosSuerteAumentada > 0) ? BONO_SUERTE_HABILIDAD : 0);
        return Math.min(total, MAX_SUERTE);
    }

    @Override
    public int atacar(Personaje oponente, Random random) {
        int danioBase = obtenerFuerzaEfectiva();
        this.ultimoGolpeCritico = esGolpeCritico(random);
        if (this.ultimoGolpeCritico) {
            danioBase = (int) Math.round(danioBase * 1.5);
        }
        return oponente.recibirDanio(danioBase);
    }

    /**
     * Sobrecarga del método atacar para golpes con poder multiplicado.
     */
    public int atacar(Personaje oponente, int multiplicadorPoder, Random random) {
        int factor = Math.max(1, multiplicadorPoder);
        int danioBase = obtenerFuerzaEfectiva() * factor;
        this.ultimoGolpeCritico = esGolpeCritico(random);
        if (this.ultimoGolpeCritico) {
            danioBase = (int) Math.round(danioBase * 1.4);
        }
        return oponente.recibirDanio(danioBase);
    }

    @Override
    public int ataqueEspecial(Personaje oponente, Random random) {
        int danioBase = obtenerFuerzaEfectiva() + BONO_ATAQUE_ESPECIAL;
        this.ultimoGolpeCritico = esGolpeCritico(random);
        if (this.ultimoGolpeCritico) {
            danioBase += 15;
        }
        this.enfriamientoEspecial = ENFRIAMIENTO_ESPECIAL_TURNOS;
        return oponente.recibirDanio(danioBase);
    }

    @Override
    public String obtenerTipo() {
        return "Superhéroe";
    }

    private boolean esGolpeCritico(Random random) {
        return random.nextInt(100) < obtenerSuerteEfectiva();
    }

    /**
     * Activa la habilidad de Curación Avanzada (40% de vida máxima).
     */
    public int usarHabilidadCuracion() throws DatosInvalidosException {
        if (this.usosCuracion <= 0) {
            throw new DatosInvalidosException("No te quedan usos de la habilidad Curación Avanzada.");
        }
        if (this.vidaActual >= this.vidaMaxima) {
            throw new DatosInvalidosException("Tu vida ya está al máximo; guarda la habilidad para después.");
        }
        int cantidad = Math.max(20, (int) Math.round(this.vidaMaxima * PORCENTAJE_CURACION_AVANZADA));
        this.usosCuracion--;
        return recuperarVida(cantidad);
    }

    /**
     * Activa la habilidad de Aumento de Fuerza durante varios turnos.
     */
    public void usarHabilidadAumentoFuerza() throws DatosInvalidosException {
        if (this.usosAumentoFuerza <= 0) {
            throw new DatosInvalidosException("No te quedan usos de la habilidad Aumento de Fuerza.");
        }
        this.usosAumentoFuerza--;
        this.turnosFuerzaAumentada = DURACION_HABILIDAD_TURNOS;
    }

    /**
     * Activa la habilidad de Aumento de Suerte durante varios turnos.
     */
    public void usarHabilidadAumentoSuerte() throws DatosInvalidosException {
        if (this.usosAumentoSuerte <= 0) {
            throw new DatosInvalidosException("No te quedan usos de la habilidad Aumento de Suerte.");
        }
        this.usosAumentoSuerte--;
        this.turnosSuerteAumentada = DURACION_HABILIDAD_TURNOS;
    }

    /**
     * Reduce en 1 los contadores de efectos temporales y enfriamiento al cerrar un turno.
     */
    public void avanzarTurnoEfectos() {
        if (this.turnosFuerzaAumentada > 0) {
            this.turnosFuerzaAumentada--;
        }
        if (this.turnosSuerteAumentada > 0) {
            this.turnosSuerteAumentada--;
        }
        if (this.enfriamientoEspecial > 0) {
            this.enfriamientoEspecial--;
        }
    }

    /**
     * Incrementa el nivel del héroe y verifica si asciende de rango.
     * Si sube de rango, aplica bonificaciones automáticas de rango y devuelve true.
     */
    public boolean subirNivel() {
        this.nivel++;
        Rango nuevoRango = Rango.obtenerPorNivel(this.nivel);
        if (nuevoRango != this.rango) {
            this.rango = nuevoRango;
            this.fuerza += nuevoRango.getBonoFuerza();
            this.vidaMaxima += nuevoRango.getBonoVida();
            this.vidaActual = Math.min(this.vidaMaxima, this.vidaActual + nuevoRango.getBonoVida());
            setSuerte(this.suerte + nuevoRango.getBonoSuerte());
            this.usosCuracion++;
            this.usosAumentoFuerza++;
            this.usosAumentoSuerte++;
            return true;
        }
        return false;
    }

    /**
     * Aplica una mejora elegida por el jugador al superar un nivel.
     */
    public String aplicarMejora(int opcionMejora) throws DatosInvalidosException {
        String detalle;
        switch (opcionMejora) {
            case 1:
                this.vidaMaxima += MEJORA_VIDA;
                recuperarVida(MEJORA_VIDA);
                detalle = "+25 Vida Máxima y +25 HP recuperados (Vida Máx: " + this.vidaMaxima + ")";
                break;
            case 2:
                this.fuerza += MEJORA_FUERZA;
                detalle = "+6 Fuerza base (Fuerza actual: " + this.fuerza + ")";
                break;
            case 3:
                this.velocidad += MEJORA_VELOCIDAD;
                detalle = "+8 Velocidad para esquivar mejor (Velocidad actual: " + this.velocidad + ")";
                break;
            case 4:
                setSuerte(this.suerte + MEJORA_SUERTE);
                detalle = "+8% Suerte para críticos y esquivo (Suerte actual: " + this.suerte + "%)";
                break;
            case 5:
                this.usosCuracion++;
                this.usosAumentoFuerza++;
                this.usosAumentoSuerte++;
                detalle = "+1 uso recargado en todas las habilidades (Curación, Fuerza y Suerte)";
                break;
            default:
                throw new DatosInvalidosException("Opción de mejora inválida. Elige un número entre 1 y 5.");
        }
        this.mejorasAplicadas++;
        return detalle;
    }

    /**
     * Restablece estados transitorios al terminar un combate y prepara al héroe para el siguiente nivel.
     */
    public void prepararParaSiguienteCombate() {
        this.defendiendo = false;
        this.esquivando = false;
        this.enfriamientoEspecial = 0;
        // Recupera un pequeño respiro del 20% al vencer un nivel
        recuperarVida((int) Math.round(this.vidaMaxima * 0.20));
    }

    // Getters y setters

    public int getNivel() {
        return nivel;
    }

    public void setNivel(int nivel) {
        this.nivel = Math.max(1, nivel);
    }

    public Rango getRango() {
        return rango;
    }

    public void setRango(Rango rango) {
        this.rango = (rango != null) ? rango : Rango.BRONCE;
    }

    public int getUsosCuracion() {
        return usosCuracion;
    }

    public void setUsosCuracion(int usosCuracion) {
        this.usosCuracion = Math.max(0, usosCuracion);
    }

    public int getUsosAumentoFuerza() {
        return usosAumentoFuerza;
    }

    public void setUsosAumentoFuerza(int usosAumentoFuerza) {
        this.usosAumentoFuerza = Math.max(0, usosAumentoFuerza);
    }

    public int getUsosAumentoSuerte() {
        return usosAumentoSuerte;
    }

    public void setUsosAumentoSuerte(int usosAumentoSuerte) {
        this.usosAumentoSuerte = Math.max(0, usosAumentoSuerte);
    }

    public int getTurnosFuerzaAumentada() {
        return turnosFuerzaAumentada;
    }

    public void setTurnosFuerzaAumentada(int turnosFuerzaAumentada) {
        this.turnosFuerzaAumentada = Math.max(0, turnosFuerzaAumentada);
    }

    public int getTurnosSuerteAumentada() {
        return turnosSuerteAumentada;
    }

    public void setTurnosSuerteAumentada(int turnosSuerteAumentada) {
        this.turnosSuerteAumentada = Math.max(0, turnosSuerteAumentada);
    }

    public int getEnfriamientoEspecial() {
        return enfriamientoEspecial;
    }

    public void setEnfriamientoEspecial(int enfriamientoEspecial) {
        this.enfriamientoEspecial = Math.max(0, enfriamientoEspecial);
    }

    public int getMejorasAplicadas() {
        return mejorasAplicadas;
    }

    public void setMejorasAplicadas(int mejorasAplicadas) {
        this.mejorasAplicadas = Math.max(0, mejorasAplicadas);
    }

    public boolean isUltimoGolpeCritico() {
        return ultimoGolpeCritico;
    }
}

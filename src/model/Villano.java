package model;

import java.util.Random;

/**
 * Representa a los villanos y jefes generados en los niveles infinitos.
 * Hereda de Personaje e implementa decisiones basadas en contexto y azar (sin IA).
 */
public class Villano extends Personaje {

    public static final int ACCION_ATACAR = 1;
    public static final int ACCION_GOLPE_POTENCIADO = 2;
    public static final int ACCION_DEFENDER = 3;
    public static final int ACCION_ATAQUE_ESPECIAL = 4;
    public static final int ACCION_CURARSE = 5;
    public static final int ACCION_ESQUIVAR = 6;

    private static final int MAX_BONO_TRAMPA = 6;
    private static final int UMBRAL_VIDA_BAJA_PORCENTAJE = 35;

    private int nivelAmenaza;
    private boolean esJefe;
    private int ultimoBonoTrampa;
    private int curacionesRestantes;

    public Villano(String nombre, int fuerza, int velocidad, int vidaMaxima, int suerte,
                   int nivelAmenaza, boolean esJefe) {
        super(nombre, fuerza, velocidad, vidaMaxima, suerte);
        this.nivelAmenaza = Math.max(1, nivelAmenaza);
        this.esJefe = esJefe;
        this.ultimoBonoTrampa = 0;
        this.curacionesRestantes = esJefe ? 2 : 1;
    }

    @Override
    public int atacar(Personaje oponente, Random random) {
        this.ultimoBonoTrampa = random.nextInt(MAX_BONO_TRAMPA);
        int danioBase = this.fuerza + this.ultimoBonoTrampa;
        return oponente.recibirDanio(danioBase);
    }

    /**
     * Sobrecarga del método atacar con multiplicador de poder y posible trampa aleatoria.
     */
    public int atacar(Personaje oponente, int multiplicadorPoder, Random random) {
        int factor = Math.max(1, multiplicadorPoder);
        this.ultimoBonoTrampa = random.nextInt(MAX_BONO_TRAMPA);
        int danioBase = (this.fuerza * factor) + this.ultimoBonoTrampa;
        return oponente.recibirDanio(danioBase);
    }

    @Override
    public int ataqueEspecial(Personaje oponente, Random random) {
        this.ultimoBonoTrampa = 0;
        int extraJefe = this.esJefe ? this.nivelAmenaza : 0;
        int danioEspecial = (this.fuerza * 2) + extraJefe;
        return oponente.recibirDanio(danioEspecial);
    }

    @Override
    public String obtenerTipo() {
        return this.esJefe ? "Jefe Villano" : "Villano";
    }

    /**
     * Decide la acción del villano utilizando reglas simples por contexto
     * (porcentaje de vida actual) combinadas con números aleatorios.
     */
    public int decidirAccionPorContexto(Random random) {
        int porcentajeVida = (this.vidaActual * 100) / Math.max(1, this.vidaMaxima);
        int dado = random.nextInt(100);

        if (porcentajeVida <= UMBRAL_VIDA_BAJA_PORCENTAJE) {
            if (this.curacionesRestantes > 0 && dado < 40) {
                return ACCION_CURARSE;
            } else if (dado < 65) {
                return ACCION_DEFENDER;
            } else if (dado < 85) {
                return ACCION_ATAQUE_ESPECIAL;
            } else {
                return ACCION_ESQUIVAR;
            }
        } else {
            if (dado < 45) {
                return ACCION_ATACAR;
            } else if (dado < 65) {
                return ACCION_GOLPE_POTENCIADO;
            } else if (dado < 80) {
                return ACCION_ATAQUE_ESPECIAL;
            } else if (dado < 90) {
                return ACCION_DEFENDER;
            } else {
                return ACCION_ESQUIVAR;
            }
        }
    }

    /**
     * Permite al villano curarse una cantidad proporcional a su vida máxima.
     */
    public int usarCuracionVillano() {
        if (this.curacionesRestantes <= 0) {
            return 0;
        }
        this.curacionesRestantes--;
        int cantidad = Math.max(15, (int) Math.round(this.vidaMaxima * 0.25));
        return recuperarVida(cantidad);
    }

    // Getters y setters

    public int getNivelAmenaza() {
        return nivelAmenaza;
    }

    public boolean isEsJefe() {
        return esJefe;
    }

    public int getUltimoBonoTrampa() {
        return ultimoBonoTrampa;
    }

    public int getCuracionesRestantes() {
        return curacionesRestantes;
    }
}

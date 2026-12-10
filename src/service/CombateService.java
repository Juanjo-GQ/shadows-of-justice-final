package service;

import model.DatosInvalidosException;
import model.Habilidad;
import model.Superheroe;
import model.Villano;

import java.util.Random;

/**
 * Capa de lógica de negocio responsable de ejecutar y validar
 * todas las acciones de combate por turnos entre superhéroes y villanos.
 */
public class CombateService {

    public static final int ACCION_GOLPE_BASICO = 1;
    public static final int ACCION_GOLPE_POTENCIADO = 2;
    public static final int ACCION_DEFENDER = 3;
    public static final int ACCION_ESQUIVAR = 4;
    public static final int ACCION_ATAQUE_ESPECIAL = 5;
    public static final int ACCION_CURACION_BASICA = 6;

    private static final int MULTIPLICADOR_POTENCIADO = 2;
    private static final int PRECISION_BASE_POTENCIADO = 75;

    private final Random random;

    public CombateService() {
        this(new Random());
    }

    public CombateService(Random random) {
        this.random = random;
    }

    /**
     * Ejecuta la acción de combate seleccionada por el jugador y devuelve el relato del turno.
     */
    public String ejecutarAccionHeroe(Superheroe heroe, Villano villano, int opcionAccion)
            throws DatosInvalidosException {
        switch (opcionAccion) {
            case ACCION_GOLPE_BASICO:
                return ejecutarGolpeBasicoHeroe(heroe, villano);
            case ACCION_GOLPE_POTENCIADO:
                return ejecutarGolpePotenciadoHeroe(heroe, villano);
            case ACCION_DEFENDER:
                heroe.activarDefensa();
                return heroe.getNombre() + " adopta postura de DEFENSA (próximo daño reducido a la mitad).";
            case ACCION_ESQUIVAR:
                heroe.activarPosturaEsquivo();
                return heroe.getNombre() + " se prepara para ESQUIVAR el próximo ataque enemigo.";
            case ACCION_ATAQUE_ESPECIAL:
                return ejecutarAtaqueEspecialHeroe(heroe, villano);
            case ACCION_CURACION_BASICA:
                return ejecutarCuracionBasicaHeroe(heroe);
            default:
                throw new DatosInvalidosException("Acción de combate no válida.");
        }
    }

    /**
     * Ejecuta una de las tres habilidades tácticas del superhéroe.
     */
    public String ejecutarHabilidadHeroe(Superheroe heroe, Habilidad habilidad)
            throws DatosInvalidosException {
        if (habilidad == null) {
            throw new DatosInvalidosException("Debe seleccionar una habilidad válida.");
        }

        switch (habilidad) {
            case CURACION:
                int vidaRecuperada = heroe.usarHabilidadCuracion();
                return heroe.getNombre() + " usa CURACIÓN AVANZADA y recupera " + vidaRecuperada
                        + " HP (HP actual: " + heroe.getVidaActual() + "/" + heroe.getVidaMaxima() + ").";
            case AUMENTO_FUERZA:
                heroe.usarHabilidadAumentoFuerza();
                return heroe.getNombre() + " activa AUMENTO DE FUERZA: su ataque se duplica ("
                        + heroe.obtenerFuerzaEfectiva() + " de fuerza) durante "
                        + Superheroe.DURACION_HABILIDAD_TURNOS + " turnos.";
            case AUMENTO_SUERTE:
                heroe.usarHabilidadAumentoSuerte();
                return heroe.getNombre() + " activa AUMENTO DE SUERTE: su suerte sube a "
                        + heroe.obtenerSuerteEfectiva() + "% durante "
                        + Superheroe.DURACION_HABILIDAD_TURNOS + " turnos.";
            default:
                throw new DatosInvalidosException("Habilidad no soportada.");
        }
    }

    /**
     * Ejecuta el turno del villano usando decisión por contexto y azar (sin IA).
     */
    public String ejecutarTurnoVillano(Villano villano, Superheroe heroe) {
        if (!villano.estaVivo()) {
            return villano.getNombre() + " ya ha sido derrotado.";
        }

        int decision = villano.decidirAccionPorContexto(this.random);

        switch (decision) {
            case Villano.ACCION_ATACAR:
                return ejecutarAtaqueVillano(villano, heroe, false, false);
            case Villano.ACCION_GOLPE_POTENCIADO:
                return ejecutarAtaqueVillano(villano, heroe, true, false);
            case Villano.ACCION_ATAQUE_ESPECIAL:
                return ejecutarAtaqueVillano(villano, heroe, false, true);
            case Villano.ACCION_DEFENDER:
                villano.activarDefensa();
                return villano.getNombre() + " entra en guardia y se DEFIENDE del próximo golpe.";
            case Villano.ACCION_ESQUIVAR:
                villano.activarPosturaEsquivo();
                return villano.getNombre() + " se prepara para ESQUIVAR tu siguiente ataque.";
            case Villano.ACCION_CURARSE:
                int curado = villano.usarCuracionVillano();
                if (curado > 0) {
                    return villano.getNombre() + " aprovecha su turno para CURARSE +" + curado
                            + " HP (HP actual: " + villano.getVidaActual() + "/" + villano.getVidaMaxima() + ").";
                }
                // Si ya tiene vida llena o sin cargas, ataca en su lugar
                return ejecutarAtaqueVillano(villano, heroe, false, false);
            default:
                return ejecutarAtaqueVillano(villano, heroe, false, false);
        }
    }

    /**
     * Actualiza los contadores de efectos activos y enfriamiento al cerrar un turno.
     */
    public void finalizarTurno(Superheroe heroe) {
        heroe.avanzarTurnoEfectos();
    }

    private String ejecutarGolpeBasicoHeroe(Superheroe heroe, Villano villano) {
        if (villano.intentarEsquivar(this.random)) {
            return heroe.getNombre() + " lanza un golpe básico, ¡pero " + villano.getNombre() + " logró ESQUIVARLO!";
        }
        boolean villanoDefendia = villano.isDefendiendo();
        int danio = heroe.atacar(villano, this.random);
        return construirMensajeAtaqueHeroe(heroe, villano, "golpe básico", danio, villanoDefendia);
    }

    private String ejecutarGolpePotenciadoHeroe(Superheroe heroe, Villano villano) {
        int precision = Math.min(95, PRECISION_BASE_POTENCIADO + (heroe.obtenerSuerteEfectiva() / 3));
        if (this.random.nextInt(100) >= precision) {
            return heroe.getNombre() + " intenta un GOLPE POTENCIADO (x" + MULTIPLICADOR_POTENCIADO
                    + "), ¡pero falló por falta de precisión!";
        }
        if (villano.intentarEsquivar(this.random)) {
            return heroe.getNombre() + " desata un GOLPE POTENCIADO, ¡pero " + villano.getNombre()
                    + " logró ESQUIVARLO!";
        }
        boolean villanoDefendia = villano.isDefendiendo();
        int danio = heroe.atacar(villano, MULTIPLICADOR_POTENCIADO, this.random);
        return construirMensajeAtaqueHeroe(heroe, villano, "GOLPE POTENCIADO (x2)", danio, villanoDefendia);
    }

    private String ejecutarAtaqueEspecialHeroe(Superheroe heroe, Villano villano) throws DatosInvalidosException {
        if (heroe.getEnfriamientoEspecial() > 0) {
            throw new DatosInvalidosException("El Ataque Especial aún está recargando (faltan "
                    + heroe.getEnfriamientoEspecial() + " turno(s)).");
        }
        if (villano.intentarEsquivar(this.random)) {
            heroe.setEnfriamientoEspecial(Superheroe.ENFRIAMIENTO_ESPECIAL_TURNOS);
            return heroe.getNombre() + " lanza su ATAQUE ESPECIAL, ¡pero " + villano.getNombre()
                    + " lo ESQUIVÓ por los pelos!";
        }
        boolean villanoDefendia = villano.isDefendiendo();
        int danio = heroe.ataqueEspecial(villano, this.random);
        return construirMensajeAtaqueHeroe(heroe, villano, "ATAQUE ESPECIAL", danio, villanoDefendia);
    }

    private String ejecutarCuracionBasicaHeroe(Superheroe heroe) throws DatosInvalidosException {
        if (heroe.getVidaActual() >= heroe.getVidaMaxima()) {
            throw new DatosInvalidosException("Ya tienes la vida al máximo ("
                    + heroe.getVidaActual() + "/" + heroe.getVidaMaxima() + ").");
        }
        int recuperado = heroe.recuperarBasico();
        return heroe.getNombre() + " toma un respiro y recupera +" + recuperado
                + " HP (HP actual: " + heroe.getVidaActual() + "/" + heroe.getVidaMaxima() + ").";
    }

    private String construirMensajeAtaqueHeroe(Superheroe heroe, Villano villano, String nombreGolpe,
                                               int danio, boolean villanoDefendia) {
        StringBuilder mensaje = new StringBuilder();
        mensaje.append(heroe.getNombre()).append(" conecta un ").append(nombreGolpe)
                .append(" contra ").append(villano.getNombre());
        if (heroe.isUltimoGolpeCritico()) {
            mensaje.append(" [¡GOLPE CRÍTICO!]");
        }
        if (villanoDefendia) {
            mensaje.append(" (defensa redujo el daño)");
        }
        mensaje.append(" infligiendo ").append(danio).append(" de daño.");
        return mensaje.toString();
    }

    private String ejecutarAtaqueVillano(Villano villano, Superheroe heroe,
                                         boolean potenciado, boolean especial) {
        if (heroe.intentarEsquivar(this.random)) {
            return villano.getNombre() + " intenta atacar, ¡pero " + heroe.getNombre() + " ESQUIVÓ el golpe sin recibir daño!";
        }

        boolean heroeDefendia = heroe.isDefendiendo();
        int danio;
        String tipoGolpe;

        if (especial) {
            danio = villano.ataqueEspecial(heroe, this.random);
            tipoGolpe = "ATAQUE ESPECIAL (trampa duplicada)";
        } else if (potenciado) {
            danio = villano.atacar(heroe, MULTIPLICADOR_POTENCIADO, this.random);
            tipoGolpe = "GOLPE POTENCIADO";
        } else {
            danio = villano.atacar(heroe, this.random);
            tipoGolpe = "ataque";
        }

        StringBuilder mensaje = new StringBuilder();
        mensaje.append(villano.getNombre()).append(" ejecuta un ").append(tipoGolpe)
                .append(" contra ").append(heroe.getNombre());
        if (!especial && villano.getUltimoBonoTrampa() > 0) {
            mensaje.append(" [¡Hizo trampa +").append(villano.getUltimoBonoTrampa()).append("!]");
        }
        if (heroeDefendia) {
            mensaje.append(" (bloqueado parcialmente por tu defensa)");
        }
        mensaje.append(" causando ").append(danio).append(" de daño.");
        return mensaje.toString();
    }
}

package service;

import model.DatosInvalidosException;
import model.Partida;
import model.Rango;
import model.RegistroRecord;
import model.Superheroe;
import model.Villano;
import repository.PartidaRepository;
import repository.RecordRepository;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Capa de servicio principal que coordina las reglas del negocio:
 * creación de partidas, niveles infinitos con dificultad progresiva,
 * ascensos de rango, mejoras, persistencia y récords locales.
 */
public class JuegoService {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final int INTERVALO_NIVEL_JEFE = 5;
    private static final int PUNTOS_BASE_NIVEL = 100;
    private static final int BONO_PUNTOS_JEFE = 250;

    private static final String[] NOMBRES_VILLANOS = {
        "Venom", "Duende Verde", "Loki", "Hela", "Ultrón",
        "Magneto", "Doctor Doom", "Thanos", "Kang", "Galactus"
    };

    private static final String[] NOMBRES_JEFES = {
        "Thanos", "Hela", "Ultrón", "Doctor Doom", "Galactus"
    };

    private final PartidaRepository partidaRepository;
    private final RecordRepository recordRepository;
    private final CombateService combateService;

    public JuegoService(PartidaRepository partidaRepository,
                        RecordRepository recordRepository,
                        CombateService combateService) {
        this.partidaRepository = partidaRepository;
        this.recordRepository = recordRepository;
        this.combateService = combateService;
    }

    /**
     * Inicializa los datos de prueba del repositorio de récords si todavía no existen.
     */
    public void inicializarDatosBase() throws IOException {
        this.recordRepository.inicializarDatosDePruebaSiNoExiste();
    }

    /**
     * Devuelve el catálogo inicial de superhéroes jugables.
     */
    public List<Superheroe> obtenerCatalogoHeroes() {
        List<Superheroe> catalogo = new ArrayList<>();
        catalogo.add(new Superheroe("Spiderman", 14, 45, 110, 20));
        catalogo.add(new Superheroe("Thor", 18, 30, 130, 12));
        catalogo.add(new Superheroe("Iron Man", 16, 38, 115, 22));
        catalogo.add(new Superheroe("Black Panther", 15, 50, 105, 25));
        return catalogo;
    }

    /**
     * Valida los datos e inicia una nueva partida en el nivel 1.
     */
    public Partida iniciarNuevaPartida(String nombreJugador, int indiceHeroe) throws DatosInvalidosException {
        if (nombreJugador == null || nombreJugador.trim().isEmpty()) {
            throw new DatosInvalidosException("El nombre del jugador no puede estar vacío.");
        }
        String nombreLimpio = nombreJugador.trim();
        if (nombreLimpio.length() < 2 || nombreLimpio.length() > 25) {
            throw new DatosInvalidosException("El nombre del jugador debe tener entre 2 y 25 caracteres.");
        }

        List<Superheroe> catalogo = obtenerCatalogoHeroes();
        if (indiceHeroe < 0 || indiceHeroe >= catalogo.size()) {
            throw new DatosInvalidosException("El superhéroe seleccionado no existe en el catálogo.");
        }

        Superheroe heroeSeleccionado = catalogo.get(indiceHeroe);
        Partida nuevaPartida = new Partida(nombreLimpio, heroeSeleccionado);
        nuevaPartida.iniciarCronometro();
        return nuevaPartida;
    }

    /**
     * Genera un villano para cualquier nivel infinito (1, 2, 3, ..., N)
     * con aumento progresivo de fuerza, velocidad, vida y suerte.
     * Cada 5 niveles genera un Jefe Villano más poderoso.
     */
    public Villano generarVillanoParaNivel(int nivel) {
        int nivelSeguro = Math.max(1, nivel);
        boolean esJefe = (nivelSeguro % INTERVALO_NIVEL_JEFE == 0);

        String nombre;
        if (esJefe) {
            int indiceJefe = ((nivelSeguro / INTERVALO_NIVEL_JEFE) - 1) % NOMBRES_JEFES.length;
            int cicloJefe = ((nivelSeguro / INTERVALO_NIVEL_JEFE) - 1) / NOMBRES_JEFES.length;
            nombre = "[JEFE] " + NOMBRES_JEFES[indiceJefe]
                    + (cicloJefe > 0 ? " MK-" + (cicloJefe + 1) : "");
        } else {
            int indiceVillano = (nivelSeguro - 1) % NOMBRES_VILLANOS.length;
            int ciclo = (nivelSeguro - 1) / NOMBRES_VILLANOS.length;
            nombre = NOMBRES_VILLANOS[indiceVillano]
                    + (ciclo > 0 ? " (Élite Nv." + nivelSeguro + ")" : "");
        }

        int fuerza = 9 + (nivelSeguro * 3) + (esJefe ? 5 : 0);
        int velocidad = Math.min(80, 20 + (nivelSeguro * 2) + (esJefe ? 5 : 0));
        int vidaMaxima = 75 + (nivelSeguro * 22) + (esJefe ? 50 : 0);
        int suerte = Math.min(50, 8 + nivelSeguro + (esJefe ? 4 : 0));

        return new Villano(nombre, fuerza, velocidad, vidaMaxima, suerte, nivelSeguro, esJefe);
    }

    /**
     * Procesa la victoria sobre el villano del nivel actual:
     * suma puntaje, sube de nivel y comprueba ascenso de rango.
     * Devuelve true si el jugador subió de rango.
     */
    public boolean procesarVictoriaNivel(Partida partida, Villano villanoDerrotado) {
        int nivelSuperado = partida.getNivelActual();
        int bonoJefe = villanoDerrotado.isEsJefe() ? BONO_PUNTOS_JEFE : 0;
        int bonoVidaRestante = partida.getHeroe().getVidaActual();
        int puntosGanados = (nivelSuperado * PUNTOS_BASE_NIVEL) + bonoJefe + bonoVidaRestante;

        partida.registrarVictoriaEnemigo(puntosGanados);
        boolean ascendioRango = partida.getHeroe().subirNivel();
        partida.getHeroe().prepararParaSiguienteCombate();
        return ascendioRango;
    }

    /**
     * Aplica la mejora seleccionada por el jugador al pasar de nivel.
     */
    public String aplicarMejoraHeroe(Partida partida, int opcionMejora) throws DatosInvalidosException {
        return partida.getHeroe().aplicarMejora(opcionMejora);
    }

    /**
     * Guarda el estado de la partida en el archivo local.
     */
    public void guardarPartida(Partida partida) throws IOException {
        this.partidaRepository.guardarPartida(partida);
    }

    /**
     * Carga la última partida guardada.
     */
    public Partida cargarPartidaGuardada() throws IOException, DatosInvalidosException {
        return this.partidaRepository.cargarPartida();
    }

    public boolean existePartidaGuardada() {
        return this.partidaRepository.existePartidaGuardada();
    }

    /**
     * Finaliza la partida, guarda el récord local en el CSV y limpia la partida guardada si terminó.
     */
    public RegistroRecord finalizarYRegistrarRecord(Partida partida) throws IOException {
        partida.actualizarTiempoAcumulado();
        partida.setActiva(false);

        Superheroe heroe = partida.getHeroe();
        RegistroRecord record = new RegistroRecord(
                partida.getNombreJugador(),
                heroe.getNombre(),
                partida.getNivelActual(),
                heroe.getRango().getNombreVisible(),
                partida.getPuntaje(),
                partida.getTiempoAcumuladoSegundos(),
                LocalDateTime.now().format(FORMATO_FECHA)
        );

        this.recordRepository.guardarRecord(record);
        this.partidaRepository.eliminarPartidaGuardada();
        return record;
    }

    /**
     * Obtiene la lista ordenada de todos los récords locales.
     */
    public List<RegistroRecord> obtenerTopRecords() throws IOException {
        return this.recordRepository.obtenerTodosOrdenados();
    }

    /**
     * Busca récords locales por nombre de jugador.
     */
    public List<RegistroRecord> buscarRecordsPorJugador(String nombreJugador)
            throws IOException, DatosInvalidosException {
        if (nombreJugador == null || nombreJugador.trim().isEmpty()) {
            throw new DatosInvalidosException("Debes ingresar un nombre para realizar la búsqueda.");
        }
        return this.recordRepository.buscarPorJugador(nombreJugador);
    }

    /**
     * Construye un resumen detallado al finalizar una partida.
     */
    public String generarResumenPartida(Partida partida) {
        Superheroe h = partida.getHeroe();
        Rango siguiente = h.getRango().obtenerSiguienteRango();
        String textoSiguiente = (siguiente != null)
                ? siguiente.getNombreVisible() + " (Nivel " + siguiente.getNivelMinimo() + ")"
                : "Rango Máximo Alcanzado";

        StringBuilder sb = new StringBuilder();
        sb.append("========================================================\n");
        sb.append("               RESUMEN FINAL DE LA PARTIDA              \n");
        sb.append("========================================================\n");
        sb.append(" Jugador            : ").append(partida.getNombreJugador()).append("\n");
        sb.append(" Superhéroe         : ").append(h.getNombre()).append("\n");
        sb.append(" Nivel alcanzado    : ").append(partida.getNivelActual()).append("\n");
        sb.append(" Rango obtenido     : ").append(h.getRango().getNombreVisible()).append("\n");
        sb.append(" Próximo rango      : ").append(textoSiguiente).append("\n");
        sb.append(" Enemigos vencidos  : ").append(partida.getEnemigosDerrotados()).append("\n");
        sb.append(" Mejoras aplicadas  : ").append(h.getMejorasAplicadas()).append("\n");
        sb.append(" Tiempo de partida  : ").append(partida.obtenerTiempoFormateado()).append("\n");
        sb.append(" Puntaje total      : ").append(partida.getPuntaje()).append(" pts\n");
        sb.append("========================================================");
        return sb.toString();
    }

    public CombateService getCombateService() {
        return combateService;
    }
}

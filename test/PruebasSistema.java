import model.DatosInvalidosException;
import model.Habilidad;
import model.Partida;
import model.Rango;
import model.RegistroRecord;
import model.Superheroe;
import model.Villano;
import repository.PartidaRepository;
import repository.RecordRepository;
import service.CombateService;
import service.JuegoService;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Random;

/**
 * Suite de pruebas funcionales y unitarias en Java puro (sin dependencias externas)
 * que verifica los casos de prueba documentados en docs/04-pruebas.md.
 */
public class PruebasSistema {

    private static int pruebasAprobadas = 0;
    private static int pruebasFallidas = 0;

    public static void main(String[] args) {
        System.out.println("========================================================");
        System.out.println("   EJECUCIÓN DE PRUEBAS - SHADOWS OF JUSTICE (JAVA 21)  ");
        System.out.println("========================================================\n");

        String rutaPartidaTest = "data/test_partida.txt";
        String rutaRecordsTest = "data/test_records.csv";
        limpiarArchivo(rutaPartidaTest);
        limpiarArchivo(rutaRecordsTest);

        PartidaRepository partidaRepo = new PartidaRepository(rutaPartidaTest);
        RecordRepository recordRepo = new RecordRepository(rutaRecordsTest);
        CombateService combateService = new CombateService(new Random(42));
        JuegoService juegoService = new JuegoService(partidaRepo, recordRepo, combateService);

        ejecutarCP01FlujoPrincipal(juegoService, combateService);
        ejecutarCP02EntradaInvalida(juegoService);
        ejecutarCP03LimiteCuracionYRango(juegoService);
        ejecutarCP04OperacionNoPermitida(juegoService, combateService);
        ejecutarCP05BusquedaInexistente(juegoService);
        ejecutarCP06GuardadoYCargaYEscaladoJefe(juegoService);
        ejecutarCP07RecordsLocalesOrdenados(juegoService);
        ejecutarCP08HabilidadesYDefensaEsquivo(combateService);

        limpiarArchivo(rutaPartidaTest);
        limpiarArchivo(rutaRecordsTest);

        System.out.println("\n========================================================");
        System.out.printf("  RESUMEN DE PRUEBAS: %d APROBADAS | %d FALLIDAS%n", pruebasAprobadas, pruebasFallidas);
        System.out.println("========================================================");

        if (pruebasFallidas > 0) {
            System.exit(1);
        }
    }

    private static void ejecutarCP01FlujoPrincipal(JuegoService juegoService, CombateService combateService) {
        try {
            Partida partida = juegoService.iniciarNuevaPartida("Juan Jose", 0);
            Villano villano = juegoService.generarVillanoParaNivel(1);
            int vidaInicialVillano = villano.getVidaActual();

            String relato = combateService.ejecutarAccionHeroe(
                    partida.getHeroe(), villano, CombateService.ACCION_GOLPE_BASICO);
            boolean danoAplicadoOEsquivado = villano.getVidaActual() < vidaInicialVillano || relato.contains("ESQUIVARLO");

            villano.setVidaActual(0);
            juegoService.procesarVictoriaNivel(partida, villano);
            String mejora = juegoService.aplicarMejoraHeroe(partida, 2);

            verificar("CP-01", "Flujo principal: iniciar partida, combatir, subir nivel y aplicar mejora",
                    danoAplicadoOEsquivado && partida.getNivelActual() == 2 && partida.getPuntaje() > 0 && mejora.contains("+6 Fuerza"),
                    "Nivel actual=" + partida.getNivelActual() + ", Puntaje=" + partida.getPuntaje() + ", Mejora=" + mejora);
        } catch (Exception e) {
            fallar("CP-01", "Excepción inesperada: " + e.getMessage());
        }
    }

    private static void ejecutarCP02EntradaInvalida(JuegoService juegoService) {
        boolean rechazoNombreVacio = false;
        boolean rechazoHeroeInvalido = false;
        String mensajeCapturado = "";

        try {
            juegoService.iniciarNuevaPartida("   ", 0);
        } catch (DatosInvalidosException e) {
            rechazoNombreVacio = true;
            mensajeCapturado = e.getMessage();
        }

        try {
            juegoService.iniciarNuevaPartida("Cristian", 99);
        } catch (DatosInvalidosException e) {
            rechazoHeroeInvalido = true;
        }

        verificar("CP-02", "Entrada inválida: nombre vacío y código de héroe fuera de rango",
                rechazoNombreVacio && rechazoHeroeInvalido,
                "Excepción controlada correctamente -> " + mensajeCapturado);
    }

    private static void ejecutarCP03LimiteCuracionYRango(JuegoService juegoService) {
        try {
            Partida partida = juegoService.iniciarNuevaPartida("Juan Sebastian", 1);
            Superheroe heroe = partida.getHeroe();
            int maxVida = heroe.getVidaMaxima();
            heroe.setVidaActual(maxVida - 5);
            int curado = heroe.recuperarBasico(); // Intenta curar 15, solo debe curar 5 hasta el límite exacto
            int vidaTrasCuracion = heroe.getVidaActual();

            // Subir de nivel 1 -> 2 -> 3 (límite exacto para ascender a PLATA)
            boolean ascensoNivel2 = heroe.subirNivel();
            boolean ascensoNivel3 = heroe.subirNivel();

            verificar("CP-03", "Valor en límite permitido: tope vidaMaxima y ascenso exacto en nivel 3 a Plata",
                    curado == 5 && vidaTrasCuracion == maxVida
                            && !ascensoNivel2 && ascensoNivel3
                            && heroe.getRango() == Rango.PLATA
                            && heroe.getVidaMaxima() == maxVida + Rango.PLATA.getBonoVida(),
                    "HP recuperado en límite=" + curado + ", VidaMax tras Plata=" + heroe.getVidaMaxima()
                            + ", Rango en nivel 3=" + heroe.getRango().getNombreVisible());
        } catch (Exception e) {
            fallar("CP-03", "Excepción inesperada: " + e.getMessage());
        }
    }

    private static void ejecutarCP04OperacionNoPermitida(JuegoService juegoService, CombateService combateService) {
        boolean bloqueoSinUsos = false;
        boolean bloqueoSinArchivo = false;
        String msg = "";

        try {
            Partida partida = juegoService.iniciarNuevaPartida("Cristian", 2);
            Superheroe heroe = partida.getHeroe();
            heroe.setUsosAumentoFuerza(0);
            combateService.ejecutarHabilidadHeroe(heroe, Habilidad.AUMENTO_FUERZA);
        } catch (DatosInvalidosException e) {
            bloqueoSinUsos = true;
            msg = e.getMessage();
        }

        try {
            juegoService.cargarPartidaGuardada();
        } catch (DatosInvalidosException e) {
            bloqueoSinArchivo = true;
        } catch (IOException e) {
            bloqueoSinArchivo = false;
        }

        verificar("CP-04", "Operación no permitida: habilidad con 0 usos y cargar partida inexistente",
                bloqueoSinUsos && bloqueoSinArchivo,
                "Regla de negocio aplicada -> " + msg);
    }

    private static void ejecutarCP05BusquedaInexistente(JuegoService juegoService) {
        try {
            juegoService.inicializarDatosBase();
            List<RegistroRecord> resultados = juegoService.buscarRecordsPorJugador("JugadorFantasmaXYZ");
            verificar("CP-05", "Búsqueda de información inexistente en récords locales",
                    resultados.isEmpty(),
                    "Resultados encontrados=" + resultados.size() + " (lista vacía controlada)");
        } catch (Exception e) {
            fallar("CP-05", "Excepción inesperada: " + e.getMessage());
        }
    }

    private static void ejecutarCP06GuardadoYCargaYEscaladoJefe(JuegoService juegoService) {
        try {
            Partida partida = juegoService.iniciarNuevaPartida("Juan Jose", 3);
            partida.setNivelActual(5);
            partida.setPuntaje(1250);
            partida.setTiempoAcumuladoSegundos(185);
            partida.getHeroe().setNivel(5);
            partida.getHeroe().setRango(Rango.PLATA);
            juegoService.aplicarMejoraHeroe(partida, 1);

            juegoService.guardarPartida(partida);
            Partida cargada = juegoService.cargarPartidaGuardada();

            Villano nivel1 = juegoService.generarVillanoParaNivel(1);
            Villano jefeNivel5 = juegoService.generarVillanoParaNivel(5);

            boolean guardadoOk = cargada.getNombreJugador().equals("Juan Jose")
                    && cargada.getNivelActual() == 5
                    && cargada.getPuntaje() == 1250
                    && cargada.getTiempoAcumuladoSegundos() >= 185
                    && cargada.getHeroe().getRango() == Rango.PLATA;

            boolean escaladoOk = jefeNivel5.isEsJefe()
                    && jefeNivel5.getVidaMaxima() > nivel1.getVidaMaxima()
                    && jefeNivel5.getFuerza() > nivel1.getFuerza();

            verificar("CP-06", "Persistencia (guardar/cargar tiempo, nivel y rango) y escalado a Jefe Nivel 5",
                    guardadoOk && escaladoOk,
                    "Cargado Nv." + cargada.getNivelActual() + " (" + cargada.obtenerTiempoFormateado()
                            + "), Jefe Nv.5=" + jefeNivel5.getNombre() + " HP=" + jefeNivel5.getVidaMaxima());
        } catch (Exception e) {
            fallar("CP-06", "Excepción inesperada: " + e.getMessage());
        }
    }

    private static void ejecutarCP07RecordsLocalesOrdenados(JuegoService juegoService) {
        try {
            Partida p = juegoService.iniciarNuevaPartida("CampeonPrueba", 0);
            p.setNivelActual(10);
            p.setPuntaje(4500);
            p.setTiempoAcumuladoSegundos(420);
            p.getHeroe().setRango(Rango.PLATINO);

            juegoService.finalizarYRegistrarRecord(p);
            List<RegistroRecord> top = juegoService.obtenerTopRecords();

            verificar("CP-07", "Registro de récord local y ordenamiento descendente por puntaje",
                    !top.isEmpty() && top.get(0).getNombreJugador().equals("CampeonPrueba") && top.get(0).getPuntaje() == 4500,
                    "Top #1=" + top.get(0).getNombreJugador() + " con " + top.get(0).getPuntaje() + " pts");
        } catch (Exception e) {
            fallar("CP-07", "Excepción inesperada: " + e.getMessage());
        }
    }

    private static void ejecutarCP08HabilidadesYDefensaEsquivo(CombateService combateService) {
        try {
            Superheroe heroe = new Superheroe("Spiderman", 14, 45, 110, 20);
            int fuerzaBase = heroe.getFuerza();
            int suerteBase = heroe.getSuerte();

            combateService.ejecutarHabilidadHeroe(heroe, Habilidad.AUMENTO_FUERZA);
            combateService.ejecutarHabilidadHeroe(heroe, Habilidad.AUMENTO_SUERTE);
            boolean buffsActivos = (heroe.obtenerFuerzaEfectiva() == fuerzaBase * 2)
                    && (heroe.obtenerSuerteEfectiva() == suerteBase + Superheroe.BONO_SUERTE_HABILIDAD);

            heroe.activarDefensa();
            int danioRecibido = heroe.recibirDanio(40); // Debe reducirse a la mitad (20)

            int curado = heroe.usarHabilidadCuracion(); // Con 90/110 debe curar 20 hasta tope 110

            verificar("CP-08", "Habilidades tácticas (Fuerza x2, Suerte +30%, Curación) y Defensa 50%",
                    buffsActivos && danioRecibido == 20 && curado == 20 && heroe.getVidaActual() == 110,
                    "FuerzaEfectiva=" + heroe.obtenerFuerzaEfectiva()
                            + ", SuerteEfectiva=" + heroe.obtenerSuerteEfectiva()
                            + "%, DañoConDefensa=" + danioRecibido + ", Curado=" + curado);
        } catch (Exception e) {
            fallar("CP-08", "Excepción inesperada: " + e.getMessage());
        }
    }

    private static void verificar(String codigo, String nombre, boolean condicion, String detalle) {
        if (condicion) {
            pruebasAprobadas++;
            System.out.println("[APROBADO] " + codigo + " - " + nombre);
            System.out.println("           Detalle: " + detalle);
        } else {
            fallar(codigo, nombre + " | Detalle: " + detalle);
        }
    }

    private static void fallar(String codigo, String detalle) {
        pruebasFallidas++;
        System.out.println("[FALLIDO]  " + codigo + " - " + detalle);
    }

    private static void limpiarArchivo(String ruta) {
        File archivo = new File(ruta);
        if (archivo.exists()) {
            archivo.delete();
        }
    }
}

package view;

import model.DatosInvalidosException;
import model.Habilidad;
import model.Partida;
import model.Rango;
import model.RegistroRecord;
import model.Superheroe;
import model.Villano;
import service.CombateService;
import service.JuegoService;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

/**
 * Capa de presentación por consola.
 * Gestiona menús, lectura segura de entradas y visualización de estados,
 * delegando toda la lógica de negocio a JuegoService y CombateService.
 */
public class ConsolaView {

    private static final String LINEA_DOBLE = "========================================================";
    private static final String LINEA_SIMPLE = "--------------------------------------------------------";

    private final JuegoService juegoService;
    private final Scanner scanner;

    public ConsolaView(JuegoService juegoService) {
        this.juegoService = juegoService;
        this.scanner = new Scanner(System.in);
    }

    /**
     * Inicia el ciclo principal de menús de la aplicación.
     */
    public void iniciar() {
        mostrarBannerBienvenida();

        try {
            juegoService.inicializarDatosBase();
        } catch (IOException e) {
            System.out.println("[Aviso] No se pudieron inicializar los récords base: " + e.getMessage());
        }

        boolean ejecutando = true;
        while (ejecutando) {
            mostrarMenuPrincipal();
            int opcion = leerEnteroEnRango("Selecciona una opción (1-6): ", 1, 6);

            switch (opcion) {
                case 1:
                    iniciarNuevaPartidaFlujo();
                    break;
                case 2:
                    continuarPartidaFlujo();
                    break;
                case 3:
                    mostrarTablaRecordsFlujo();
                    break;
                case 4:
                    buscarRecordsFlujo();
                    break;
                case 5:
                    mostrarReglasYRangos();
                    break;
                case 6:
                    ejecutando = false;
                    System.out.println("\nGracias por jugar Shadows of Justice. ¡Hasta pronto!");
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        }
        scanner.close();
    }

    private void mostrarBannerBienvenida() {
        System.out.println("\n" + LINEA_DOBLE);
        System.out.println("             SHADOWS OF JUSTICE - EDICIÓN INFINITA      ");
        System.out.println("       Batalla de Superhéroes vs Villanos por Niveles   ");
        System.out.println(LINEA_DOBLE);
    }

    private void mostrarMenuPrincipal() {
        System.out.println("\n" + LINEA_SIMPLE);
        System.out.println("                      MENÚ PRINCIPAL                    ");
        System.out.println(LINEA_SIMPLE);
        System.out.println(" 1. Iniciar nueva partida (Niveles Infinitos)");
        System.out.println(" 2. Continuar partida guardada"
                + (juegoService.existePartidaGuardada() ? " [Disponible]" : " [Sin guardado]"));
        System.out.println(" 3. Ver Top de récords locales");
        System.out.println(" 4. Buscar récords por jugador");
        System.out.println(" 5. Ver guía de rangos y habilidades");
        System.out.println(" 6. Salir");
        System.out.println(LINEA_SIMPLE);
    }

    private void iniciarNuevaPartidaFlujo() {
        System.out.println("\n" + LINEA_SIMPLE);
        System.out.println("                 CONFIGURAR NUEVA PARTIDA               ");
        System.out.println(LINEA_SIMPLE);

        String nombreJugador = leerTextoNoVacio("Ingresa tu nombre de jugador (2-25 caracteres): ");
        List<Superheroe> catalogo = juegoService.obtenerCatalogoHeroes();

        System.out.println("\nElige tu Superhéroe:");
        for (int i = 0; i < catalogo.size(); i++) {
            Superheroe h = catalogo.get(i);
            System.out.printf(" %d. %-14s | HP: %3d | Fuerza: %2d | Vel: %2d | Suerte: %2d%%%n",
                    (i + 1), h.getNombre(), h.getVidaMaxima(), h.getFuerza(), h.getVelocidad(), h.getSuerte());
        }

        int seleccion = leerEnteroEnRango("Selecciona un héroe (1-" + catalogo.size() + "): ", 1, catalogo.size());

        try {
            Partida partida = juegoService.iniciarNuevaPartida(nombreJugador, seleccion - 1);
            System.out.println("\n¡Partida iniciada con " + partida.getHeroe().getNombre() + "! ¡Mucha suerte, "
                    + partida.getNombreJugador() + "!");
            ejecutarBucleNivelesInfinitos(partida);
        } catch (DatosInvalidosException e) {
            System.out.println("[Error de validación] " + e.getMessage());
        }
    }

    private void continuarPartidaFlujo() {
        try {
            Partida partida = juegoService.cargarPartidaGuardada();
            System.out.println("\n[Partida cargada con éxito]");
            System.out.println(" Jugador: " + partida.getNombreJugador()
                    + " | Héroe: " + partida.getHeroe().getNombre()
                    + " | Nivel: " + partida.getNivelActual()
                    + " | Rango: " + partida.getHeroe().getRango().getNombreVisible()
                    + " | Tiempo acumulado: " + partida.obtenerTiempoFormateado());
            ejecutarBucleNivelesInfinitos(partida);
        } catch (DatosInvalidosException e) {
            System.out.println("[Aviso] " + e.getMessage());
        } catch (IOException e) {
            System.out.println("[Error de lectura] No se pudo leer el archivo de partida: " + e.getMessage());
        }
    }

    /**
     * Bucle principal de niveles infinitos: genera un villano más fuerte en cada nivel,
     * resuelve el combate y ofrece mejoras al vencer.
     */
    private void ejecutarBucleNivelesInfinitos(Partida partida) {
        Superheroe heroe = partida.getHeroe();
        CombateService combateService = juegoService.getCombateService();
        boolean continuarJugando = true;

        while (continuarJugando && heroe.estaVivo()) {
            Villano villano = juegoService.generarVillanoParaNivel(partida.getNivelActual());

            System.out.println("\n" + LINEA_DOBLE);
            if (villano.isEsJefe()) {
                System.out.println("  ¡ALERTA DE JEFE! NIVEL " + partida.getNivelActual()
                        + " - APARECE " + villano.getNombre());
            } else {
                System.out.println("  NIVEL " + partida.getNivelActual()
                        + " - ENEMIGO ENCONTRADO: " + villano.getNombre());
            }
            System.out.println(LINEA_DOBLE);

            boolean pausadaORetirada = false;

            while (heroe.estaVivo() && villano.estaVivo() && !pausadaORetirada) {
                mostrarEstadoCombate(partida, heroe, villano);
                mostrarMenuAccionesCombate(heroe);

                int accion = leerEnteroEnRango("Elige tu acción (1-9): ", 1, 9);
                boolean turnoConsumido = false;

                try {
                    if (accion >= 1 && accion <= 6) {
                        String resultadoHeroe = combateService.ejecutarAccionHeroe(heroe, villano, accion);
                        System.out.println("\n>> " + resultadoHeroe);
                        turnoConsumido = true;
                    } else if (accion == 7) {
                        turnoConsumido = ejecutarSubmenuHabilidades(heroe, combateService);
                    } else if (accion == 8) {
                        guardarYPausar(partida);
                        pausadaORetirada = true;
                        continuarJugando = false;
                    } else if (accion == 9) {
                        System.out.println("\nDecidiste retirarte de la batalla actual.");
                        pausadaORetirada = true;
                        continuarJugando = false;
                        finalizarPartidaYMostrarResumen(partida);
                    }
                } catch (DatosInvalidosException e) {
                    System.out.println("\n[No permitido] " + e.getMessage());
                }

                // Si el turno del héroe se consumió y el villano sigue vivo, actúa el villano
                if (turnoConsumido && villano.estaVivo()) {
                    String resultadoVillano = combateService.ejecutarTurnoVillano(villano, heroe);
                    System.out.println(">> " + resultadoVillano);
                    combateService.finalizarTurno(heroe);
                }
            }

            if (pausadaORetirada) {
                return;
            }

            if (!heroe.estaVivo()) {
                System.out.println("\n" + LINEA_DOBLE);
                System.out.println("  " + heroe.getNombre() + " ha caído en el Nivel "
                        + partida.getNivelActual() + " ante " + villano.getNombre() + ".");
                System.out.println(LINEA_DOBLE);
                finalizarPartidaYMostrarResumen(partida);
                return;
            }

            // Victoria del nivel
            int nivelVencido = partida.getNivelActual();
            boolean ascendioRango = juegoService.procesarVictoriaNivel(partida, villano);

            System.out.println("\n" + LINEA_DOBLE);
            System.out.println("  ¡VICTORIA! Derrotaste a " + villano.getNombre()
                    + " (Nivel " + nivelVencido + " superado)");
            System.out.println("  Puntaje actual: " + partida.getPuntaje()
                    + " pts | Tiempo: " + partida.obtenerTiempoFormateado());
            if (ascendioRango) {
                Rango nuevo = heroe.getRango();
                System.out.println("  *** ¡ASCENSO DE RANGO! Nuevo rango: " + nuevo.getNombreVisible().toUpperCase() + " ***");
                System.out.printf("  Bonos automáticos de rango: +%d Fuerza, +%d Vida Máx, +%d%% Suerte y +1 uso a habilidades.%n",
                        nuevo.getBonoFuerza(), nuevo.getBonoVida(), nuevo.getBonoSuerte());
            }
            System.out.println(LINEA_DOBLE);

            elegirMejoraNivel(partida);

            // Preguntar si desea continuar al siguiente nivel infinito o guardar y pausar
            System.out.println("\n¿Qué deseas hacer antes de enfrentar el Nivel " + partida.getNivelActual() + "?");
            System.out.println(" 1. Avanzar al Nivel " + partida.getNivelActual());
            System.out.println(" 2. Guardar progreso y volver al menú principal");
            System.out.println(" 3. Terminar partida y guardar récord local");

            int decisionPostNivel = leerEnteroEnRango("Selecciona una opción (1-3): ", 1, 3);
            if (decisionPostNivel == 2) {
                guardarYPausar(partida);
                continuarJugando = false;
            } else if (decisionPostNivel == 3) {
                finalizarPartidaYMostrarResumen(partida);
                continuarJugando = false;
            }
        }
    }

    private void mostrarEstadoCombate(Partida partida, Superheroe heroe, Villano villano) {
        System.out.println("\n" + LINEA_SIMPLE);
        System.out.printf(" Nivel: %d | Rango: %s | Puntaje: %d | Tiempo: %s%n",
                partida.getNivelActual(),
                heroe.getRango().getNombreVisible(),
                partida.getPuntaje(),
                partida.obtenerTiempoFormateado());
        System.out.println(LINEA_SIMPLE);

        String buffFuerza = heroe.getTurnosFuerzaAumentada() > 0
                ? " [FUERZA x2: " + heroe.getTurnosFuerzaAumentada() + "t]" : "";
        String buffSuerte = heroe.getTurnosSuerteAumentada() > 0
                ? " [SUERTE +30%: " + heroe.getTurnosSuerteAumentada() + "t]" : "";

        System.out.printf(" HÉROE  : %s %s %d/%d HP%n",
                heroe.getNombre(), crearBarraVida(heroe.getVidaActual(), heroe.getVidaMaxima()),
                heroe.getVidaActual(), heroe.getVidaMaxima());
        System.out.printf("          Fuerza: %d | Vel: %d | Suerte: %d%%%s%s%n",
                heroe.obtenerFuerzaEfectiva(), heroe.getVelocidad(), heroe.obtenerSuerteEfectiva(),
                buffFuerza, buffSuerte);

        System.out.printf(" ENEMIGO: %s %s %d/%d HP%n",
                villano.getNombre(), crearBarraVida(villano.getVidaActual(), villano.getVidaMaxima()),
                villano.getVidaActual(), villano.getVidaMaxima());
        System.out.printf("          Tipo: %s | Fuerza: %d | Vel: %d%n",
                villano.obtenerTipo(), villano.getFuerza(), villano.getVelocidad());
        System.out.println(LINEA_SIMPLE);
    }

    private void mostrarMenuAccionesCombate(Superheroe heroe) {
        String estadoEspecial = (heroe.getEnfriamientoEspecial() == 0)
                ? "[LISTO]"
                : "[Enfriamiento: " + heroe.getEnfriamientoEspecial() + "t]";

        System.out.println(" Acciones de combate:");
        System.out.println("  1. Golpe básico");
        System.out.println("  2. Golpe potenciado (x2 daño, 75%+ precisión)");
        System.out.println("  3. Defender (reduce 50% próximo daño)");
        System.out.println("  4. Esquivar (aumenta probabilidad de evadir el próximo ataque)");
        System.out.println("  5. Ataque Especial " + estadoEspecial);
        System.out.println("  6. Curación básica (+15 HP)");
        System.out.printf("  7. Usar Habilidad (Curación:%d | Fuerza:%d | Suerte:%d)%n",
                heroe.getUsosCuracion(), heroe.getUsosAumentoFuerza(), heroe.getUsosAumentoSuerte());
        System.out.println("  8. Guardar y pausar partida");
        System.out.println("  9. Retirarse y registrar récord actual");
    }

    private boolean ejecutarSubmenuHabilidades(Superheroe heroe, CombateService combateService)
            throws DatosInvalidosException {
        System.out.println("\n" + LINEA_SIMPLE);
        System.out.println("                 HABILIDADES TÁCTICAS                   ");
        System.out.println(LINEA_SIMPLE);
        System.out.printf(" 1. %s (Usos: %d) - %s%n",
                Habilidad.CURACION.getNombre(), heroe.getUsosCuracion(), Habilidad.CURACION.getDescripcion());
        System.out.printf(" 2. %s (Usos: %d) - %s%n",
                Habilidad.AUMENTO_FUERZA.getNombre(), heroe.getUsosAumentoFuerza(), Habilidad.AUMENTO_FUERZA.getDescripcion());
        System.out.printf(" 3. %s (Usos: %d) - %s%n",
                Habilidad.AUMENTO_SUERTE.getNombre(), heroe.getUsosAumentoSuerte(), Habilidad.AUMENTO_SUERTE.getDescripcion());
        System.out.println(" 4. Volver al menú de combate");

        int op = leerEnteroEnRango("Selecciona una habilidad (1-4): ", 1, 4);
        if (op == 4) {
            return false;
        }

        Habilidad elegida;
        switch (op) {
            case 1:
                elegida = Habilidad.CURACION;
                break;
            case 2:
                elegida = Habilidad.AUMENTO_FUERZA;
                break;
            case 3:
                elegida = Habilidad.AUMENTO_SUERTE;
                break;
            default:
                return false;
        }

        String resultado = combateService.ejecutarHabilidadHeroe(heroe, elegida);
        System.out.println("\n>> " + resultado);
        return true;
    }

    private void elegirMejoraNivel(Partida partida) {
        System.out.println("\n¡Elige una mejora para preparar a " + partida.getHeroe().getNombre()
                + " hacia el Nivel " + partida.getNivelActual() + "!");
        System.out.println(" 1. +25 Vida Máxima (y cura +25 HP)");
        System.out.println(" 2. +6 Fuerza base");
        System.out.println(" 3. +8 Velocidad (mayor probabilidad de esquivar)");
        System.out.println(" 4. +8% Suerte (más golpes críticos y esquivo)");
        System.out.println(" 5. +1 uso en todas las habilidades (Curación, Fuerza y Suerte)");

        int opcion = leerEnteroEnRango("Selecciona tu mejora (1-5): ", 1, 5);
        try {
            String detalle = juegoService.aplicarMejoraHeroe(partida, opcion);
            System.out.println(">> Mejora aplicada: " + detalle);
        } catch (DatosInvalidosException e) {
            System.out.println("[Error] " + e.getMessage());
        }
    }

    private void guardarYPausar(Partida partida) {
        try {
            juegoService.guardarPartida(partida);
            System.out.println("\n[Guardado exitoso] Tu progreso, mejoras y tiempo ("
                    + partida.obtenerTiempoFormateado() + ") se guardaron localmente.");
        } catch (IOException e) {
            System.out.println("[Error al guardar] No se pudo escribir el archivo de partida: " + e.getMessage());
        }
    }

    private void finalizarPartidaYMostrarResumen(Partida partida) {
        try {
            RegistroRecord record = juegoService.finalizarYRegistrarRecord(partida);
            System.out.println("\n" + juegoService.generarResumenPartida(partida));
            System.out.println(">> Récord local guardado para " + record.getNombreJugador()
                    + " con " + record.getPuntaje() + " pts.");
        } catch (IOException e) {
            System.out.println("\n" + juegoService.generarResumenPartida(partida));
            System.out.println("[Error] No se pudo guardar el récord local: " + e.getMessage());
        }
    }

    private void mostrarTablaRecordsFlujo() {
        try {
            List<RegistroRecord> records = juegoService.obtenerTopRecords();
            System.out.println("\n" + LINEA_DOBLE);
            System.out.println("                TOP DE RÉCORDS LOCALES                  ");
            System.out.println(LINEA_DOBLE);
            imprimirListaRecords(records);
        } catch (IOException e) {
            System.out.println("[Error] No se pudieron leer los récords locales: " + e.getMessage());
        }
    }

    private void buscarRecordsFlujo() {
        String criterio = leerTextoNoVacio("\nIngresa el nombre del jugador a buscar: ");
        try {
            List<RegistroRecord> encontrados = juegoService.buscarRecordsPorJugador(criterio);
            System.out.println("\n" + LINEA_SIMPLE);
            System.out.println("  RESULTADOS DE BÚSQUEDA PARA: \"" + criterio + "\"");
            System.out.println(LINEA_SIMPLE);
            if (encontrados.isEmpty()) {
                System.out.println(" No se encontraron récords registrados para el jugador \"" + criterio + "\".");
            } else {
                imprimirListaRecords(encontrados);
            }
        } catch (DatosInvalidosException e) {
            System.out.println("[Validación] " + e.getMessage());
        } catch (IOException e) {
            System.out.println("[Error] No se pudo consultar el archivo de récords: " + e.getMessage());
        }
    }

    private void imprimirListaRecords(List<RegistroRecord> records) {
        if (records.isEmpty()) {
            System.out.println(" Aún no hay récords locales registrados.");
            return;
        }
        System.out.printf(" %-3s %-16s %-13s %-5s %-9s %-7s %-8s%n",
                "#", "Jugador", "Héroe", "Nv.", "Rango", "Puntos", "Tiempo");
        System.out.println(LINEA_SIMPLE);
        int posicion = 1;
        for (RegistroRecord r : records) {
            System.out.printf(" %-3d %-16s %-13s %-5d %-9s %-7d %-8s%n",
                    posicion++,
                    recortar(r.getNombreJugador(), 16),
                    recortar(r.getNombreHeroe(), 13),
                    r.getNivelAlcanzado(),
                    r.getRangoAlcanzado(),
                    r.getPuntaje(),
                    Partida.formatearSegundos(r.getTiempoSegundos()));
        }
        System.out.println(LINEA_DOBLE);
    }

    private void mostrarReglasYRangos() {
        System.out.println("\n" + LINEA_DOBLE);
        System.out.println("             GUÍA DE RANGOS Y HABILIDADES               ");
        System.out.println(LINEA_DOBLE);
        System.out.println(" Sistema de Rangos (bonos automáticos al ascender):");
        for (Rango r : Rango.values()) {
            System.out.printf("  - %-9s (Nivel %2d+): +%2d Fuerza | +%3d Vida | +%2d%% Suerte%n",
                    r.getNombreVisible(), r.getNivelMinimo(),
                    r.getBonoFuerza(), r.getBonoVida(), r.getBonoSuerte());
        }
        System.out.println("\n Habilidades Tácticas:");
        for (Habilidad h : Habilidad.values()) {
            System.out.println("  - " + h.getNombre() + ": " + h.getDescripcion());
        }
        System.out.println("\n Niveles Infinitos:");
        System.out.println("  - Cada nivel genera un villano más fuerte y veloz.");
        System.out.println("  - Cada 5 niveles aparece un [JEFE] con bonificación de puntaje.");
        System.out.println("  - Al vencer cada nivel puedes elegir una mejora permanente.");
        System.out.println(LINEA_DOBLE);
    }

    private String crearBarraVida(int actual, int maximo) {
        int bloquesTotales = 12;
        int llenos = (int) Math.round(((double) actual / Math.max(1, maximo)) * bloquesTotales);
        llenos = Math.max(0, Math.min(bloquesTotales, llenos));
        StringBuilder barra = new StringBuilder("[");
        for (int i = 0; i < bloquesTotales; i++) {
            barra.append(i < llenos ? "#" : "-");
        }
        barra.append("]");
        return barra.toString();
    }

    private String recortar(String texto, int max) {
        if (texto.length() <= max) {
            return texto;
        }
        return texto.substring(0, max - 2) + "..";
    }

    /**
     * Lee un número entero validando formato y rango permitido mediante try/catch.
     */
    private int leerEnteroEnRango(String mensaje, int minimo, int maximo) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine().trim();
            try {
                int valor = Integer.parseInt(entrada);
                if (valor < minimo || valor > maximo) {
                    System.out.println("[Entrada fuera de rango] Ingresa un número entre "
                            + minimo + " y " + maximo + ".");
                } else {
                    return valor;
                }
            } catch (NumberFormatException e) {
                System.out.println("[Formato inválido] Debes ingresar un número entero válido.");
            }
        }
    }

    /**
     * Lee una cadena de texto asegurando que no esté vacía.
     */
    private String leerTextoNoVacio(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine().trim();
            if (entrada.isEmpty()) {
                System.out.println("[Campo obligatorio] Este campo no puede quedar vacío.");
            } else {
                return entrada;
            }
        }
    }
}

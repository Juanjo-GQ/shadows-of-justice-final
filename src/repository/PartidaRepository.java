package repository;

import model.DatosInvalidosException;
import model.Partida;
import model.Rango;
import model.Superheroe;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Capa de persistencia encargada de guardar, cargar y eliminar
 * el progreso de una partida en un archivo de texto local.
 */
public class PartidaRepository {

    public static final String RUTA_POR_DEFECTO = "data/partida_guardada.txt";

    private final String rutaArchivo;

    public PartidaRepository() {
        this(RUTA_POR_DEFECTO);
    }

    public PartidaRepository(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }

    /**
     * Guarda el estado completo de la partida en disco en formato clave=valor.
     */
    public void guardarPartida(Partida partida) throws IOException {
        partida.actualizarTiempoAcumulado();
        partida.actualizarFechaGuardado();

        File archivo = new File(this.rutaArchivo);
        File carpetaPadre = archivo.getParentFile();
        if (carpetaPadre != null && !carpetaPadre.exists()) {
            carpetaPadre.mkdirs();
        }

        Superheroe h = partida.getHeroe();

        try (BufferedWriter escritor = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8))) {
            escribirPropiedad(escritor, "nombreJugador", partida.getNombreJugador());
            escribirPropiedad(escritor, "nivelActual", String.valueOf(partida.getNivelActual()));
            escribirPropiedad(escritor, "enemigosDerrotados", String.valueOf(partida.getEnemigosDerrotados()));
            escribirPropiedad(escritor, "puntaje", String.valueOf(partida.getPuntaje()));
            escribirPropiedad(escritor, "tiempoAcumuladoSegundos", String.valueOf(partida.getTiempoAcumuladoSegundos()));
            escribirPropiedad(escritor, "fechaGuardado", partida.getFechaGuardado());

            escribirPropiedad(escritor, "heroeNombre", h.getNombre());
            escribirPropiedad(escritor, "heroeFuerza", String.valueOf(h.getFuerza()));
            escribirPropiedad(escritor, "heroeVelocidad", String.valueOf(h.getVelocidad()));
            escribirPropiedad(escritor, "heroeVidaActual", String.valueOf(h.getVidaActual()));
            escribirPropiedad(escritor, "heroeVidaMaxima", String.valueOf(h.getVidaMaxima()));
            escribirPropiedad(escritor, "heroeSuerte", String.valueOf(h.getSuerte()));
            escribirPropiedad(escritor, "heroeNivel", String.valueOf(h.getNivel()));
            escribirPropiedad(escritor, "heroeRango", h.getRango().name());
            escribirPropiedad(escritor, "usosCuracion", String.valueOf(h.getUsosCuracion()));
            escribirPropiedad(escritor, "usosAumentoFuerza", String.valueOf(h.getUsosAumentoFuerza()));
            escribirPropiedad(escritor, "usosAumentoSuerte", String.valueOf(h.getUsosAumentoSuerte()));
            escribirPropiedad(escritor, "turnosFuerzaAumentada", String.valueOf(h.getTurnosFuerzaAumentada()));
            escribirPropiedad(escritor, "turnosSuerteAumentada", String.valueOf(h.getTurnosSuerteAumentada()));
            escribirPropiedad(escritor, "enfriamientoEspecial", String.valueOf(h.getEnfriamientoEspecial()));
            escribirPropiedad(escritor, "mejorasAplicadas", String.valueOf(h.getMejorasAplicadas()));
        }
    }

    /**
     * Carga la partida guardada desde el archivo local.
     */
    public Partida cargarPartida() throws IOException, DatosInvalidosException {
        File archivo = new File(this.rutaArchivo);
        if (!archivo.exists()) {
            throw new DatosInvalidosException("No existe ninguna partida guardada para cargar.");
        }

        Map<String, String> datos = new HashMap<>();
        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                int separador = linea.indexOf('=');
                if (separador > 0) {
                    String clave = linea.substring(0, separador).trim();
                    String valor = linea.substring(separador + 1).trim();
                    datos.put(clave, valor);
                }
            }
        }

        try {
            String nombreJugador = obtenerObligatorio(datos, "nombreJugador");
            String heroeNombre = obtenerObligatorio(datos, "heroeNombre");
            int fuerza = Integer.parseInt(obtenerObligatorio(datos, "heroeFuerza"));
            int velocidad = Integer.parseInt(obtenerObligatorio(datos, "heroeVelocidad"));
            int vidaMaxima = Integer.parseInt(obtenerObligatorio(datos, "heroeVidaMaxima"));
            int vidaActual = Integer.parseInt(obtenerObligatorio(datos, "heroeVidaActual"));
            int suerte = Integer.parseInt(obtenerObligatorio(datos, "heroeSuerte"));

            Superheroe heroe = new Superheroe(heroeNombre, fuerza, velocidad, vidaMaxima, suerte);
            heroe.setVidaActual(vidaActual);
            heroe.setNivel(Integer.parseInt(obtenerObligatorio(datos, "heroeNivel")));
            heroe.setRango(Rango.desdeTexto(obtenerObligatorio(datos, "heroeRango")));
            heroe.setUsosCuracion(Integer.parseInt(obtenerObligatorio(datos, "usosCuracion")));
            heroe.setUsosAumentoFuerza(Integer.parseInt(obtenerObligatorio(datos, "usosAumentoFuerza")));
            heroe.setUsosAumentoSuerte(Integer.parseInt(obtenerObligatorio(datos, "usosAumentoSuerte")));
            heroe.setTurnosFuerzaAumentada(Integer.parseInt(datos.getOrDefault("turnosFuerzaAumentada", "0")));
            heroe.setTurnosSuerteAumentada(Integer.parseInt(datos.getOrDefault("turnosSuerteAumentada", "0")));
            heroe.setEnfriamientoEspecial(Integer.parseInt(datos.getOrDefault("enfriamientoEspecial", "0")));
            heroe.setMejorasAplicadas(Integer.parseInt(datos.getOrDefault("mejorasAplicadas", "0")));

            Partida partida = new Partida(nombreJugador, heroe);
            partida.setNivelActual(Integer.parseInt(obtenerObligatorio(datos, "nivelActual")));
            partida.setEnemigosDerrotados(Integer.parseInt(obtenerObligatorio(datos, "enemigosDerrotados")));
            partida.setPuntaje(Integer.parseInt(obtenerObligatorio(datos, "puntaje")));
            partida.setTiempoAcumuladoSegundos(Long.parseLong(obtenerObligatorio(datos, "tiempoAcumuladoSegundos")));
            partida.setFechaGuardado(datos.getOrDefault("fechaGuardado", "Desconocida"));
            partida.iniciarCronometro();

            return partida;
        } catch (NumberFormatException e) {
            throw new DatosInvalidosException("El archivo de partida guardada está corrupto o incompleto.");
        }
    }

    public boolean existePartidaGuardada() {
        File archivo = new File(this.rutaArchivo);
        return archivo.exists() && archivo.length() > 0;
    }

    public boolean eliminarPartidaGuardada() {
        File archivo = new File(this.rutaArchivo);
        return archivo.exists() && archivo.delete();
    }

    private void escribirPropiedad(BufferedWriter escritor, String clave, String valor) throws IOException {
        escritor.write(clave + "=" + valor);
        escritor.newLine();
    }

    private String obtenerObligatorio(Map<String, String> datos, String clave) throws DatosInvalidosException {
        String valor = datos.get(clave);
        if (valor == null || valor.isEmpty()) {
            throw new DatosInvalidosException("Falta el campo obligatorio '" + clave + "' en la partida guardada.");
        }
        return valor;
    }
}

package repository;

import model.DatosInvalidosException;
import model.RegistroRecord;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Capa de persistencia encargada de gestionar la tabla local de récords en CSV.
 */
public class RecordRepository {

    public static final String RUTA_POR_DEFECTO = "data/records.csv";
    private static final String ENCABEZADO_CSV = "jugador;heroe;nivel;rango;puntaje;tiempoSegundos;fecha";

    private final String rutaArchivo;

    public RecordRepository() {
        this(RUTA_POR_DEFECTO);
    }

    public RecordRepository(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }

    /**
     * Crea un archivo con datos de prueba iniciales si todavía no existe en disco.
     */
    public void inicializarDatosDePruebaSiNoExiste() throws IOException {
        File archivo = new File(this.rutaArchivo);
        if (archivo.exists() && archivo.length() > 0) {
            return;
        }
        crearArchivoConEncabezado(archivo);
        guardarRecord(new RegistroRecord("Juan Jose", "Spiderman", 6, "Oro", 1480, 315, "2026-12-06 18:20"));
        guardarRecord(new RegistroRecord("Juan Sebastian", "Thor", 4, "Plata", 920, 210, "2026-12-07 15:45"));
        guardarRecord(new RegistroRecord("Cristian Samuel", "Iron Man", 3, "Plata", 640, 165, "2026-12-08 11:10"));
    }

    /**
     * Agrega un nuevo récord local al archivo CSV.
     */
    public void guardarRecord(RegistroRecord record) throws IOException {
        File archivo = new File(this.rutaArchivo);
        if (!archivo.exists() || archivo.length() == 0) {
            crearArchivoConEncabezado(archivo);
        }

        try (BufferedWriter escritor = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(archivo, true), StandardCharsets.UTF_8))) {
            escritor.write(record.aLineaCsv());
            escritor.newLine();
        }
    }

    /**
     * Lee todos los récords almacenados y los devuelve ordenados de mayor a menor puntaje.
     */
    public List<RegistroRecord> obtenerTodosOrdenados() throws IOException {
        List<RegistroRecord> records = new ArrayList<>();
        File archivo = new File(this.rutaArchivo);
        if (!archivo.exists()) {
            return records;
        }

        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8))) {
            String linea;
            boolean primeraLinea = true;
            while ((linea = lector.readLine()) != null) {
                if (primeraLinea && linea.startsWith("jugador;")) {
                    primeraLinea = false;
                    continue;
                }
                primeraLinea = false;
                if (linea.trim().isEmpty()) {
                    continue;
                }
                try {
                    records.add(RegistroRecord.desdeLineaCsv(linea));
                } catch (DatosInvalidosException ignored) {
                    // Se omiten líneas corruptas para no interrumpir la lectura de los demás récords
                }
            }
        }

        Collections.sort(records);
        return records;
    }

    /**
     * Busca récords cuyo nombre de jugador coincida total o parcialmente (sin distinguir mayúsculas).
     */
    public List<RegistroRecord> buscarPorJugador(String nombreJugador) throws IOException {
        List<RegistroRecord> todos = obtenerTodosOrdenados();
        List<RegistroRecord> encontrados = new ArrayList<>();
        String criterio = nombreJugador.trim().toLowerCase();

        for (RegistroRecord record : todos) {
            if (record.getNombreJugador().toLowerCase().contains(criterio)) {
                encontrados.add(record);
            }
        }
        return encontrados;
    }

    /**
     * Elimina el archivo de récords (útil para reinicio o pruebas).
     */
    public boolean eliminarTodosLosRecords() {
        File archivo = new File(this.rutaArchivo);
        return archivo.exists() && archivo.delete();
    }

    private void crearArchivoConEncabezado(File archivo) throws IOException {
        File carpetaPadre = archivo.getParentFile();
        if (carpetaPadre != null && !carpetaPadre.exists()) {
            carpetaPadre.mkdirs();
        }
        try (BufferedWriter escritor = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8))) {
            escritor.write(ENCABEZADO_CSV);
            escritor.newLine();
        }
    }
}

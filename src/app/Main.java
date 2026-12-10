package app;

import repository.PartidaRepository;
import repository.RecordRepository;
import service.CombateService;
import service.JuegoService;
import view.ConsolaView;

/**
 * Punto de entrada de la aplicación Shadows of Justice.
 * Únicamente instancia y conecta las capas de la arquitectura multicapa.
 */
public class Main {

    public static void main(String[] args) {
        PartidaRepository partidaRepository = new PartidaRepository();
        RecordRepository recordRepository = new RecordRepository();
        CombateService combateService = new CombateService();
        JuegoService juegoService = new JuegoService(partidaRepository, recordRepository, combateService);
        ConsolaView consolaView = new ConsolaView(juegoService);

        consolaView.iniciar();
    }
}

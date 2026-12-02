package cl.rinconsur.backend.visitante;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;

/** Carga datos ficticios solo si la tabla está vacía (RNF06: solo datos sintéticos). */
@Component
public class DatosSinteticos implements CommandLineRunner {

    private static final String[] ACCESOS = {
            "Acceso 1 (Puerta Norte Mall)", "Acceso 2 (Conexión Hogar)",
            "Acceso 3 (Plaza Central)", "Acceso 4 (Estacionamiento -1)"
    };
    private static final String[] SEXOS = {"Hombre", "Mujer", "Otro"};
    private static final String[] RANGOS = {"Adolescente", "Joven", "Adulto", "Tercera Edad"};

    private final VisitanteRepository repository;

    public DatosSinteticos(VisitanteRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) return;
        Random rnd = new Random(42);   // semilla fija: mismos datos en cada instalación
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        for (int dia = 3; dia >= 0; dia--) {
            String fecha = LocalDate.now().minusDays(dia).format(fmt);
            for (int i = 0; i < 12; i++) {
                boolean manana = i < 6;
                int minuto = (manana ? 8 * 60 + 40 : 15 * 60 + 40) + i % 6 * 55;
                repository.save(new Visitante(
                        ACCESOS[rnd.nextInt(ACCESOS.length)],
                        manana ? "Turno Mañana (08:30 - 15:30)" : "Turno Tarde (15:30 - 21:30)",
                        rnd.nextDouble() < 0.35,
                        SEXOS[rnd.nextDouble() < 0.08 ? 2 : rnd.nextInt(2)],
                        RANGOS[rnd.nextInt(RANGOS.length)],
                        fecha,
                        String.format("%02d:%02d", minuto / 60, minuto % 60)));
            }
        }
    }
}

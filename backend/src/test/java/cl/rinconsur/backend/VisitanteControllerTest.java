package cl.rinconsur.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Prueba de humo del CRUD contra una base H2 en memoria, aislada de la base en archivo. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:test;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class VisitanteControllerTest {

    @Autowired MockMvc mvc;

    private static final String VALIDO = """
            {"acceso":"Acceso 1 (Puerta Norte Mall)","turno":"Turno Mañana (08:30 - 15:30)","compro":true,
             "sexo":"Mujer","rangoEtario":"Joven","fecha":"01-12-2026","hora":"10:15"}""";

    @Test
    void crearDevuelve201ConId() throws Exception {
        mvc.perform(post("/api/visitantes").contentType(MediaType.APPLICATION_JSON).content(VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.compro").value(true));
    }

    @Test
    void sexoInvalidoDevuelve400() throws Exception {
        mvc.perform(post("/api/visitantes").contentType(MediaType.APPLICATION_JSON)
                        .content(VALIDO.replace("Mujer", "Desconocido")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.sexo").exists());
    }

    @Test
    void idInexistenteDevuelve404() throws Exception {
        mvc.perform(get("/api/visitantes/999999")).andExpect(status().isNotFound());
    }
}

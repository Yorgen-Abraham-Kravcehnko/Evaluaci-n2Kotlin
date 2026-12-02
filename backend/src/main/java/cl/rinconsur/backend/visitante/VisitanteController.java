package cl.rinconsur.backend.visitante;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints REST del microservicio de visitantes.
 *   GET    /api/visitantes?fecha=dd-MM-yyyy&acceso=...   listar (filtros opcionales)
 *   GET    /api/visitantes/{id}                          obtener uno
 *   POST   /api/visitantes                               crear      -> 201
 *   PUT    /api/visitantes/{id}                          actualizar
 *   DELETE /api/visitantes/{id}                          eliminar   -> 204
 */
@RestController
@RequestMapping("/api/visitantes")
public class VisitanteController {

    private final VisitanteService service;

    public VisitanteController(VisitanteService service) {
        this.service = service;
    }

    @GetMapping
    public List<VisitanteResponse> listar(@RequestParam(required = false) String fecha,
                                          @RequestParam(required = false) String acceso) {
        return service.listar(fecha, acceso);
    }

    @GetMapping("/{id}")
    public VisitanteResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VisitanteResponse crear(@Valid @RequestBody VisitanteRequest request) {
        return service.crear(request);
    }

    @PutMapping("/{id}")
    public VisitanteResponse actualizar(@PathVariable Long id, @Valid @RequestBody VisitanteRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}

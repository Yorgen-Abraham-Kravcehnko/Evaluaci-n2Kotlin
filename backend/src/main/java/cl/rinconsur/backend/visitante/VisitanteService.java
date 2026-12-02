package cl.rinconsur.backend.visitante;

import cl.rinconsur.backend.common.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Lógica del microservicio: el controlador solo traduce HTTP, aquí viven las reglas. */
@Service
public class VisitanteService {

    private final VisitanteRepository repository;

    public VisitanteService(VisitanteRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<VisitanteResponse> listar(String fecha, String acceso) {
        List<Visitante> lista;
        if (fecha != null && acceso != null) {
            lista = repository.findByFechaAndAccesoOrderByIdDesc(fecha, acceso);
        } else if (fecha != null) {
            lista = repository.findByFechaOrderByIdDesc(fecha);
        } else {
            lista = repository.findAllByOrderByIdDesc();
        }
        return lista.stream().map(VisitanteResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public VisitanteResponse obtener(Long id) {
        return VisitanteResponse.de(buscar(id));
    }

    @Transactional
    public VisitanteResponse crear(VisitanteRequest r) {
        Visitante v = new Visitante(r.acceso(), r.turno(), r.compro(), r.sexo(),
                r.rangoEtario(), r.fecha(), r.hora());
        return VisitanteResponse.de(repository.save(v));
    }

    @Transactional
    public VisitanteResponse actualizar(Long id, VisitanteRequest r) {
        Visitante v = buscar(id);
        v.setAcceso(r.acceso());
        v.setTurno(r.turno());
        v.setCompro(r.compro());
        v.setSexo(r.sexo());
        v.setRangoEtario(r.rangoEtario());
        v.setFecha(r.fecha());
        v.setHora(r.hora());
        return VisitanteResponse.de(v);   // la transacción guarda el cambio
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }

    private Visitante buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Visitante " + id + " no existe"));
    }
}

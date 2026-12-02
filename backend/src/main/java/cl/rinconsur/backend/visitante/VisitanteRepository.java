package cl.rinconsur.backend.visitante;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VisitanteRepository extends JpaRepository<Visitante, Long> {

    List<Visitante> findAllByOrderByIdDesc();

    List<Visitante> findByFechaOrderByIdDesc(String fecha);

    List<Visitante> findByFechaAndAccesoOrderByIdDesc(String fecha, String acceso);
}

package cl.rinconsur.backend.visitante;

/** Lo que el backend devuelve; mismos nombres de campo que el DTO de Retrofit en la app. */
public record VisitanteResponse(
        Long id, String acceso, String turno, boolean compro,
        String sexo, String rangoEtario, String fecha, String hora
) {
    static VisitanteResponse de(Visitante v) {
        return new VisitanteResponse(v.getId(), v.getAcceso(), v.getTurno(), v.isCompro(),
                v.getSexo(), v.getRangoEtario(), v.getFecha(), v.getHora());
    }
}

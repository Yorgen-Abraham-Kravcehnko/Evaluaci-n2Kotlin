package cl.rinconsur.backend.visitante;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** Cuerpo de POST y PUT. Las validaciones replican las opciones fijas del formulario de la app. */
public record VisitanteRequest(
        @NotBlank String acceso,
        @NotBlank @Pattern(regexp = "Turno Mañana \\(08:30 - 15:30\\)|Turno Tarde \\(15:30 - 21:30\\)",
                message = "turno no válido") String turno,
        @NotNull Boolean compro,
        @NotBlank @Pattern(regexp = "Hombre|Mujer|Otro",
                message = "debe ser Hombre, Mujer u Otro") String sexo,
        @NotBlank @Pattern(regexp = "Adolescente|Joven|Adulto|Tercera Edad",
                message = "rango etario no válido") String rangoEtario,
        @NotBlank @Pattern(regexp = "\\d{2}-\\d{2}-\\d{4}", message = "formato dd-MM-yyyy") String fecha,
        @NotBlank @Pattern(regexp = "\\d{2}:\\d{2}", message = "formato HH:mm") String hora
) { }

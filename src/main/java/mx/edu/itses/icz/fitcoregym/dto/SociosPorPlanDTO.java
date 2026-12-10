package mx.edu.itses.icz.fitcoregym.dto;

public record SociosPorPlanDTO(
        String nombrePlan,
        long cantidadSocios,
        double ingresosActuales,
        double porcentaje
) {
}
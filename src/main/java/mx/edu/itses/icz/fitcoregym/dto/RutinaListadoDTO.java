package mx.edu.itses.icz.fitcoregym.dto;

public record RutinaListadoDTO(
        String id,
        String socioId,
        String matriculaSocio,
        String nombreSocio,
        String nombre,
        String nivelDificultad,
        String objetivo,
        int totalEjercicios
) {
}
package mx.edu.itses.icz.fitcoregym.dto;

import mx.edu.itses.icz.fitcoregym.model.Rutina;

import java.util.List;

public record RutinaCatalogoDTO(
        String id,
        String socioId,
        String nombre,
        String nivelDificultad,
        String objetivo,
        List<Rutina.Ejercicio> ejercicios
) {
}
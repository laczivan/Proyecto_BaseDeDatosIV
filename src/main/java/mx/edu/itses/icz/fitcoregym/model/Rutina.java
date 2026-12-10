package mx.edu.itses.icz.fitcoregym.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.index.TextIndexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.TextScore;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "rutinas", language = "spanish")
public class Rutina {

    @Id
    private String id;

    @Indexed
    private String socioId;

    @TextIndexed(weight = 3)
    private String nombre;

    private String nivelDificultad;

    @TextIndexed(weight = 2)
    private String objetivo;

    @Builder.Default
    private List<Ejercicio> ejercicios = new ArrayList<>();

    private Boolean activa;
    private LocalDateTime fechaEliminacion;

    @TextScore
    private Float score;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Ejercicio {

        @TextIndexed(weight = 1)
        private String nombre;

        private String grupoMuscular;
        private Integer series;
        private String repeticiones;
        private Integer descansoSegundos;
    }
}
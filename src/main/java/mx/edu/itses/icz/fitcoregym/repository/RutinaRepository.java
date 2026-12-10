package mx.edu.itses.icz.fitcoregym.repository;

import mx.edu.itses.icz.fitcoregym.dto.RutinaCatalogoDTO;
import mx.edu.itses.icz.fitcoregym.model.Rutina;
import org.springframework.data.mongodb.core.query.TextCriteria;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface RutinaRepository extends MongoRepository<Rutina, String> {

    List<Rutina> findByActivaTrue();

    List<Rutina> findBySocioIdAndActivaTrue(String socioId);

    // Proyección directa en MongoDB de todas las rutinas activas
    @Query(
            value = "{ 'activa': true }",
            fields = "{ 'socioId': 1, 'nombre': 1, 'nivelDificultad': 1, 'objetivo': 1, 'ejercicios': 1 }"
    )
    List<RutinaCatalogoDTO> findCatalogoRutinasActivas();

    // Filtro por nivel de dificultad sin texto
    @Query(
            value = "{ 'activa': true, 'nivelDificultad': ?0 }",
            fields = "{ 'socioId': 1, 'nombre': 1, 'nivelDificultad': 1, 'objetivo': 1, 'ejercicios': 1 }"
    )
    List<RutinaCatalogoDTO> findCatalogoPorNivel(String nivelDificultad);

    // Búsqueda Full-Text ($text) ordenada por relevancia (@TextScore)
    List<Rutina> findByActivaTrueOrderByScoreDesc(TextCriteria criteria);

    // Búsqueda Full-Text ($text) combinada con nivel de dificultad
    List<Rutina> findByActivaTrueAndNivelDificultadOrderByScoreDesc(String nivelDificultad, TextCriteria criteria);
}
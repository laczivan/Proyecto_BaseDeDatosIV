package mx.edu.itses.icz.fitcoregym.repository;

import mx.edu.itses.icz.fitcoregym.dto.RutinaCatalogoDTO;
import mx.edu.itses.icz.fitcoregym.model.Rutina;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface RutinaRepository extends MongoRepository<Rutina, String> {

    List<Rutina> findByActivaTrue();

    List<Rutina> findBySocioIdAndActivaTrue(String socioId);

    // Proyección directa en MongoDB de rutinas activas
    @Query(
            value = "{ 'activa': true }",
            fields = "{ 'socioId': 1, 'nombre': 1, 'nivelDificultad': 1, 'objetivo': 1, 'ejercicios': 1 }"
    )
    List<RutinaCatalogoDTO> findCatalogoRutinasActivas();
}
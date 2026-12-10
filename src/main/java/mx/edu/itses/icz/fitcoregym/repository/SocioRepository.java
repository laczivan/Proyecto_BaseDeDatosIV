package mx.edu.itses.icz.fitcoregym.repository;

import mx.edu.itses.icz.fitcoregym.dto.SocioCatalogoDTO;
import mx.edu.itses.icz.fitcoregym.model.Socio;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface SocioRepository extends MongoRepository<Socio, String> {

    List<Socio> findByActivoTrue();

    // Proyección paginada general de socios activos
    @Query(
            value = "{ 'activo': true }",
            fields = "{ 'matricula': 1, 'nombre': 1, 'correo': 1, 'telefono': 1, 'membresiaActual': 1 }"
    )
    Page<SocioCatalogoDTO> findCatalogoSociosActivos(Pageable pageable);

    // Búsqueda por texto (matrícula, nombre o correo) sin filtro de fecha
    @Query(
            value = "{ 'activo': true, '$or': [ { 'matricula': { '$regex': ?0, '$options': 'i' } }, { 'nombre': { '$regex': ?0, '$options': 'i' } }, { 'correo': { '$regex': ?0, '$options': 'i' } } ] }",
            fields = "{ 'matricula': 1, 'nombre': 1, 'correo': 1, 'telefono': 1, 'membresiaActual': 1 }"
    )
    Page<SocioCatalogoDTO> buscarPorTexto(String regex, Pageable pageable);

    // Búsqueda por texto + Vigentes (vencimiento posterior a hoy + 7 días)
    @Query(
            value = "{ 'activo': true, 'membresiaActual.fechaVencimiento': { '$gt': ?1 }, '$or': [ { 'matricula': { '$regex': ?0, '$options': 'i' } }, { 'nombre': { '$regex': ?0, '$options': 'i' } }, { 'correo': { '$regex': ?0, '$options': 'i' } } ] }",
            fields = "{ 'matricula': 1, 'nombre': 1, 'correo': 1, 'telefono': 1, 'membresiaActual': 1 }"
    )
    Page<SocioCatalogoDTO> buscarPorTextoYVigentes(String regex, LocalDateTime limiteVigencia, Pageable pageable);

    // Búsqueda por texto + Próximos a vencer (entre hoy y hoy + 7 días)
    @Query(
            value = "{ 'activo': true, 'membresiaActual.fechaVencimiento': { '$gte': ?1, '$lte': ?2 }, '$or': [ { 'matricula': { '$regex': ?0, '$options': 'i' } }, { 'nombre': { '$regex': ?0, '$options': 'i' } }, { 'correo': { '$regex': ?0, '$options': 'i' } } ] }",
            fields = "{ 'matricula': 1, 'nombre': 1, 'correo': 1, 'telefono': 1, 'membresiaActual': 1 }"
    )
    Page<SocioCatalogoDTO> buscarPorTextoYProximosAVencer(String regex, LocalDateTime inicio, LocalDateTime fin, Pageable pageable);

    // Búsqueda por texto + Vencidos (vencimiento anterior a hoy)
    @Query(
            value = "{ 'activo': true, 'membresiaActual.fechaVencimiento': { '$lt': ?1 }, '$or': [ { 'matricula': { '$regex': ?0, '$options': 'i' } }, { 'nombre': { '$regex': ?0, '$options': 'i' } }, { 'correo': { '$regex': ?0, '$options': 'i' } } ] }",
            fields = "{ 'matricula': 1, 'nombre': 1, 'correo': 1, 'telefono': 1, 'membresiaActual': 1 }"
    )
    Page<SocioCatalogoDTO> buscarPorTextoYVencidos(String regex, LocalDateTime ahora, Pageable pageable);

    boolean existsByMatriculaIgnoreCaseAndActivoTrue(String matricula);

    boolean existsByMatriculaIgnoreCaseAndIdNotAndActivoTrue(String matricula, String id);
}
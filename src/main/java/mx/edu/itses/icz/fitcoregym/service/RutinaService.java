package mx.edu.itses.icz.fitcoregym.service;

import lombok.RequiredArgsConstructor;
import mx.edu.itses.icz.fitcoregym.dto.RutinaCatalogoDTO;
import mx.edu.itses.icz.fitcoregym.dto.RutinaListadoDTO;
import mx.edu.itses.icz.fitcoregym.model.Rutina;
import mx.edu.itses.icz.fitcoregym.model.Socio;
import mx.edu.itses.icz.fitcoregym.repository.RutinaRepository;
import mx.edu.itses.icz.fitcoregym.repository.SocioRepository;
import org.springframework.data.mongodb.core.query.TextCriteria;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RutinaService {

    private final RutinaRepository rutinaRepository;
    private final SocioRepository socioRepository;

    public List<Rutina> obtenerRutinasActivas() {
        return rutinaRepository.findByActivaTrue();
    }

    public List<RutinaListadoDTO> obtenerCatalogoRutinasActivas() {
        return mapearProyeccionesAListado(rutinaRepository.findCatalogoRutinasActivas());
    }

    public List<RutinaListadoDTO> buscarCatalogoRutinas(String textoBusqueda, String nivelDificultad) {
        boolean tieneTexto = textoBusqueda != null && !textoBusqueda.isBlank();
        boolean tieneNivel = nivelDificultad != null && !nivelDificultad.isBlank()
                && !"TODOS".equalsIgnoreCase(nivelDificultad.trim());

        if (!tieneTexto && !tieneNivel) {
            return obtenerCatalogoRutinasActivas();
        }

        if (!tieneTexto) {
            return mapearProyeccionesAListado(rutinaRepository.findCatalogoPorNivel(nivelDificultad.trim()));
        }

        // Búsqueda Full-Text sobre el índice ponderado (nombre, objetivo y ejercicios.nombre)
        TextCriteria criteria = TextCriteria.forLanguage("spanish")
                .matching(textoBusqueda.trim());

        List<Rutina> encontradas = tieneNivel
                ? rutinaRepository.findByActivaTrueAndNivelDificultadOrderByScoreDesc(nivelDificultad.trim(), criteria)
                : rutinaRepository.findByActivaTrueOrderByScoreDesc(criteria);

        return mapearEntidadesAListado(encontradas);
    }

    private List<RutinaListadoDTO> mapearProyeccionesAListado(List<RutinaCatalogoDTO> proyectadas) {
        if (proyectadas.isEmpty()) {
            return List.of();
        }

        Map<String, Socio> mapaSocios = obtenerMapaSocios(
                proyectadas.stream().map(RutinaCatalogoDTO::socioId).collect(Collectors.toSet())
        );

        return proyectadas.stream().map(r -> construirItemListado(
                r.id(), r.socioId(), r.nombre(), r.nivelDificultad(), r.objetivo(), r.ejercicios(), mapaSocios
        )).toList();
    }

    private List<RutinaListadoDTO> mapearEntidadesAListado(List<Rutina> rutinas) {
        if (rutinas.isEmpty()) {
            return List.of();
        }

        Map<String, Socio> mapaSocios = obtenerMapaSocios(
                rutinas.stream().map(Rutina::getSocioId).collect(Collectors.toSet())
        );

        return rutinas.stream().map(r -> construirItemListado(
                r.getId(), r.getSocioId(), r.getNombre(), r.getNivelDificultad(), r.getObjetivo(), r.getEjercicios(), mapaSocios
        )).toList();
    }

    private Map<String, Socio> obtenerMapaSocios(Set<String> socioIds) {
        Set<String> idsValidos = socioIds.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (idsValidos.isEmpty()) {
            return Map.of();
        }

        return socioRepository.findAllById(idsValidos).stream()
                .collect(Collectors.toMap(Socio::getId, Function.identity()));
    }

    private RutinaListadoDTO construirItemListado(
            String id,
            String socioId,
            String nombre,
            String nivelDificultad,
            String objetivo,
            List<Rutina.Ejercicio> ejercicios,
            Map<String, Socio> mapaSocios
    ) {
        Socio socio = mapaSocios.get(socioId);
        String matricula = (socio != null && socio.getMatricula() != null) ? socio.getMatricula() : "S/M";
        String nombreSocio = (socio != null && socio.getNombre() != null) ? socio.getNombre() : "Socio no disponible";
        int totalEjercicios = (ejercicios != null) ? ejercicios.size() : 0;

        return new RutinaListadoDTO(
                id,
                socioId,
                matricula,
                nombreSocio,
                nombre,
                nivelDificultad,
                objetivo,
                totalEjercicios
        );
    }

    public List<Rutina> obtenerRutinasPorSocio(String socioId) {
        return rutinaRepository.findBySocioIdAndActivaTrue(socioId);
    }

    public Optional<Rutina> obtenerPorId(String id) {
        return rutinaRepository.findById(id);
    }

    public Rutina crearRutina(String socioId, String nombre, String nivelDificultad, String objetivo) {
        if (!socioRepository.existsById(socioId)) {
            throw new IllegalArgumentException("El socio seleccionado no existe.");
        }

        Rutina nuevaRutina = Rutina.builder()
                .socioId(socioId)
                .nombre(nombre.trim())
                .nivelDificultad(nivelDificultad.trim())
                .objetivo(objetivo.trim())
                .ejercicios(new ArrayList<>())
                .activa(true)
                .fechaEliminacion(null)
                .build();

        return rutinaRepository.save(nuevaRutina);
    }

    public boolean actualizarRutina(String id, String socioId, String nombre, String nivelDificultad, String objetivo) {
        Optional<Rutina> rutinaOpt = rutinaRepository.findById(id);
        if (rutinaOpt.isEmpty()) {
            return false;
        }
        if (!socioRepository.existsById(socioId)) {
            throw new IllegalArgumentException("El socio seleccionado no existe.");
        }

        Rutina rutinaExistente = rutinaOpt.get();
        rutinaExistente.setSocioId(socioId);
        rutinaExistente.setNombre(nombre.trim());
        rutinaExistente.setNivelDificultad(nivelDificultad.trim());
        rutinaExistente.setObjetivo(objetivo.trim());

        rutinaRepository.save(rutinaExistente);
        return true;
    }

    public boolean eliminarRutinaLogica(String id) {
        Optional<Rutina> rutinaOpt = rutinaRepository.findById(id);
        if (rutinaOpt.isEmpty()) {
            return false;
        }

        Rutina rutina = rutinaOpt.get();
        rutina.setActiva(false);
        rutina.setFechaEliminacion(LocalDateTime.now());

        rutinaRepository.save(rutina);
        return true;
    }

    public void agregarEjercicio(
            String rutinaId,
            String nombre,
            String grupoMuscular,
            Integer series,
            String repeticiones,
            Integer descansoSegundos
    ) {
        Rutina rutina = rutinaRepository.findById(rutinaId)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró la rutina seleccionada."));

        Rutina.Ejercicio nuevoEjercicio = Rutina.Ejercicio.builder()
                .nombre(nombre.trim())
                .grupoMuscular(grupoMuscular.trim())
                .series(series)
                .repeticiones(repeticiones.trim())
                .descansoSegundos(descansoSegundos)
                .build();

        if (rutina.getEjercicios() == null) {
            rutina.setEjercicios(new ArrayList<>());
        }
        rutina.getEjercicios().add(nuevoEjercicio);

        rutinaRepository.save(rutina);
    }

    public void eliminarEjercicio(String rutinaId, int indice) {
        Rutina rutina = rutinaRepository.findById(rutinaId)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró la rutina seleccionada."));

        List<Rutina.Ejercicio> ejercicios = rutina.getEjercicios();
        if (ejercicios == null || indice < 0 || indice >= ejercicios.size()) {
            throw new IllegalArgumentException("El ejercicio seleccionado no es válido.");
        }

        ejercicios.remove(indice);
        rutinaRepository.save(rutina);
    }
}
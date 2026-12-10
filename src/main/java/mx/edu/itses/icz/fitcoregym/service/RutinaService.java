package mx.edu.itses.icz.fitcoregym.service;

import lombok.RequiredArgsConstructor;
import mx.edu.itses.icz.fitcoregym.dto.RutinaCatalogoDTO;
import mx.edu.itses.icz.fitcoregym.dto.RutinaListadoDTO;
import mx.edu.itses.icz.fitcoregym.model.Rutina;
import mx.edu.itses.icz.fitcoregym.model.Socio;
import mx.edu.itses.icz.fitcoregym.repository.RutinaRepository;
import mx.edu.itses.icz.fitcoregym.repository.SocioRepository;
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
        List<RutinaCatalogoDTO> proyectadas = rutinaRepository.findCatalogoRutinasActivas();
        if (proyectadas.isEmpty()) {
            return List.of();
        }

        Set<String> socioIds = proyectadas.stream()
                .map(RutinaCatalogoDTO::socioId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<String, Socio> mapaSocios = socioRepository.findAllById(socioIds).stream()
                .collect(Collectors.toMap(Socio::getId, Function.identity()));

        return proyectadas.stream().map(r -> {
            Socio socio = mapaSocios.get(r.socioId());
            String matricula = (socio != null && socio.getMatricula() != null) ? socio.getMatricula() : "S/M";
            String nombreSocio = (socio != null && socio.getNombre() != null) ? socio.getNombre() : "Socio no disponible";
            int totalEjercicios = (r.ejercicios() != null) ? r.ejercicios().size() : 0;

            return new RutinaListadoDTO(
                    r.id(),
                    r.socioId(),
                    matricula,
                    nombreSocio,
                    r.nombre(),
                    r.nivelDificultad(),
                    r.objetivo(),
                    totalEjercicios
            );
        }).toList();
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
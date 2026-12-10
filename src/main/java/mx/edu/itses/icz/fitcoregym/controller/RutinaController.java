package mx.edu.itses.icz.fitcoregym.controller;

import lombok.RequiredArgsConstructor;
import mx.edu.itses.icz.fitcoregym.model.Rutina;
import mx.edu.itses.icz.fitcoregym.service.RutinaService;
import mx.edu.itses.icz.fitcoregym.service.SocioService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/rutinas")
@RequiredArgsConstructor
public class RutinaController {

    private final RutinaService rutinaService;
    private final SocioService socioService;

    // 1. Listado de rutinas activas con buscador y filtro por nivel de dificultad
    @GetMapping
    public String listarRutinas(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "TODOS") String nivel,
            Model model
    ) {
        String textoLimpio = (q != null) ? q.trim() : "";
        String nivelLimpio = (nivel != null && !nivel.isBlank()) ? nivel.trim() : "TODOS";

        model.addAttribute("rutinas", rutinaService.buscarCatalogoRutinas(textoLimpio, nivelLimpio));
        model.addAttribute("sociosActivos", socioService.obtenerSociosActivos());
        model.addAttribute("q", textoLimpio);
        model.addAttribute("nivel", nivelLimpio);

        return "rutinas/index";
    }

    // 2. Vista de detalle de la rutina con gestión de sus ejercicios embebidos
    @GetMapping("/ver/{id}")
    public String verRutina(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Rutina> rutinaOpt = rutinaService.obtenerPorId(id);
        if (rutinaOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("mensajeError", "No se encontró la rutina solicitada.");
            return "redirect:/rutinas";
        }

        Rutina rutina = rutinaOpt.get();
        model.addAttribute("rutina", rutina);
        if (rutina.getSocioId() != null) {
            socioService.obtenerPorId(rutina.getSocioId())
                    .ifPresent(socio -> model.addAttribute("socioAsignado", socio));
        }

        return "rutinas/ver/detalle";
    }

    // 3. Precarga de datos de la rutina en JSON para editar en el modal
    @GetMapping("/modificar/{id}")
    @ResponseBody
    public ResponseEntity<Rutina> obtenerRutinaParaEditar(@PathVariable String id) {
        return rutinaService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // 4. Alta de nueva rutina asignada a un socio
    @PostMapping("/nuevo")
    public String nuevaRutina(
            @RequestParam(defaultValue = "false") boolean modoEdicion,
            @RequestParam String socioId,
            @RequestParam String nombre,
            @RequestParam String nivelDificultad,
            @RequestParam String objetivo,
            RedirectAttributes redirectAttributes
    ) {
        if (modoEdicion) {
            redirectAttributes.addFlashAttribute("mensajeError", "Operación inválida para el registro de rutina.");
            return "redirect:/rutinas";
        }

        try {
            Rutina creada = rutinaService.crearRutina(socioId, nombre, nivelDificultad, objetivo);
            redirectAttributes.addFlashAttribute("mensajeExito", "Rutina creada correctamente. Ahora puedes agregarle ejercicios.");
            return "redirect:/rutinas/ver/" + creada.getId();
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/rutinas";
        }
    }

    // 5. Actualización de datos generales de la rutina
    @PostMapping("/modificar")
    public String modificarRutina(
            @RequestParam(defaultValue = "false") boolean modoEdicion,
            @RequestParam String id,
            @RequestParam String socioId,
            @RequestParam String nombre,
            @RequestParam String nivelDificultad,
            @RequestParam String objetivo,
            RedirectAttributes redirectAttributes
    ) {
        if (!modoEdicion || id == null || id.isBlank()) {
            redirectAttributes.addFlashAttribute("mensajeError", "Operación inválida para modificación de rutina.");
            return "redirect:/rutinas";
        }

        try {
            boolean actualizada = rutinaService.actualizarRutina(id, socioId, nombre, nivelDificultad, objetivo);
            if (actualizada) {
                redirectAttributes.addFlashAttribute("mensajeExito", "Rutina actualizada correctamente.");
            } else {
                redirectAttributes.addFlashAttribute("mensajeError", "No se encontró la rutina solicitada.");
            }
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }

        return "redirect:/rutinas";
    }

    // 6. Eliminación lógica (Soft Delete) de la rutina
    @PostMapping("/eliminar/{id}")
    public String eliminarRutina(@PathVariable String id, RedirectAttributes redirectAttributes) {
        boolean eliminado = rutinaService.eliminarRutinaLogica(id);
        if (eliminado) {
            redirectAttributes.addFlashAttribute("mensajeExito", "Rutina eliminada del catálogo.");
        } else {
            redirectAttributes.addFlashAttribute("mensajeError", "No se encontró la rutina a eliminar.");
        }
        return "redirect:/rutinas";
    }

    // 7. Agregar un ejercicio al arreglo embebido de la rutina
    @PostMapping("/{id}/ejercicios/agregar")
    public String agregarEjercicio(
            @PathVariable String id,
            @RequestParam String nombre,
            @RequestParam String grupoMuscular,
            @RequestParam Integer series,
            @RequestParam String repeticiones,
            @RequestParam Integer descansoSegundos,
            RedirectAttributes redirectAttributes
    ) {
        try {
            rutinaService.agregarEjercicio(id, nombre, grupoMuscular, series, repeticiones, descansoSegundos);
            redirectAttributes.addFlashAttribute("mensajeExito", "Ejercicio agregado a la rutina.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/rutinas/ver/" + id;
    }

    // 8. Quitar un ejercicio del arreglo embebido por su posición
    @PostMapping("/{id}/ejercicios/eliminar/{indice}")
    public String eliminarEjercicio(
            @PathVariable String id,
            @PathVariable int indice,
            RedirectAttributes redirectAttributes
    ) {
        try {
            rutinaService.eliminarEjercicio(id, indice);
            redirectAttributes.addFlashAttribute("mensajeExito", "Ejercicio eliminado de la rutina.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/rutinas/ver/" + id;
    }
}
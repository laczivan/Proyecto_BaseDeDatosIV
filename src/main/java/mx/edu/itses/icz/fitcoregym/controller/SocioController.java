package mx.edu.itses.icz.fitcoregym.controller;

import lombok.RequiredArgsConstructor;
import mx.edu.itses.icz.fitcoregym.dto.SocioCatalogoDTO;
import mx.edu.itses.icz.fitcoregym.model.Socio;
import mx.edu.itses.icz.fitcoregym.service.PlanService;
import mx.edu.itses.icz.fitcoregym.service.RutinaService;
import mx.edu.itses.icz.fitcoregym.service.SocioService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/socios")
@RequiredArgsConstructor
public class SocioController {

    private final SocioService socioService;
    private final PlanService planService;
    private final RutinaService rutinaService;

    // 1. Listado paginado de socios activos con buscador y filtro de vigencia
    @GetMapping
    public String listarSocios(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "TODOS") String vigencia,
            Model model
    ) {
        int paginaSegura = Math.max(page, 0);
        int tamanoSeguro = (size < 1 || size > 50) ? 5 : size;
        String textoLimpio = (q != null) ? q.trim() : "";
        String vigenciaLimpia = (vigencia != null && !vigencia.isBlank()) ? vigencia.trim().toUpperCase() : "TODOS";

        Pageable pageable = PageRequest.of(paginaSegura, tamanoSeguro, Sort.by("matricula").ascending());
        Page<SocioCatalogoDTO> paginaSocios = socioService.buscarCatalogoSocios(textoLimpio, vigenciaLimpia, pageable);

        model.addAttribute("paginaSocios", paginaSocios);
        model.addAttribute("planesActivos", planService.obtenerCatalogoPlanesActivos());
        model.addAttribute("size", tamanoSeguro);
        model.addAttribute("q", textoLimpio);
        model.addAttribute("vigencia", vigenciaLimpia);

        return "socios/index";
    }

    // 2. Ficha de detalle del socio: membresía actual, historial de pagos y rutinas asignadas
    @GetMapping("/ver/{id}")
    public String verSocio(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Socio> socioOpt = socioService.obtenerPorId(id);
        if (socioOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("mensajeError", "No se encontró el socio solicitado.");
            return "redirect:/socios";
        }

        Socio socio = socioOpt.get();
        model.addAttribute("socio", socio);
        model.addAttribute("estadoVigencia", socioService.obtenerEstadoVigencia(socio));
        model.addAttribute("rutinas", rutinaService.obtenerRutinasPorSocio(id));
        model.addAttribute("planesActivos", planService.obtenerCatalogoPlanesActivos());

        return "socios/ver/detalle";
    }

    // 3. Precarga de datos del socio en JSON para editar en el modal
    @GetMapping("/modificar/{id}")
    @ResponseBody
    public ResponseEntity<Socio> obtenerSocioParaEditar(@PathVariable String id) {
        return socioService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // 4. Alta de nuevo socio con membresía inicial y primer pago
    @PostMapping("/nuevo")
    public String nuevoSocio(
            @RequestParam(defaultValue = "false") boolean modoEdicion,
            @RequestParam String matricula,
            @RequestParam String nombre,
            @RequestParam String correo,
            @RequestParam String telefono,
            @RequestParam String planId,
            @RequestParam(defaultValue = "Efectivo") String metodoPago,
            RedirectAttributes redirectAttributes
    ) {
        if (modoEdicion) {
            redirectAttributes.addFlashAttribute("mensajeError", "Operación inválida para el registro de socio.");
            return "redirect:/socios";
        }

        try {
            socioService.crearSocio(matricula, nombre, correo, telefono, planId, metodoPago);
            redirectAttributes.addFlashAttribute("mensajeExito", "Socio registrado y membresía activada correctamente.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }

        return "redirect:/socios";
    }

    // 5. Actualización de datos generales del socio
    @PostMapping("/modificar")
    public String modificarSocio(
            @RequestParam(defaultValue = "false") boolean modoEdicion,
            @RequestParam String id,
            @RequestParam String matricula,
            @RequestParam String nombre,
            @RequestParam String correo,
            @RequestParam String telefono,
            RedirectAttributes redirectAttributes
    ) {
        if (!modoEdicion || id == null || id.isBlank()) {
            redirectAttributes.addFlashAttribute("mensajeError", "Operación inválida para modificación de socio.");
            return "redirect:/socios";
        }

        try {
            boolean actualizado = socioService.actualizarSocio(id, matricula, nombre, correo, telefono);
            if (actualizado) {
                redirectAttributes.addFlashAttribute("mensajeExito", "Datos del socio actualizados correctamente.");
            } else {
                redirectAttributes.addFlashAttribute("mensajeError", "No se encontró el socio solicitado.");
            }
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }

        return "redirect:/socios";
    }

    // 6. Renovar o cambiar membresía del socio
    @PostMapping("/renovar/{id}")
    public String renovarMembresia(
            @PathVariable String id,
            @RequestParam String planId,
            @RequestParam(defaultValue = "Efectivo") String metodoPago,
            RedirectAttributes redirectAttributes
    ) {
        try {
            socioService.renovarMembresia(id, planId, metodoPago);
            redirectAttributes.addFlashAttribute("mensajeExito", "Membresía renovada y pago registrado correctamente.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }

        return "redirect:/socios/ver/" + id;
    }

    // 7. Eliminación lógica (Soft Delete)
    @PostMapping("/eliminar/{id}")
    public String eliminarSocio(@PathVariable String id, RedirectAttributes redirectAttributes) {
        boolean eliminado = socioService.eliminarSocioLogico(id);
        if (eliminado) {
            redirectAttributes.addFlashAttribute("mensajeExito", "Socio dado de baja del catálogo.");
        } else {
            redirectAttributes.addFlashAttribute("mensajeError", "No se encontró el socio a eliminar.");
        }
        return "redirect:/socios";
    }
}
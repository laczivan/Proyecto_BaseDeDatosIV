package mx.edu.itses.icz.fitcoregym.controller;

import lombok.RequiredArgsConstructor;
import mx.edu.itses.icz.fitcoregym.service.ReporteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;

    @GetMapping
    public String mostrarReportes(Model model) {
        model.addAttribute("resumen", reporteService.generarResumenReportes());
        return "reportes/index";
    }
}
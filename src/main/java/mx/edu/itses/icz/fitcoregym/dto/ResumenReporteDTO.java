package mx.edu.itses.icz.fitcoregym.dto;

import java.util.List;

public record ResumenReporteDTO(
        double ingresosTotales,
        long totalPagosRegistrados,
        long totalSociosVigentes,
        long totalSociosActivos,
        String planMasContratado,
        long cantidadPlanMasContratado,
        List<IngresoMetodoPagoDTO> ingresosPorMetodoPago,
        List<SociosPorPlanDTO> sociosPorPlan
) {
}
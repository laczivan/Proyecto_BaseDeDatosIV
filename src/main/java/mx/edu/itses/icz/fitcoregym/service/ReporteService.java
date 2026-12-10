package mx.edu.itses.icz.fitcoregym.service;

import lombok.RequiredArgsConstructor;
import mx.edu.itses.icz.fitcoregym.dto.IngresoMetodoPagoDTO;
import mx.edu.itses.icz.fitcoregym.dto.ResumenReporteDTO;
import mx.edu.itses.icz.fitcoregym.dto.SociosPorPlanDTO;
import mx.edu.itses.icz.fitcoregym.model.Socio;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.*;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private final MongoTemplate mongoTemplate;

    // Proyecciones internas para recibir el resultado directo de MongoDB
    private record MetodoPagoAgg(String metodoPago, Long cantidadPagos, Double totalRecaudado) {
    }

    private record PlanAgg(String nombrePlan, Long cantidadSocios, Double ingresosActuales) {
    }

    public ResumenReporteDTO generarResumenReportes() {
        List<IngresoMetodoPagoDTO> desgloseMetodos = obtenerIngresosPorMetodoPago();
        List<SociosPorPlanDTO> desglosePlanes = obtenerSociosActivosPorPlan();

        double ingresosTotales = desgloseMetodos.stream()
                .mapToDouble(IngresoMetodoPagoDTO::totalRecaudado)
                .sum();

        long totalPagosRegistrados = desgloseMetodos.stream()
                .mapToLong(IngresoMetodoPagoDTO::cantidadPagos)
                .sum();

        long totalSociosActivos = mongoTemplate.count(
                Query.query(Criteria.where("activo").is(true)),
                Socio.class
        );

        long totalSociosVigentes = mongoTemplate.count(
                Query.query(Criteria.where("activo").is(true)
                        .and("membresiaActual.fechaVencimiento").gt(LocalDateTime.now())),
                Socio.class
        );

        String planMasContratado = "Sin datos";
        long cantidadPlanMasContratado = 0L;
        if (!desglosePlanes.isEmpty()) {
            SociosPorPlanDTO topPlan = desglosePlanes.getFirst();
            planMasContratado = topPlan.nombrePlan();
            cantidadPlanMasContratado = topPlan.cantidadSocios();
        }

        return new ResumenReporteDTO(
                ingresosTotales,
                totalPagosRegistrados,
                totalSociosVigentes,
                totalSociosActivos,
                planMasContratado,
                cantidadPlanMasContratado,
                desgloseMetodos,
                desglosePlanes
        );
    }

    private List<IngresoMetodoPagoDTO> obtenerIngresosPorMetodoPago() {
        Aggregation aggregation = newAggregation(
                unwind("historialPagos"),
                group("historialPagos.metodoPago")
                        .count().as("cantidadPagos")
                        .sum("historialPagos.monto").as("totalRecaudado"),
                project("cantidadPagos", "totalRecaudado")
                        .and("_id").as("metodoPago"),
                sort(Sort.Direction.DESC, "totalRecaudado")
        );

        List<MetodoPagoAgg> resultados = mongoTemplate
                .aggregate(aggregation, Socio.class, MetodoPagoAgg.class)
                .getMappedResults();

        double totalGlobal = resultados.stream()
                .mapToDouble(r -> r.totalRecaudado() != null ? r.totalRecaudado() : 0.0)
                .sum();

        return resultados.stream().map(r -> {
            String metodo = (r.metodoPago() != null && !r.metodoPago().isBlank())
                    ? r.metodoPago()
                    : "No especificado";
            long pagos = r.cantidadPagos() != null ? r.cantidadPagos() : 0L;
            double monto = r.totalRecaudado() != null ? r.totalRecaudado() : 0.0;
            double porcentaje = totalGlobal > 0
                    ? Math.round((monto * 1000.0) / totalGlobal) / 10.0
                    : 0.0;

            return new IngresoMetodoPagoDTO(metodo, pagos, monto, porcentaje);
        }).toList();
    }

    private List<SociosPorPlanDTO> obtenerSociosActivosPorPlan() {
        Aggregation aggregation = newAggregation(
                match(Criteria.where("activo").is(true)
                        .and("membresiaActual.nombrePlan").ne(null)),
                group("membresiaActual.nombrePlan")
                        .count().as("cantidadSocios")
                        .sum("membresiaActual.precioPagado").as("ingresosActuales"),
                project("cantidadSocios", "ingresosActuales")
                        .and("_id").as("nombrePlan"),
                sort(Sort.by(Sort.Direction.DESC, "cantidadSocios")
                        .and(Sort.by(Sort.Direction.ASC, "nombrePlan")))
        );

        List<PlanAgg> resultados = mongoTemplate
                .aggregate(aggregation, Socio.class, PlanAgg.class)
                .getMappedResults();

        long totalInscritos = resultados.stream()
                .mapToLong(r -> r.cantidadSocios() != null ? r.cantidadSocios() : 0L)
                .sum();

        return resultados.stream().map(r -> {
            String plan = (r.nombrePlan() != null && !r.nombrePlan().isBlank())
                    ? r.nombrePlan()
                    : "Sin plan";
            long socios = r.cantidadSocios() != null ? r.cantidadSocios() : 0L;
            double ingresos = r.ingresosActuales() != null ? r.ingresosActuales() : 0.0;
            double porcentaje = totalInscritos > 0
                    ? Math.round((socios * 1000.0) / totalInscritos) / 10.0
                    : 0.0;

            return new SociosPorPlanDTO(plan, socios, ingresos, porcentaje);
        }).toList();
    }
}
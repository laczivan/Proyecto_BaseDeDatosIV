package mx.edu.itses.icz.fitcoregym.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "socios")
@CompoundIndex(
        name = "idx_socios_activo_vencimiento",
        def = "{'activo': 1, 'membresiaActual.fechaVencimiento': 1}"
)
public class Socio {

    @Id
    private String id;

    @Indexed(unique = true)
    private String matricula;

    private String nombre;
    private String correo;
    private String telefono;
    private MembresiaActual membresiaActual;

    @Builder.Default
    private List<Pago> historialPagos = new ArrayList<>();

    private Boolean activo;
    private LocalDateTime fechaEliminacion;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MembresiaActual {
        private String planId;
        private String nombrePlan;
        private Double precioPagado;
        private LocalDateTime fechaInicio;
        private LocalDateTime fechaVencimiento;
        private String estado;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Pago {
        private LocalDateTime fechaPago;
        private Double monto;
        private String metodoPago;
        private String planNombre;
    }
}
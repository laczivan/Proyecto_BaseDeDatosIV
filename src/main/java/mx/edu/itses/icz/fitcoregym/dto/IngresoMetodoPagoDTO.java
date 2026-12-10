package mx.edu.itses.icz.fitcoregym.dto;

public record IngresoMetodoPagoDTO(
        String metodoPago,
        long cantidadPagos,
        double totalRecaudado,
        double porcentaje
) {
}
package mx.edu.itses.icz.dbiv.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "productos")
public class Producto {

    @Id
    private String id;
    private String nombre;
    private Double precio;
    private String categoria;
    private Integer stock;
    private boolean activo = true;
    private Instant fechaEliminacion;

    public Producto(String id, String nombre, Double precio, String categoria, Integer stock) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.categoria = categoria;
        this.stock = stock;
        this.activo = true;
        this.fechaEliminacion = null;
    }
}
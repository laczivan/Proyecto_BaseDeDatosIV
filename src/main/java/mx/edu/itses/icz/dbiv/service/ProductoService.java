package mx.edu.itses.icz.dbiv.service;

import lombok.RequiredArgsConstructor;
import mx.edu.itses.icz.dbiv.dto.ProductoCatalogoDTO;
import mx.edu.itses.icz.dbiv.model.Producto;
import mx.edu.itses.icz.dbiv.repository.ProductoRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;

    public List<ProductoCatalogoDTO> obtenerCatalogoProductos() {
        return productoRepository.findAllCatalogo();
    }

   public List<ProductoCatalogoDTO> obtenerCatalogoProductosActivos() {
        return productoRepository.findByActivoTrue();
    }

    public List<Producto> obtenerTodosLosProductos() {
        return productoRepository.findAll();
    }

    public Producto guardarProducto(Producto producto) {
        if (producto.getId() != null && producto.getId().isBlank()) {
    producto.setId(null); // Permite que MongoDB genere el ObjectId
}
producto.setActivo(true); // Garantiza que aparezca en el catálogo activo
        producto.setFechaEliminacion(null);
        return productoRepository.save(producto);
    }

    public Optional<Producto> obtenerProductoPorId(String id) {
        return productoRepository.findById(id);
    }

    public Optional<Producto> actualizarProducto(Producto producto) {
        if (producto.getId() == null || producto.getId().isBlank()) {
            return Optional.empty();
        }
        Optional<Producto> existenteOpt = productoRepository.findById(producto.getId());
        if (existenteOpt.isEmpty()) {
            return Optional.empty();
        }
        Producto existente = existenteOpt.get();
        producto.setActivo(existente.isActivo());
        producto.setFechaEliminacion(existente.getFechaEliminacion());
        return Optional.of(productoRepository.save(producto));
    }

    public boolean eliminarProductoLogico(String id) {
        Optional<Producto> productoOpt = productoRepository.findById(id);
        if (productoOpt.isEmpty()) {
            return false;
        }
        Producto producto = productoOpt.get();
        producto.setActivo(false);
        producto.setFechaEliminacion(Instant.now());
        productoRepository.save(producto);
        return true;
    }
}
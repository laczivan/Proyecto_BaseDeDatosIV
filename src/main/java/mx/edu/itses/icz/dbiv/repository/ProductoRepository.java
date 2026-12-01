package mx.edu.itses.icz.dbiv.repository;

import mx.edu.itses.icz.dbiv.dto.ProductoCatalogoDTO;
import mx.edu.itses.icz.dbiv.model.Producto;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface ProductoRepository extends MongoRepository<Producto, String> {

    /**
     * Aplica una proyección directa en MongoDB devolviendo únicamente
     * los campos definidos en ProductoCatalogoDTO.
     */
    @Query(value = "{}", fields = "{ '_id': 1, 'nombre': 1, 'precio': 1, 'categoria': 1, 'stock': 1 }")
    List<ProductoCatalogoDTO> findAllCatalogo();

    @Query(value = "{ 'activo': true }", fields = "{ '_id': 1, 'nombre': 1, 'precio': 1, 'categoria': 1, 'stock': 1 }")
    List<ProductoCatalogoDTO> findAllActivosCatalogo();

    /**
     * Consulta derivada de Spring Data MongoDB: filtra por activo = true
     * y proyecta automáticamente los campos de ProductoCatalogoDTO.
     */
    List<ProductoCatalogoDTO> findByActivoTrue();
}
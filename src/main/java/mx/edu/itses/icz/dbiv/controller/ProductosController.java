package mx.edu.itses.icz.dbiv.controller;

import lombok.RequiredArgsConstructor;
import mx.edu.itses.icz.dbiv.dto.ProductoCatalogoDTO;
import mx.edu.itses.icz.dbiv.model.Producto;
import mx.edu.itses.icz.dbiv.service.ProductoService;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class ProductosController {

    private final ProductoService productoService;
    private final MongoTemplate mongoTemplate; // Temporal para diagnóstico

    @GetMapping("/productos")
    public String listarProductos(Model model) {
        List<ProductoCatalogoDTO> productos = productoService.obtenerCatalogoProductosActivos();

       System.out.println(">>> BD conectada: " + mongoTemplate.getDb().getName());
        System.out.println(">>> Total documentos (findAll): " + productoService.obtenerTodosLosProductos().size());
        System.out.println(">>> Total catalogo sin filtro (DTO): " + productoService.obtenerCatalogoProductos().size());
        System.out.println(">>> Total activos (DTO): " + productos.size());
        var rawDocs = mongoTemplate.findAll(org.bson.Document.class, "productos");
        if (!rawDocs.isEmpty()) {
            System.out.println(">>> Primer documento crudo: " + rawDocs.get(0).toJson());
        }

        model.addAttribute("productos", productos);
        model.addAttribute("productoForm", new Producto());
        model.addAttribute("modoEdicion", false);
        return "productos/index";
    }

    @PostMapping("/productos/nuevoProducto")
    public String nuevoProducto(@ModelAttribute Producto producto,
                                @RequestParam(name = "modoEdicion", defaultValue = "false") boolean modoEdicion,
                                RedirectAttributes redirectAttributes) {
        if (!modoEdicion) {
            productoService.guardarProducto(producto);
            redirectAttributes.addFlashAttribute("mensaje", "Producto registrado correctamente.");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        }
        return "redirect:/productos";
    }

    @GetMapping("/productos/ver/{id}")
    public String verProducto(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Producto> productoOpt = productoService.obtenerProductoPorId(id);
        if (productoOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("mensaje", "Producto no encontrado.");
            redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
            return "redirect:/productos";
        }
        model.addAttribute("producto", productoOpt.get());
        return "productos/ver/detalle";
    }

    @GetMapping("/productos/modificar/{id}")
    public String cargarModificarProducto(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Producto> productoOpt = productoService.obtenerProductoPorId(id);
        if (productoOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("mensaje", "Producto no encontrado.");
            redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
            return "redirect:/productos";
        }
        List<ProductoCatalogoDTO> productos = productoService.obtenerCatalogoProductosActivos();
        model.addAttribute("productos", productos);
        model.addAttribute("productoForm", productoOpt.get());
        model.addAttribute("modoEdicion", true);
        return "productos/index";
    }

    @PostMapping("/productos/modificarProducto")
    public String modificarProducto(@ModelAttribute Producto producto,
                                    @RequestParam(name = "modoEdicion", defaultValue = "false") boolean modoEdicion,
                                    RedirectAttributes redirectAttributes) {
        if (modoEdicion) {
            productoService.actualizarProducto(producto);
            redirectAttributes.addFlashAttribute("mensaje", "Producto modificado correctamente.");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        }
        return "redirect:/productos";
    }

    @PostMapping("/productos/eliminar/{id}")
    public String eliminarProducto(@PathVariable String id, RedirectAttributes redirectAttributes) {
        boolean eliminado = productoService.eliminarProductoLogico(id);
        if (eliminado) {
            redirectAttributes.addFlashAttribute("mensaje", "Producto eliminado del catálogo.");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        } else {
            redirectAttributes.addFlashAttribute("mensaje", "No se encontró el producto a eliminar.");
            redirectAttributes.addFlashAttribute("tipoMensaje", "error");
        }
        return "redirect:/productos";
    }
}
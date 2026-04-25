
package com.cyberkiosco.cyberkiosco_springboot.controller;


import com.cyberkiosco.cyberkiosco_springboot.entity.Producto;
import com.cyberkiosco.cyberkiosco_springboot.entity.Usuario;
import com.cyberkiosco.cyberkiosco_springboot.entity.auxiliar.ProdFiltro;
import com.cyberkiosco.cyberkiosco_springboot.service.CategoriaService;
import com.cyberkiosco.cyberkiosco_springboot.service.MarcaService;
import com.cyberkiosco.cyberkiosco_springboot.service.ProductoService;
import com.cyberkiosco.cyberkiosco_springboot.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.ui.Model;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
@SessionAttributes("prodFiltro")
public class ProductosController {
    
    @Autowired
    private ProductoService productoService;

    @Autowired
    private MarcaService marcaService;

    @Autowired
    private CategoriaService categoriaService;
    
    @Autowired
    private UsuarioService usrService;
    
    @ModelAttribute("prodFiltro")
    public ProdFiltro crearFiltro() {
        return new ProdFiltro();
    }
    
    
    @GetMapping("/productos") // significa: Este metodo del controlador debe ejecutarse cuando alguien haga una petición GET a esta URL
    public String verSeccionProductos(Model model,
            @PageableDefault(size = 9, sort = "id", 
            direction = Sort.Direction.ASC) Pageable pageable,
            @ModelAttribute("prodFiltro") ProdFiltro prodFiltro
            ) { 
        
        Page<Producto> paginaProductos;
        
        List categoriasTodas = categoriaService.obtenerTodos();
        List marcasTodas = marcaService.obtenerTodos();
        
        if(prodFiltro.estaVacio()) { //si no hay filtro de productos para busqueda
            paginaProductos = productoService.obtenerTodosLosProductos(pageable);
        } else {
            paginaProductos = productoService.findByProdFiltro(prodFiltro, pageable);
        }
        
        // para que se usen en los drop-down-mult
        model.addAttribute("categoriasTodas" ,categoriasTodas);
        model.addAttribute("marcasTodas" ,marcasTodas);
        
        model.addAttribute("paginaProductos", paginaProductos);
        model.addAttribute("prodFiltro", prodFiltro);
        
        return "index";
    }
   
    
    @PostMapping("/productos/filtro")
    public String enviarFiltroProductos(
            @ModelAttribute("prodFiltro") ProdFiltro prodFiltro) {
        return "redirect:/productos";
    }
    
    
    @GetMapping("/productos/producto_detalle/{id}")
    public String verProducto(@PathVariable Long id, Model model) {
        Producto producto = productoService.encontrarPorId(id);
        String redireccion;

        if (producto == null) {
            redireccion =  "redirect:/productos"; // Si no existe
        } else {
            model.addAttribute("producto", producto); 
            redireccion = "producto_detalle"; // nombre del archivo HTML 
        }

        return redireccion;
    }
    
    
    @GetMapping("/productos/seccion_crear_producto")
    public String verSeccionCrearProd (
            HttpSession sesion,
            Model model
        ) {
        Usuario usuario = (Usuario) sesion.getAttribute("usrLogueado");
        boolean usrEsAdmin = this.usrService.verifStatusAdmin(usuario.getId());
        Producto prodContainer;
        String redireccion;
        
        if(usrEsAdmin) {
            prodContainer = new Producto();
            model.addAttribute("prodContainer", prodContainer);
            redireccion ="crearModifProd"; 
        } else {
            redireccion = "redirect:/productos";
        }
        
        return redireccion;
    }
    
    
    //@GetMapping("/productos/producto_modificar/{id}")
    //public String verSeccionMofifProd(@PathVatiable Long id, Model model)
    
}


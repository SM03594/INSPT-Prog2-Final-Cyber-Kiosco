
package com.cyberkiosco.cyberkiosco_springboot.controller;


import com.cyberkiosco.cyberkiosco_springboot.entity.Producto;
import com.cyberkiosco.cyberkiosco_springboot.entity.Usuario;
import com.cyberkiosco.cyberkiosco_springboot.entity.auxiliar.AccionAritmetica;
import com.cyberkiosco.cyberkiosco_springboot.entity.auxiliar.ProdFiltro;
import com.cyberkiosco.cyberkiosco_springboot.entity.auxiliar.ProdFormContainer;
import com.cyberkiosco.cyberkiosco_springboot.entity.exceptions.ProductoNoExisteException;
import com.cyberkiosco.cyberkiosco_springboot.entity.exceptions.StockInsuficienteException;
import com.cyberkiosco.cyberkiosco_springboot.service.CategoriaService;
import com.cyberkiosco.cyberkiosco_springboot.service.MarcaService;
import com.cyberkiosco.cyberkiosco_springboot.service.ProductoService;
import com.cyberkiosco.cyberkiosco_springboot.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.multipart.MultipartFile;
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
            @ModelAttribute("prodFiltro") ProdFiltro prodFiltro
        ) {
        return "redirect:/productos";
    }
    
    
    @GetMapping("/productos/producto_detalle/{id}")
    public String verProducto(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes,
            Model model
        ) {
        Producto producto;
        Usuario usr;
        boolean usrEsAdmin;
        String redireccion, mensajeError;
        
        producto = null;
        mensajeError = null;
        redireccion = "redirect:/productos";

        try {
            producto = productoService.encontrarPorId(id);
            usr = (Usuario) session.getAttribute("usrLogueado");
            usrEsAdmin = usrService.verifStatusAdmin(usr.getId());
            
            if(producto == null) 
                throw new ProductoNoExisteException("El producto con id:" + id + " no existe.");
            
            model.addAttribute("producto", producto);
            model.addAttribute("usrEsAdmin", usrEsAdmin);
            redireccion = "producto_detalle";
            
        } catch (ProductoNoExisteException prodne) {
            mensajeError = prodne.getMessage();
        } catch (IllegalArgumentException ile) {
            mensajeError = ile.getMessage();
        } catch (RuntimeException re) {
            mensajeError = re.getMessage();
        } catch (Exception e) {
            mensajeError = e.getMessage();
        }
        
        if(mensajeError != null) {
            System.out.println("ERROR: " + mensajeError);
            redirectAttributes.addFlashAttribute("mensajeError", mensajeError);
        }
        
        return redireccion;
    }
    
    
    @GetMapping("/productos/seccion_crear_producto")
    public String verSeccionCrearProd (
            Model model
        ) {
        ProdFormContainer prodContainer;
        List categoriasTodas = categoriaService.obtenerTodos();
        List marcasTodas = marcaService.obtenerTodos();
        String textoBtnSubmit, accionForm, nomProdContainer;
        
        accionForm = "crear_producto";
        textoBtnSubmit = "Agregar Producto";
        nomProdContainer = "prodContainer";
        prodContainer = null;

        Object attr = model.getAttribute("borradorProd");
        if(attr instanceof ProdFormContainer form && !form.tieneId()) {
            prodContainer = form;
        }

        if(prodContainer == null) {
            prodContainer = new ProdFormContainer();
        }

        model.addAttribute("prodContainer", prodContainer);
        model.addAttribute("accionForm", accionForm);
        model.addAttribute("textoBtnSubmit", textoBtnSubmit);
        model.addAttribute("nomProdContainer", nomProdContainer);
        model.addAttribute("categoriasTodas" ,categoriasTodas);
        model.addAttribute("marcasTodas" ,marcasTodas);

        
        return "crearModifProd"; 
    }
    
    
    @PostMapping("/productos/crear_producto")
    public String crearProducto (
            @ModelAttribute("prodContainer") ProdFormContainer prodContainer,
            @RequestParam(value="foto", required=false) MultipartFile imagen,
            RedirectAttributes redirectAttributes
        ) {
        String redireccion = "redirect:/productos";
        String mensajeError = null;

        
        try {

            if(imagen != null && !imagen.isEmpty()) {
                this.productoService.crearGuardarProductoConImg(prodContainer, imagen);
            } else {
                this.productoService.crearGuardarProducto(prodContainer);
            }
            
        } catch (IllegalArgumentException ile) {
            mensajeError = ile.getMessage();
        } catch (RuntimeException re) {
            mensajeError = re.getMessage();
        } catch (IOException ioe) {
            mensajeError = ioe.getMessage();
        } catch (Exception e) {
            mensajeError = e.getMessage();
        }
        
        
        if(mensajeError != null) {
            System.out.println("ERROR: " + mensajeError);
            redirectAttributes.addFlashAttribute("mensajeError", mensajeError);
            redirectAttributes.addFlashAttribute("borradorProd", prodContainer);
            redireccion = "redirect:/productos/seccion_crear_producto";
        }
        
        return redireccion;
    }
    

    @PostMapping("/productos/cambiarStockProdContainer")
    public String cambiarStockProdContainer (
            @RequestParam("accion-stock") AccionAritmetica accionStock,
            @RequestParam(value = "cantidad", required = false) Integer cantidadStock,
            @RequestParam(value = "idProducto", required = false) Long idProducto,
            @RequestParam(value = "stock", required = false, defaultValue = "0") int stockActual,
            @RequestParam(value = "nombre", required = false) String nombre,
            @RequestParam(value = "descripcion", required = false) String descripcion,
            @RequestParam(value = "categoria", required = false) Long categoria,
            @RequestParam(value = "marca", required = false) Long marca,
            @RequestParam(value = "precio", required = false) Double precio,
            RedirectAttributes redirectAttributes
        ) {
        String mensajeError, redireccion;
        ProdFormContainer borrador;
        int nuevoStockDeProdDesdeBdd;
        
        mensajeError = null;
        redireccion = (idProducto != null)
                ? "/productos/seccion_modif_producto/" + idProducto
                : "/productos/seccion_crear_producto";
        
        borrador = new ProdFormContainer();
        borrador.setId(idProducto);
        borrador.setStock(Math.max(stockActual, 0));
        borrador.actualizarDatosFormulario(nombre, descripcion, categoria, marca, precio);
        
        try {
            //Si tiene id corresponde a un producto existente en BDD: modificar el stock alli directamente
            if(idProducto != null) {
                nuevoStockDeProdDesdeBdd = this.productoService.ejecutarAccionStockEnProductoYDevolverNuevoStock(
                                    idProducto,
                                    accionStock,
                                    cantidadStock
                                );
                
                borrador.setStock(nuevoStockDeProdDesdeBdd);
            } else {
                borrador.ejecutarAccionStock(accionStock, cantidadStock);
            }
            
        } catch (IllegalArgumentException ile) {
            mensajeError = ile.getMessage(); 
        } catch (StockInsuficienteException sie) {
            mensajeError = sie.getMessage();
        } catch (RuntimeException re) {
            mensajeError = re.getMessage();
        } catch (Exception e) {
            mensajeError = e.getMessage();
        }
        
        if(mensajeError != null) {
            System.out.println("ERROR: " + mensajeError);
            redirectAttributes.addFlashAttribute("mensajeError", mensajeError);
        }

        redirectAttributes.addFlashAttribute("borradorProd", borrador);
        
        return "redirect:" + redireccion;
    }
    
    
    @GetMapping("/productos/seccion_modif_producto/{id}")
    public String verSeccionMofifProd (
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes
        ) {
        ProdFormContainer prodModifContainer;
        Producto producto;
        List categoriasTodas = categoriaService.obtenerTodos();
        List marcasTodas = marcaService.obtenerTodos();
        String redireccion, textoBtnSubmit, accionForm, nomProdContainer, mensajeError;
                
        mensajeError = null;
        prodModifContainer = null;
        
        accionForm = "producto_modificar/" + id;
        textoBtnSubmit = "Aplicar Cambios";
        redireccion = "redirect:/productos";
        nomProdContainer = "prodModifContainer";
        
        
        try {
            producto = this.productoService.encontrarPorId(id);

            if(producto == null) {
                throw new ProductoNoExisteException("El producto con id:" + id + " no existe.");
            }

            Object attr = model.getAttribute("borradorProd");
            if(attr instanceof ProdFormContainer form && form.correspondeAProducto(id)) {
                prodModifContainer = form;
                //actualizar el stock e imagen por posibles cambios en la BDD
                prodModifContainer.setStock(producto.getStock());
                prodModifContainer.setImagen(producto.getImagen());
            }

            if(prodModifContainer == null) {
                prodModifContainer = ProdFormContainer.desdeProducto(producto);
            }

            model.addAttribute("prodModifContainer", prodModifContainer);
            model.addAttribute("accionForm", accionForm);
            model.addAttribute("textoBtnSubmit", textoBtnSubmit);
            model.addAttribute("nomProdContainer", nomProdContainer);
            model.addAttribute("categoriasTodas" ,categoriasTodas);
            model.addAttribute("marcasTodas" ,marcasTodas);

            redireccion ="crearModifProd";
            
        } catch (ProductoNoExisteException prodne) {
            mensajeError = prodne.getMessage();
        } catch (IllegalArgumentException ile) {
            mensajeError = ile.getMessage();
        } catch (RuntimeException re) {
            mensajeError = re.getMessage();
        } catch (Exception e) {
            mensajeError = e.getMessage();
        }


        if(mensajeError != null) {
            System.out.println("ERROR: " + mensajeError);
            redirectAttributes.addFlashAttribute("mensajeError", mensajeError);
        }
        
            
        return redireccion;
    }
    
    
    @PostMapping("/productos/producto_modificar/{id}")
    public String modificarProducto (
            @PathVariable Long id,
            @ModelAttribute("prodModifContainer") ProdFormContainer prodModifContainer,
            @RequestParam(value="foto", required=false) MultipartFile imagen,
            RedirectAttributes redirectAttributes
        ) {
        String redireccion = "redirect:/productos";
        String mensajeError = null;

        try {

            if(imagen != null && !imagen.isEmpty()) {
                //this.productoService.modificarGuardarProductoConImg(prodModifContainer, id, imagen);
                this.productoService.modificarGuardarProductoConImgConStockDeBDD(prodModifContainer, id, imagen);
            } else {
                //this.productoService.modificarGuardarProducto(prodModifContainer, id);
                this.productoService.modificarGuardarProductoConStockDeBDD(prodModifContainer, id);
            }

        } catch (ProductoNoExisteException prodne) {
            mensajeError = prodne.getMessage();
        } catch (IllegalArgumentException ile) {
            mensajeError = ile.getMessage();
        } catch (RuntimeException re) {
            mensajeError = re.getMessage();
        } catch (IOException ioe) {
            mensajeError = ioe.getMessage();
        } catch (Exception e) {
            mensajeError = e.getMessage();
        }

        if(mensajeError != null) {
            System.out.println("ERROR: " + mensajeError);
            prodModifContainer.setId(id);
            redirectAttributes.addFlashAttribute("mensajeError", mensajeError);
            redirectAttributes.addFlashAttribute("borradorProd", prodModifContainer);
            redireccion = "redirect:/productos/seccion_modif_producto/" + id;
        }

        return redireccion;
    }
    
    
}


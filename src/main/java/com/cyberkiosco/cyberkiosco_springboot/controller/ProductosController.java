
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
@SessionAttributes({"prodFiltro", "prodContainer", "prodModifContainer"})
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
            HttpSession session,
            Model model
        ) {
        ProdFormContainer prodContainer;
        boolean mantenerBorrador;
        List categoriasTodas = categoriaService.obtenerTodos();
        List marcasTodas = marcaService.obtenerTodos();
        String textoBtnSubmit, accionForm, nomProdContainer, urlRedireccionModifStock;
        
        accionForm = "crear_producto";
        textoBtnSubmit = "Agregar Producto";
        nomProdContainer = "prodContainer";
        urlRedireccionModifStock = "/productos/seccion_crear_producto";
        mantenerBorrador = Boolean.TRUE.equals(model.getAttribute("mantenerBorrador"));
        prodContainer = null;

        if(mantenerBorrador) {
            Object attr = session.getAttribute("prodContainer");
            if(attr instanceof ProdFormContainer form) {
                prodContainer = form;
            }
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
        session.setAttribute("urlRedireccionModifStock", urlRedireccionModifStock);
        session.setAttribute("nomProdContainer", nomProdContainer);
        session.setAttribute(nomProdContainer, prodContainer);

        
        return "crearModifProd"; 
    }
    
    
    @PostMapping("/productos/crear_producto")
    public String crearProducto (
            @ModelAttribute("prodContainer") ProdFormContainer prodContainer,
            @RequestParam(value="foto", required=false) MultipartFile imagen,
            RedirectAttributes redirectAttributes,
            HttpSession session,
            Model model
        ) {
        String redireccion = "redirect:/productos";
        String mensajeError = null;

        
        try {

            if(imagen != null && !imagen.isEmpty()) {
                this.productoService.crearGuardarProductoConImg(prodContainer, imagen);
            } else {
                this.productoService.crearGuardarProducto(prodContainer);
            }
            
            //remplazar el prodContainer usado por uno nuevo
            model.addAttribute("prodContainer", new ProdFormContainer());
            session.removeAttribute("nomProdContainer");
            session.removeAttribute("urlRedireccionModifStock");
            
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
            redirectAttributes.addFlashAttribute("mantenerBorrador", true);
            redireccion = "redirect:/productos/seccion_crear_producto";
        }
        
        return redireccion;
    }
    

    @PostMapping("/productos/cambiarStockProdContainer")
    public String cambiarStockProdContainer (
            @RequestParam("accion-stock") AccionAritmetica accionStock,
            @RequestParam(value = "cantidad", required = false) Integer cantidadStock,
            @RequestParam(value = "nombre", required = false) String nombre,
            @RequestParam(value = "descripcion", required = false) String descripcion,
            @RequestParam(value = "categoria", required = false) Long categoria,
            @RequestParam(value = "marca", required = false) Long marca,
            @RequestParam(value = "precio", required = false) Double precio,
            HttpSession session,
            RedirectAttributes redirectAttributes
        ) {
        String mensajeError, redireccion, nomProdContainer;
        ProdFormContainer prodContainer;
        Boolean productoExistenteEnBDD;
        int nuevoStockDeProdDesdeBdd;
        
        mensajeError = null;
        redireccion = (String) session.getAttribute("urlRedireccionModifStock");
        
        if(redireccion == null) {
            redireccion = "/productos";
        }
        
        try {
            nomProdContainer = (String) session.getAttribute("nomProdContainer");
            
            prodContainer = (nomProdContainer != null)
                    ? (ProdFormContainer) session.getAttribute(nomProdContainer)
                    : null;

            if(prodContainer == null) {
                throw new IllegalStateException("La sesion del formulario de producto expiro. Intente nuevamente.");
            }
            
            prodContainer.actualizarDatosFormulario(nombre, descripcion, categoria, marca, precio);
            
            productoExistenteEnBDD = 
                    prodContainer.tieneId() &&
                    this.productoService.existePorId(prodContainer.getId());
            
            //Verificar si el producto existe en la BDD para modificar el stock alla directamente
            if(productoExistenteEnBDD) {
                nuevoStockDeProdDesdeBdd = this.productoService.ejecutarAccionStockEnProductoYDevolverNuevoStock(
                                    prodContainer.getId(),
                                    accionStock,
                                    cantidadStock
                                );
                
                prodContainer.setStock(nuevoStockDeProdDesdeBdd);
            } else {
                prodContainer.ejecutarAccionStock(accionStock, cantidadStock);
            }

            session.removeAttribute("nomProdContainer");
            session.removeAttribute("urlRedireccionModifStock");
            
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

        redirectAttributes.addFlashAttribute("mantenerBorrador", true);
        
        return "redirect:" + redireccion;
    }
    
    
    @GetMapping("/productos/seccion_modif_producto/{id}")
    public String verSeccionMofifProd (
            @PathVariable Long id,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes
        ) {
        boolean mantenerBorrador;
        ProdFormContainer prodModifContainer;
        Producto producto;
        List categoriasTodas = categoriaService.obtenerTodos();
        List marcasTodas = marcaService.obtenerTodos();
        String redireccion, textoBtnSubmit, accionForm, nomProdContainer, mensajeError, urlRedireccionModifStock;
                
        mensajeError = null;
        prodModifContainer = null;
        
        accionForm = "producto_modificar/" + id;
        textoBtnSubmit = "Aplicar Cambios";
        redireccion = "redirect:/productos";
        nomProdContainer = "prodModifContainer";
        urlRedireccionModifStock = "/productos/seccion_modif_producto/" + id;
        mantenerBorrador = Boolean.TRUE.equals(model.getAttribute("mantenerBorrador"));
        
        
        try {
            producto = this.productoService.encontrarPorId(id);

            if(producto == null) {
                throw new ProductoNoExisteException("El producto con id:" + id + " no existe.");
            }

            if(mantenerBorrador) {
                Object attr = session.getAttribute("prodModifContainer");
                if(attr instanceof ProdFormContainer form && form.correspondeAProducto(id)) {
                    prodModifContainer = form;
                    //actualizar el stock por posibles cambios en la BDD
                    prodModifContainer.setStock(producto.getStock());
                }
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
            session.setAttribute("urlRedireccionModifStock", urlRedireccionModifStock);
            session.setAttribute("nomProdContainer", nomProdContainer);
            session.setAttribute(nomProdContainer, prodModifContainer);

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
            RedirectAttributes redirectAttributes,
            HttpSession session,
            Model model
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

            model.addAttribute("prodModifContainer", new ProdFormContainer());
            session.removeAttribute("nomProdContainer");
            session.removeAttribute("urlRedireccionModifStock");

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
            redirectAttributes.addFlashAttribute("mensajeError", mensajeError);
            redirectAttributes.addFlashAttribute("mantenerBorrador", true);
            redireccion = "redirect:/productos/seccion_modif_producto/" + id;
        }

        return redireccion;
    }
    
    
}


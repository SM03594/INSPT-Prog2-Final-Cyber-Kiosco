package com.cyberkiosco.cyberkiosco_springboot.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestParam;

import com.cyberkiosco.cyberkiosco_springboot.entity.Carrito;
import com.cyberkiosco.cyberkiosco_springboot.entity.CarritoProducto;
import com.cyberkiosco.cyberkiosco_springboot.entity.Producto;
import com.cyberkiosco.cyberkiosco_springboot.entity.Usuario;
import com.cyberkiosco.cyberkiosco_springboot.entity.exceptions.StockInsuficienteException;
import com.cyberkiosco.cyberkiosco_springboot.service.CarritoProductoService;
import com.cyberkiosco.cyberkiosco_springboot.service.CarritoService;
import com.cyberkiosco.cyberkiosco_springboot.service.ProductoService;
import com.cyberkiosco.cyberkiosco_springboot.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
public class CarritoController {

    @Autowired
    private ProductoService productoService;

    @Autowired
    private CarritoService carritoService;

    @Autowired
    private CarritoProductoService carritoProductoService;

    @Autowired
    private UsuarioService usuarioService;
    
    
    @PostMapping("/carrito/agregar")
    public String agregarProducto(
            @RequestParam long idProducto, 
            @RequestParam int cantidad,
            HttpSession sesion,
            RedirectAttributes redirectAttributes
        ) {
        
        String redireccion = "redirect:/productos";
        String mensajeError = null;
        //obtiene el usuario de la sesion
        Usuario usr = (Usuario) sesion.getAttribute("usrLogueado");
        
        Producto producto = productoService.encontrarPorId(idProducto);

        //obtiene o crea el carrito abierto
        Carrito carrito = carritoService.obtenerCarritoAbiertoPorUsuario(usr);
        
        try {
            carritoProductoService.meterProductoEnCarrito(producto, carrito, cantidad);
        } catch (IllegalArgumentException ilae) {
            mensajeError = ilae.getMessage();
        } catch (StockInsuficienteException sie) {
            mensajeError = sie.getMessage();
        } catch (Exception e) {
            mensajeError = "Error desconocido";
        }

        
        if (mensajeError != null) {
            System.out.println("ERROR: " + mensajeError);
            redirectAttributes.addFlashAttribute("mensajeError", mensajeError);
            
            // si no se pudo agregar a carrito quedarse en la pagina
            redireccion = "redirect:/productos/producto_detalle/" + producto.getId();
        } 
        
        return redireccion;
    }
    
    
    @GetMapping("/carrito") // significa: Este metodo del controlador debe ejecutarse cuando alguien haga una petición GET a esta URL
    public String verCarrito(
            Model model,
            HttpSession sesion
        ) {
        
        double precioTotalCarrito;
        
        String redireccion = "carrito";
        
        Usuario usr = (Usuario) sesion.getAttribute("usrLogueado");
        double fondosUsuario = usr.getFondosRedondeados();

        Carrito carrito = carritoService.obtenerCarritoAbiertoPorUsuario(usr);
        List<CarritoProducto> carritoProductos = carritoProductoService.listaDeCarritoProductoPorId_carrito(carrito.getId());
        precioTotalCarrito = carritoProductoService.getPrecioTotalCarritoRedondeado(carrito);
        
        model.addAttribute("carritoProductos", carritoProductos);
        model.addAttribute("carrito", carrito);
        model.addAttribute("precioTotalCarrito", precioTotalCarrito);
        model.addAttribute("fondosUsuario", fondosUsuario);
        
        return redireccion;
    }
    
    
    @PostMapping("/carrito/sacar")
    public String sacarProducto(
            @RequestParam long idProducto, 
            @RequestParam long idCarrito,
            RedirectAttributes redirectAttributes
        ) {
        
        String mensajeError = null;
               
        try {
            carritoProductoService.sacarProductoDelCarrito(idCarrito, idProducto);
        } catch (IllegalArgumentException ilae) {
            mensajeError =  ilae.getMessage();
        } catch (RuntimeException re) {
            mensajeError =  re.getMessage();
        } catch (Exception e) {
            mensajeError = "Error desconocido";
        }
        
        if(mensajeError != null) {
            System.out.println("ERROR: " + mensajeError);
            redirectAttributes.addFlashAttribute("mensajeError", mensajeError);
        }
        
        return "redirect:/carrito";
    }
    
    
    @PostMapping("/carrito/comprar")
    public String comprarCarrito(
            @RequestParam long idCarrito, 
            @RequestParam double precioTotalCarrito,
            HttpSession sesion,
            RedirectAttributes redirectAttributes
        ) {
        
        Usuario usr = (Usuario) sesion.getAttribute("usrLogueado");
        String redireccion = "redirect:/carrito";
        String mensajeError = null;
        
        try {
            carritoProductoService.realizarCompraCompleta(usr.getId(), idCarrito);
            
            //actualizar el objeto de usuario
            usr = usuarioService.encontrarPorId(usr.getId());
            sesion.setAttribute("usrLogueado", usr);
            
            redireccion = "redirect:/productos";
        } catch (IllegalArgumentException ilae) {
            mensajeError = ilae.getMessage();
        }  catch (StockInsuficienteException sie) {
            mensajeError = sie.getMessage();
        } catch (RuntimeException re) {
           mensajeError = re.getMessage();
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
            mensajeError = "Error desconocido";
        }
        
        if(mensajeError != null) {
            System.out.println("ERROR: " + mensajeError);
            redirectAttributes.addFlashAttribute("mensajeError", mensajeError);
        }
        
        return redireccion;
    }
    
    
    @GetMapping("/carrito/lista_compras")
    public String listadoCompras(Model model, HttpSession sesion) {
        Usuario usr = (Usuario) sesion.getAttribute("usrLogueado");
        
        List<Carrito> compras = carritoService.obtenerTodosLosCarritosCompradosPorUsuario(usr);
        
        model.addAttribute("compras", compras);
        
        return "lista_carrito";
    }
    
    
    @GetMapping("/carrito/lista_compras/vista-admin")
    public String listadoComprasAdmin(Model model, HttpSession sesion) {
        List<Carrito> compras = carritoService.obtenerTodosLosCarritosComprados();
        
        model.addAttribute("compras", compras);
        
        return "lista_carrito";
    }

    
    @GetMapping("/carrito/detalle_compra/{id}")
    public String getDetallesCarrito(@PathVariable Long id, 
            Model model, 
            HttpSession sesion,
            RedirectAttributes redirectAttributes
        ) {
        
        String redireccion = "redirect:/carrito/lista_compras";
        String mensajeError = null;
        List<CarritoProducto> carritoProductos;
       
        
        try {
            carritoProductos = carritoProductoService.getCarritoProductosDeCarritoComprado(id);
            model.addAttribute("carritoProductos",carritoProductos);
            redireccion = "carrito_detalle";
        } catch (IllegalArgumentException ilae) {
            mensajeError = ilae.getMessage();
        }  catch (StockInsuficienteException sie) {
            mensajeError = sie.getMessage();
        } catch (RuntimeException re) {
           mensajeError = re.getMessage();
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
            mensajeError = "Error desconocido";
        }
        
        
        if(mensajeError != null) {
            System.out.println("ERROR: " + mensajeError);
            redirectAttributes.addFlashAttribute("mensajeError", mensajeError);
        }

        return redireccion;
    }
    
}

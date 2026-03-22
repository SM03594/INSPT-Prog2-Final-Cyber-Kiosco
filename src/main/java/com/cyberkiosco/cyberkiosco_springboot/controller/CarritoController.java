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
            HttpSession sesion
        ) {
        
        String redireccion = "redirect:/productos";
        boolean valido = false;
        //obtiene el usuario de la sesion
        Usuario usr = (Usuario) sesion.getAttribute("usrLogueado");
        
        Producto producto = productoService.encontrarPorId(idProducto);

        //obtiene o crea el carrito abierto
        Carrito carrito = carritoService.obtenerCarritoAbiertoPorUsuario(usr);
        //obtiene el CarritoProducto si ya existe, sino null
        CarritoProducto carritoProducto = carritoProductoService.encontrarPorId(carrito.getId(), producto.getId());

        try {
            //si el producto ya estaba en el carrito sumar la nueva cantidad
            if(carritoProducto != null) {
                carritoProductoService.sumarCantidad_producto(carritoProducto, cantidad);
            } else {
                carritoProductoService.guardar(carrito, producto, cantidad, producto.getPrecio());
            }

            valido = true;
        } catch (IllegalArgumentException ilae) {
            System.out.println("ERROR: " + ilae.getMessage());
        } catch (StockInsuficienteException sie) {
            System.out.println("ERROR: " + sie.getMessage());
        } catch (Exception e) {
            System.out.println("Error desconocido");
        }

        // si no se pudo agregar a carrito quedarse en la pagina
        if (!valido) {
            redireccion = "redirect:/producto_detalle/" + producto.getId();
        } 
        
        return redireccion;
    }
    
    
    @GetMapping("/carrito") // significa: Este metodo del controlador debe ejecutarse cuando alguien haga una petición GET a esta URL
    public String verCarrito(
            Model model,
            HttpSession sesion
        ) {
        
        double precioTotalCarrito = 0.0;
        
        String redireccion = "carrito";
        
        Usuario usr = (Usuario) sesion.getAttribute("usrLogueado");

        Carrito carrito = carritoService.obtenerCarritoAbiertoPorUsuario(usr);

        List<CarritoProducto> carritoProductos = carritoProductoService.listaDeCarritoProductoPorId_carrito(carrito.getId());

        for(CarritoProducto cp : carritoProductos) {
            precioTotalCarrito += (cp.getPrecio_producto() * cp.getCantidad_producto());
        }

        precioTotalCarrito = Math.round(precioTotalCarrito * 100.0) / 100.0;

        model.addAttribute("carritoProductos", carritoProductos);
        model.addAttribute("carrito", carrito);
        model.addAttribute("precioTotalCarrito", precioTotalCarrito);
        
        return redireccion;
    }
    
    
    @PostMapping("/carrito/sacar")
    public String sacarProducto(@RequestParam long idProducto, @RequestParam long idCarrito) {        
        Carrito carrito = carritoService.encontrarPorId(idCarrito);
               
        try {
            if(carritoProductoService.existePorId(carrito.getId(), idProducto)) {
                carritoProductoService.eliminarPorId(carrito.getId(), idProducto);
            }            
        } catch (IllegalArgumentException ilae) {
            System.out.println("ERROR: " + ilae.getMessage());
        } catch (RuntimeException re) {
            System.out.println("ERROR: " + re.getMessage());
        } catch (Exception e) {
            System.out.println("Error desconocido");
        }
        
        return "redirect:/carrito";
    }
    
    
    @PostMapping("/carrito/comprar")
    public String comprarCarrito(
            @RequestParam long idCarrito, 
            @RequestParam double precioTotalCarrito,
            HttpSession sesion
        ) {
        
        boolean stocksValidos, compraExitosa;
        Usuario usr;
        String redireccion;
        
        compraExitosa = false;
        redireccion = "redirect:/carrito";
        
        try {
            usr = (Usuario) sesion.getAttribute("usrLogueado");
            
            stocksValidos = carritoProductoService.stocksDeCarritoValidosParaCompra(idCarrito);
            
            
            if(stocksValidos) {
                usr.restarFondos(precioTotalCarrito);
                carritoProductoService.comprarCarritoEntero(idCarrito, precioTotalCarrito);
                usuarioService.guardar(usr);
                compraExitosa = true;
            }      
        } catch (IllegalArgumentException ilae) {
            System.out.println("ERROR: " + ilae.getMessage());
        }  catch (StockInsuficienteException sie) {
            System.out.println("ERROR: " + sie.getMessage());
        } catch (RuntimeException re) {
            System.out.println("ERROR: " + re.getMessage());
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
        }
        
        if(compraExitosa) {
            redireccion = "redirect:/productos";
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

    
    @GetMapping("/carrito/detalle_compra/{id}")
    public String getDetallesCarrito(@PathVariable Long id, Model model, HttpSession sesion) {
        Usuario usr = (Usuario) sesion.getAttribute("usrLogueado");
        
        Carrito carrito = this.carritoService.obtenerCarritoPorUsuarioYCarrito(id, usr);
        
        String redireccion = "redirect:/carrito/lista_compras";
        List<CarritoProducto> carritoProductos;
        if (carrito != null && carrito.getFechaCompra() != null) {
            carritoProductos = this.carritoProductoService.listaDeCarritoProductoPorId_carrito(id);
            if(carritoProductos != null && !carritoProductos.isEmpty()){
                model.addAttribute("carritoProductos",carritoProductos);
                redireccion = "carrito_detalle";
            }
        }
        
        return redireccion;
    }
    
    
}

package com.cyberkiosco.cyberkiosco_springboot.controller;

import com.cyberkiosco.cyberkiosco_springboot.entity.Perfil;
import com.cyberkiosco.cyberkiosco_springboot.entity.Usuario;
import com.cyberkiosco.cyberkiosco_springboot.entity.auxiliar.ManejadorImgs;
import com.cyberkiosco.cyberkiosco_springboot.entity.exceptions.FondosInsuficientesException;
import com.cyberkiosco.cyberkiosco_springboot.entity.exceptions.FormatoArchivoIncorrectoException;
import com.cyberkiosco.cyberkiosco_springboot.service.PerfilService;
import com.cyberkiosco.cyberkiosco_springboot.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;


@Controller
public class MiCuentaCotroller {
    
    @Autowired
    UsuarioService usrService;
    
    @Autowired
    PerfilService perfilService;
    
    
    @GetMapping("/mi_cuenta") 
    public String verSeccionMiCuenta (
            HttpSession sesion,
            Model model
        ) {
        
        Usuario usuario = (Usuario) sesion.getAttribute("usrLogueado");
        double fondosUsuarioRedondeado = Math.floor(usuario.getFondos() * 100) / 100;
        Perfil perfil = perfilService.encontrarPorUsuario(usuario);
        
        model.addAttribute("usuario", usuario);
        model.addAttribute("fondosUsuario", fondosUsuarioRedondeado);
        model.addAttribute("perfil", perfil);
                
        return "miCuenta";
    }
    
    
    @PostMapping("/mi_cuenta/cambiar_foto")
    public String cambiarFotoPerfil(
            HttpSession sesion,
            @RequestParam("foto") MultipartFile foto
        ) throws IOException {
        
        Usuario usr = (Usuario) sesion.getAttribute("usrLogueado");
        Perfil perfil = perfilService.encontrarPorUsuario(usr);

        if (!foto.isEmpty()) {

            String nombreArchivo, direccion;
            
            nombreArchivo = "fp_" + perfil.getId();
            direccion = "src/main/resources/static/images/fotos-perfil/";
            
            try {
                
                ManejadorImgs manejardorImgs = new ManejadorImgs();

                manejardorImgs.guardarImagen(foto, direccion, nombreArchivo);

                nombreArchivo = manejardorImgs.colocarExtencion(foto, nombreArchivo);

                perfil.setFoto(nombreArchivo);
                perfilService.guardar(perfil);
                
            } catch (IllegalArgumentException ile) {
                System.out.println("ERROR: " + ile.getMessage());
            } catch (FormatoArchivoIncorrectoException faie) {
                System.out.println("ERROR: " + faie.getMessage());
            } catch (IOException ioe) {
                System.out.println("ERROR: " + ioe.getMessage());
            } catch (RuntimeException re) {
                System.out.println("ERROR: " + re.getMessage());
            } catch (Exception e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }

        return "redirect:/productos";
    }
    
    
    @PostMapping("/mi_cuenta/cambiar_nombre_perfil")
    public String cambiarNombrePerfil(
            HttpSession sesion,
            @RequestParam("nuevoNomPerf") String nuevoNomPerf
        ) {
        
        Usuario usr = (Usuario) sesion.getAttribute("usrLogueado");
        Perfil perfil = perfilService.encontrarPorUsuario(usr);
        
        try {
            
            perfil.setNombre(nuevoNomPerf);
            perfilService.guardar(perfil);
            
        } catch (IllegalArgumentException ile) {
            System.out.println("ERROR: " + ile.getMessage());
        } catch (RuntimeException re) {
            System.out.println("ERROR: " + re.getMessage());
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
        }
        
        return "redirect:/mi_cuenta";
    }
    
    
    @PostMapping("/mi_cuenta/cambiar_fondos")
    public String cambiarFondosUsuario(
            HttpSession sesion,
            @RequestParam("accion-fondos") String accionFondos,
            @RequestParam("cantidad") double cantidad
        ) {
        
        Usuario usr = (Usuario) sesion.getAttribute("usrLogueado");
        
        try {
            
            if(accionFondos.equals("+")) {
                usr.sumarFondos(cantidad);
            } else if(accionFondos.equals("-")) {
                usr.restarFondos(cantidad);
            } else {
                throw new IllegalArgumentException("esa accion no existe.");
            }
            
            usrService.guardar(usr);
            
        } catch (IllegalArgumentException ile) {
            System.out.println("ERROR: " + ile.getMessage());
        } catch (FondosInsuficientesException fie) {
            System.out.println("ERROR: " + fie.getMessage());
        } catch (RuntimeException re) {
            System.out.println("ERROR: " + re.getMessage());
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
        }
        
        return "redirect:/mi_cuenta";
    }
    
    
}

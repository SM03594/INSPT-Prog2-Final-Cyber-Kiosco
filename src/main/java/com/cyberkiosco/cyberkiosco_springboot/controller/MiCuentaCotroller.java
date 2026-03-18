package com.cyberkiosco.cyberkiosco_springboot.controller;

import com.cyberkiosco.cyberkiosco_springboot.entity.Perfil;
import com.cyberkiosco.cyberkiosco_springboot.entity.Usuario;
import com.cyberkiosco.cyberkiosco_springboot.entity.auxiliar.ManejadorImgs;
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
    
    
    @GetMapping("/miCuenta") 
    public String verSeccionMiCuenta (
            HttpSession sesion,
            Model model
        ) {
        
        Usuario usr = (Usuario) sesion.getAttribute("usrLogueado");
        Perfil perfil = perfilService.encontrarPorUsuario(usr);
        
        model.addAttribute(perfil);
        
        
        return "miCuenta";
    }
    
    
    @PostMapping("/miCuenta/cambiar_foto")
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
            
            ManejadorImgs manejardorImgs = new ManejadorImgs();
            
            manejardorImgs.guardarImagen(foto, direccion, nombreArchivo);
            
            nombreArchivo = manejardorImgs.colocarExtencion(foto, nombreArchivo);

            perfil.setFoto(nombreArchivo);
            perfilService.guardar(perfil);
        }

        return "redirect:/productos";
    }
    
}
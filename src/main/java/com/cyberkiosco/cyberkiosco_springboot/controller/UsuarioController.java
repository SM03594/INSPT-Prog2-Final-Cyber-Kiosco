
package com.cyberkiosco.cyberkiosco_springboot.controller;


import com.cyberkiosco.cyberkiosco_springboot.entity.Usuario;
import com.cyberkiosco.cyberkiosco_springboot.entity.exceptions.MailYaRegistadoException;
import com.cyberkiosco.cyberkiosco_springboot.security.AutenticadorManual;
import com.cyberkiosco.cyberkiosco_springboot.service.UsuarioPerfilService;
import com.cyberkiosco.cyberkiosco_springboot.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
public class UsuarioController {
    
    @Autowired
    UsuarioService usrService;
    
    @Autowired
    UsuarioPerfilService usuarioPerfilService;
    
    @Autowired
    AutenticadorManual autenticadorManual;
    
    
    @GetMapping("/usuario/login")
    public String loginPage(HttpSession session, Model model) {

        Object mensajeError = session.getAttribute("mensajeError");

        if (mensajeError != null) {
            model.addAttribute("mensajeError", mensajeError);
            session.removeAttribute("mensajeError"); //evitar que se muestre en la proxima pagina
        }

        return "login";
    }
    
    
    @GetMapping("/usuario/registrar")
    public String registrarPage (Model model) {
        Usuario usrNuevo = new Usuario();
        model.addAttribute("usrNuevo", usrNuevo);
        
        return "registrarUsr";
    }
    
    
    @PostMapping("/usuario/registrar/envioDatos")
    public String registrarUsuario (
            @ModelAttribute("usrNuevo") Usuario usrNuevo,
            @RequestParam String nombrePerfil,
            HttpSession session,
            RedirectAttributes redirectAttributes
        )  {
        String redireccion = "redirect:/usuario/registrar";
        String mensajeError = null;
        Usuario usuario;
        boolean usrEsAdmin;
       
        try {
            
            usuario = usuarioPerfilService.crearGuardarUsuarioConsumidorConPerfil(usrNuevo, nombrePerfil);
            usrEsAdmin = this.usrService.verifStatusAdmin(usuario.getId());
            
            session.setAttribute("usrLogueado", usuario);
            session.setAttribute("usrEsAdmin", usrEsAdmin);
            
            autenticadorManual.autenticarUsuario(usuario.getMail(), session); //autentica al usuario automaticamente
            
            redireccion = "redirect:/productos";
            
        } catch (MailYaRegistadoException myre) {
            mensajeError = myre.getMessage();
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
    
}


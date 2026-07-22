package com.cyberkiosco.cyberkiosco_springboot.security;

import com.cyberkiosco.cyberkiosco_springboot.entity.Usuario;
import com.cyberkiosco.cyberkiosco_springboot.service.UsuarioService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;


@Component
public class LoginSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    @Autowired
    private UsuarioService usrService;

    
    public LoginSuccessHandler() {
        super.setDefaultTargetUrl("/productos"); //redirigir siempre a /productos
        super.setAlwaysUseDefaultTargetUrl(true);
    }
    
    
    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {
        
        String mail = authentication.getName();

        List<Usuario> usuarios = usrService.obtenerUsuariosPorMail(mail);
        Usuario usr = usuarios.getFirst();

        boolean usrEsAdmin = usrService.verifStatusAdmin(usr.getId());

        HttpSession session = request.getSession();
        session.setAttribute("usrLogueado", usr);
        session.setAttribute("usrEsAdmin", usrEsAdmin);

        // Extiende SavedRequestAwareAuthenticationSuccessHandler, así que
        // redirige automáticamente a defaultSuccessUrl o a la URL original
        // que el usuario intentó visitar antes de loguearse
        super.onAuthenticationSuccess(request, response, authentication);
    }
}


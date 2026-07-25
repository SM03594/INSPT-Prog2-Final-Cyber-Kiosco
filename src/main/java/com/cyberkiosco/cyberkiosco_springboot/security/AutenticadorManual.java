package com.cyberkiosco.cyberkiosco_springboot.security;

import com.cyberkiosco.cyberkiosco_springboot.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Component;

@Component
public class AutenticadorManual {

    @Autowired
    private UsuarioService usrService;

    
    public void autenticarUsuario(String mail, HttpSession session) {

        UserDetails userDetails = usrService.loadUserByUsername(mail);

        Authentication auth = new UsernamePasswordAuthenticationToken(
            userDetails,
            null, // no hace falta el password, ya se valido al crear/buscar el usuario
            userDetails.getAuthorities() //roles y permisos del usuario
        );

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);

        // Persistimos el contexto en la sesión HTTP para que Spring Security
        // reconozca al usuario como autenticado en los PRÓXIMOS requests
        session.setAttribute(
            HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
            context
        );
    }
}


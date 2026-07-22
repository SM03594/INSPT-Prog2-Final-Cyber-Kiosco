package com.cyberkiosco.cyberkiosco_springboot.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class LoginFailureHandler extends SimpleUrlAuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception
    ) throws IOException, ServletException {

        String mensajeError;

        if (exception instanceof BadCredentialsException) {
            mensajeError = "Mail o contraseña incorrectos";
        } else if (exception instanceof AuthenticationServiceException) {
            mensajeError = "Ocurrió un error al intentar iniciar sesión";
        } else {
            mensajeError = "Mail o contraseña incorrectos";
        }

        System.out.println("ERROR: " + mensajeError);

        request.getSession().setAttribute("mensajeError", mensajeError);

        response.sendRedirect("/usuario/login");
    }
}



package com.cyberkiosco.cyberkiosco_springboot.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class ErrorPageController implements ErrorController {

    @RequestMapping("/error")
    public String manejarError(HttpServletRequest request, Model model) {
        int statusCode;
        String mensaje;
        String titulo;
        
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        
        if(status != null) statusCode = Integer.parseInt(status.toString());
        else statusCode = 500; //error interno del servidor

        switch (statusCode) {
            case 404 -> {
                titulo = "Página no encontrada";
                mensaje = "La dirección a la que intentaste acceder no existe.";
            }
            case 403 -> {
                titulo = "Acceso denegado";
                mensaje = "No tenés permiso para ver esta página.";
            }
            case 500 -> {
                titulo = "Ocurrió un error";
                mensaje = "Algo salió mal. Intentá nuevamente más tarde.";
            }
            default -> {
                titulo = "Ocurrió un error";
                mensaje = "Algo salió mal. Intentá nuevamente más tarde.";
            }
        }

        model.addAttribute("statusCode", statusCode);
        model.addAttribute("titulo", titulo);
        model.addAttribute("mensaje", mensaje);

        return "error";
    }
}


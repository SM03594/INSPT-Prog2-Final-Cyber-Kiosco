package com.cyberkiosco.cyberkiosco_springboot.entity.exceptions;

public class UsuarioNoExisteException extends RuntimeException {
    public UsuarioNoExisteException(String mensaje) {
        super(mensaje);
    }
}

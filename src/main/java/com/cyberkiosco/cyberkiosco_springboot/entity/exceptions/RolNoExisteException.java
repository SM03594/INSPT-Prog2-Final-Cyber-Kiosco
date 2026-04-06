package com.cyberkiosco.cyberkiosco_springboot.entity.exceptions;

public class RolNoExisteException extends RuntimeException {
    public RolNoExisteException(String mensaje) {
        super(mensaje);
    }
}
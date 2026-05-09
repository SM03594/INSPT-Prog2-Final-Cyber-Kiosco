package com.cyberkiosco.cyberkiosco_springboot.entity.exceptions;

public class ProductoNoExisteException extends RuntimeException {
    public ProductoNoExisteException(String mensaje) {
        super(mensaje);
    }
}

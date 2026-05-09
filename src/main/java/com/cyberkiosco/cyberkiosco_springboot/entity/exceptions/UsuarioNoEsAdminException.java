package com.cyberkiosco.cyberkiosco_springboot.entity.exceptions;

public class UsuarioNoEsAdminException extends RuntimeException {
    public UsuarioNoEsAdminException(String mensaje) {
        super(mensaje);
    }
}

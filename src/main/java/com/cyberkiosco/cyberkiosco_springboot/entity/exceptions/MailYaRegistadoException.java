package com.cyberkiosco.cyberkiosco_springboot.entity.exceptions;

public class MailYaRegistadoException extends RuntimeException {
    public MailYaRegistadoException(String mail) {
        super("El mail ya esta registrado: " + mail);
    }
}

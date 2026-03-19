package com.cyberkiosco.cyberkiosco_springboot.entity.exceptions;

import java.util.List;

public class FormatoArchivoIncorrectoException extends RuntimeException {
    public FormatoArchivoIncorrectoException(
            String formatoErroneo, List<String> formatosAceptados
    ) {
        super("El formato: " + formatoErroneo +
          " no es aceptado.\nLos formatos aceptados son: " +
          String.join(", ", formatosAceptados) + "."
        );
    }
}

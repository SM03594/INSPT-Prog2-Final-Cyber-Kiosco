package com.cyberkiosco.cyberkiosco_springboot.entity.exceptions;

import java.util.List;

public class FormatoArchivoIncorrecto extends RuntimeException {
    public FormatoArchivoIncorrecto(
            String formatoErroneo, List<String> formatosAceptados
    ) {
        super("El formato: " + formatoErroneo +
          " no es aceptado.\nLos formatos aceptados son: " +
          String.join(", ", formatosAceptados) + "."
        );
    }
}

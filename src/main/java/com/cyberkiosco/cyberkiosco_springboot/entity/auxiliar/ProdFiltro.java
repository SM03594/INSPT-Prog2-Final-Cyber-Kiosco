
package com.cyberkiosco.cyberkiosco_springboot.entity.auxiliar;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProdFiltro {
    
    private String nombre;
    private List<Long> categorias;
    private List<Long> marcas;
    
}

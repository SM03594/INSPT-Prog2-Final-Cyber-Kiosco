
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
    private boolean ocultarSinStock = true;
    
    /*
    public boolean estaVacio() {
        boolean nombreVacio = (this.nombre == null) || this.nombre.isBlank();
        boolean categoriasVacio = (this.categorias == null) || this.categorias.isEmpty();
        boolean marcasVacio = (this.marcas == null) || this.marcas.isEmpty();
        
        return nombreVacio && categoriasVacio && marcasVacio;
    }
    */

    public boolean getOcultarSinStock() {
        return this.ocultarSinStock;
    }
    
    
}

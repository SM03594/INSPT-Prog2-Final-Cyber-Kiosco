package com.cyberkiosco.cyberkiosco_springboot.entity.auxiliar;

import com.cyberkiosco.cyberkiosco_springboot.entity.Producto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.cyberkiosco.cyberkiosco_springboot.entity.interfaces.GestionStock;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProdFormContainer implements GestionStock {

    private Long id;
    private String nombre;
    private String descripcion;
    private Double precio;
    private int stock;
    private String imagen;
    private Long categoria;
    private Long marca;


    public static ProdFormContainer desdeProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser null.");
        }

        ProdFormContainer form = new ProdFormContainer();
        
        form.setId(producto.getId());
        form.setNombre(producto.getNombre());
        form.setDescripcion(producto.getDescripcion());
        form.setPrecio(producto.getPrecio());
        form.setStock(producto.getStock());
        form.setImagen(producto.getImagen());
        form.setCategoria(producto.getCategoria() != null ? producto.getCategoria().getId() : null);
        form.setMarca(producto.getMarca() != null ? producto.getMarca().getId() : null);

        return form;
    }


    public void actualizarDatosFormulario(
            String nombre,
            String descripcion,
            Long categoria,
            Long marca,
            Double precio
        ) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.marca = marca;
        this.precio = precio;
    }

    
    public boolean tieneId() {
        return (this.id != null);
    }

    
    public boolean correspondeAProducto(Long idProd) {
        return  this.tieneId() &&
                idProd != null &&
                this.id.equals(idProd);
    }
}

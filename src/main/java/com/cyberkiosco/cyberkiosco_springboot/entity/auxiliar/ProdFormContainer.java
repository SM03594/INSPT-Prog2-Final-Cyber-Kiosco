package com.cyberkiosco.cyberkiosco_springboot.entity.auxiliar;

import com.cyberkiosco.cyberkiosco_springboot.entity.Producto;
import com.cyberkiosco.cyberkiosco_springboot.entity.exceptions.StockInsuficienteException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProdFormContainer {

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

    
    public void agregarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a sumar al stock debe ser mayor a cero.");
        }
        this.stock += cantidad;
    }


    public void restarStock(int cantidad) {
        int stockRestante;

        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a restar al stock debe ser mayor a cero.");
        } else {
            stockRestante = this.stock - cantidad;

            if (stockRestante < 0) {
                throw new StockInsuficienteException("No se puede restar una cantidad mayor al stock de la que este tiene.");
            }
        }

        this.stock = stockRestante;
    }


    public void ejecutarAccionStock(AccionAritmetica accionStock, Integer cantidad) {
        if (accionStock == null) {
            throw new IllegalArgumentException("La accion de stock es null.");
        }
        if (cantidad == null) {
            throw new IllegalArgumentException("El stock a " + accionStock.name() + " es null.");
        }

        switch (accionStock) {
            case AccionAritmetica.SUMAR -> this.agregarStock(cantidad);
            case AccionAritmetica.RESTAR -> this.restarStock(cantidad);
            default -> throw new IllegalArgumentException("Esa accion no existe.");
        }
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

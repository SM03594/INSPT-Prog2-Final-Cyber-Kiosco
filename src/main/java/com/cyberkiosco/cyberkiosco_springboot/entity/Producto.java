
package com.cyberkiosco.cyberkiosco_springboot.entity;

import com.cyberkiosco.cyberkiosco_springboot.entity.auxiliar.Validacion;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import com.cyberkiosco.cyberkiosco_springboot.entity.interfaces.GestionStock;



@Entity
@Getter
@NoArgsConstructor 
@AllArgsConstructor
public class Producto implements GestionStock {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Long id;
    private String nombre;
    private int stock;
    private double precio;
    private String imagen;
    private String descripcion;
    
    @ManyToOne
    @JoinColumn(name = "id_marca")
    private Marca marca;  
    
    @ManyToOne
    @JoinColumn(name = "id_categoria")
    private Categoria categoria;
    
    
    public void setNombre(String nombre) {
        // .trim() elimina los espacios en blanco al principio y al final del string
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacio.");
        }
        this.nombre = nombre;
    }
    
    
    @Override
    public void setStock (int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser menor a cero.");
        }
        this.stock = stock;
    }
    
    
    public void setPrecio (double precio) {
        if (precio < 0) {
            throw new IllegalArgumentException("El precio no puede ser menor a cero.");
        }
        this.precio = precio;
    }
    
    
    public void setImagen(String imagen) {
        if (imagen == null || imagen.trim().isEmpty()) {
            throw new IllegalArgumentException("El path a la imagen no puede estar vacio.");
        }
        this.imagen = imagen;
    }

    
    public void setId(long id) {
        if (id < 0) {
            throw new IllegalArgumentException("El id_producto no puede ser menor a cero.");
        }
        this.id = id;
    }

    
    public void setMarca(Marca marca) {
        Validacion.validarNotNull(marca, "Marca");
        this.marca = marca;
    }
    
    
    public void setCategoria(Categoria categoria) {
        Validacion.validarNotNull(categoria, "Categoria");
        this.categoria = categoria;
    }

    
    @Override
    public String toString() {
        return "Producto{" + "id=" + id + ", nombre=" + nombre + ", stock=" + stock + ", precio=" + precio + ", imagen=" + imagen + ", marca=" + marca + ", categoria=" + categoria + '}';
    }

    
    public void setDescripcion(String descripcion) {
        Validacion.validarString(descripcion, "descripcion de producto");
        this.descripcion = descripcion;
    }
    
    
    public boolean tieneId() {
        return (this.id != null);
    }

    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final Producto other = (Producto) obj;
        if (this.stock != other.stock) {
            return false;
        }
        if (Double.doubleToLongBits(this.precio) != Double.doubleToLongBits(other.precio)) {
            return false;
        }
        if (!Objects.equals(this.nombre, other.nombre)) {
            return false;
        }
        if (!Objects.equals(this.imagen, other.imagen)) {
            return false;
        }
        if (!Objects.equals(this.descripcion, other.descripcion)) {
            return false;
        }
        if (!Objects.equals(this.id, other.id)) {
            return false;
        }
        if (!Objects.equals(this.marca, other.marca)) {
            return false;
        }
        return Objects.equals(this.categoria, other.categoria);
    }

    @Override
    public int hashCode() {
        int hash = 7;
        hash = 53 * hash + Objects.hashCode(this.id);
        hash = 53 * hash + Objects.hashCode(this.nombre);
        hash = 53 * hash + this.stock;
        hash = 53 * hash + (int) (Double.doubleToLongBits(this.precio) ^ (Double.doubleToLongBits(this.precio) >>> 32));
        hash = 53 * hash + Objects.hashCode(this.imagen);
        hash = 53 * hash + Objects.hashCode(this.descripcion);
        hash = 53 * hash + Objects.hashCode(this.marca);
        hash = 53 * hash + Objects.hashCode(this.categoria);
        return hash;
    }
    
    
}

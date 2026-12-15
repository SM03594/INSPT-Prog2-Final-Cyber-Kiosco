
package com.cyberkiosco.cyberkiosco_springboot.repository;

import com.cyberkiosco.cyberkiosco_springboot.entity.Categoria;
import com.cyberkiosco.cyberkiosco_springboot.entity.Marca;
import com.cyberkiosco.cyberkiosco_springboot.entity.Producto;
import com.cyberkiosco.cyberkiosco_springboot.entity.auxiliar.ProdFiltro;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;


@Repository
public interface ProductoRepository extends 
        JpaRepository<Producto, Long>,
        JpaSpecificationExecutor<Producto> 
{
    
    Page<Producto> findByMarca(Marca marca, Pageable pageable);
    List<Producto> findByMarca(Marca marca);
    Page<Producto> findByCategoria(Categoria categoria, Pageable pageable);
    List<Producto> findByCategoria(Categoria categoria);
    List<Producto> findByNombreLikeIgnoreCase(String nombre);
    Page<Producto> findByNombreLikeIgnoreCase(String nombre, Pageable pageable);
    
    
    /*
        Especificaciones para consulta dinamica de buscador de productos
        root = Root<Producto> root (entidad de la consulta)
        query = consulta en su conjunto
        builder = constructor de la consulta
        
    */
    
    public static Specification<Producto> specNombre(String nombre) {
        return (root, query, builder) -> 
                builder.like(
                        builder.lower(root.get("nombre")),
                        "%" + nombre.toLowerCase().trim() + "%");
    }
    
    
    public static Specification<Producto> specCategorias(List<Long> categorias) {
        return (root, query, builder) -> 
                root.join("categoria").get("id").in(categorias);
    }
    
    
    public static Specification<Producto> specMarcas(List<Long> marcas) {
        return (root, query, builder) -> 
                root.join("marca").get("id").in(marcas);
    }
    
    
    public static Specification<Producto> specStockMayorACero() {
        return (root, query, builder) ->
                builder.greaterThan(root.get("stock"), 0);
    }
    
    public static Specification<Producto> specProdFiltro(ProdFiltro filtro) {
        
        //para poder agregarle las demas especificaciones
        //por si solo da a todo TRUE
        Specification<Producto> spec = Specification.allOf();

        if (filtro.getNombre() != null && !filtro.getNombre().isBlank()) {
            System.out.println("%%%%%%%%%%%%%%%%");
            spec = spec.and(specNombre(filtro.getNombre()));
        }

        if (filtro.getCategorias() != null && !filtro.getCategorias().isEmpty()) {
            spec = spec.and(specCategorias(filtro.getCategorias()));
        }

        if (filtro.getMarcas() != null && !filtro.getMarcas().isEmpty()) {
            spec = spec.and(specMarcas(filtro.getMarcas()));
        }
        
        if(filtro.getOcultarSinStock()) {
            spec = spec.and(specStockMayorACero());
        }

        
        return spec;
    }
    
}

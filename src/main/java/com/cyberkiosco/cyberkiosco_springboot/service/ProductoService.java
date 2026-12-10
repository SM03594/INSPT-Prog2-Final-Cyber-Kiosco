
package com.cyberkiosco.cyberkiosco_springboot.service;

import com.cyberkiosco.cyberkiosco_springboot.entity.Categoria;
import com.cyberkiosco.cyberkiosco_springboot.entity.Marca;
import com.cyberkiosco.cyberkiosco_springboot.entity.Producto;
import com.cyberkiosco.cyberkiosco_springboot.entity.auxiliar.AccionAritmetica;
import com.cyberkiosco.cyberkiosco_springboot.entity.auxiliar.ManejadorImgs;
import com.cyberkiosco.cyberkiosco_springboot.entity.auxiliar.ProdFiltro;
import com.cyberkiosco.cyberkiosco_springboot.entity.auxiliar.ProdFormContainer;
import com.cyberkiosco.cyberkiosco_springboot.entity.auxiliar.Validacion;
import com.cyberkiosco.cyberkiosco_springboot.entity.exceptions.ProductoNoExisteException;
import com.cyberkiosco.cyberkiosco_springboot.repository.ProductoRepository;
import java.io.IOException;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;


@Service
public class ProductoService {
    
    @Autowired
    private ProductoRepository productoRepository;
    
    @Autowired
    private MarcaService marcaService;
    
    @Autowired
    private CategoriaService categoriaService;
    
    
    public Page<Producto> obtenerTodosLosProductos(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        return obtenerTodosLosProductos(pageable);
    }
    
    
    public Page<Producto> obtenerTodosLosProductos(Pageable pageable){
        return this.productoRepository.findAll(pageable);
    }
    
    
    public List<Producto> obtenerTodosLosProductos() {
        return this.productoRepository.findAll();
    }
    
    
    public Producto encontrarPorId(long id) {
        return productoRepository.findById(id).orElse(null);
    }
    
    
    public boolean existePorId(long id) {
        return productoRepository.existsById(id);
    }
    
    
    public void guardarProducto(Producto producto) {
        productoRepository.save(producto); //guarda y actualiza si ya existe
        // si se elimina un producto y se ingresa uno con la misma id da error !!!
    }
    
    
    public Producto guardarDevolverProducto(Producto producto) {
        return productoRepository.save(producto);
    }
    
    
    public void eliminarProductoPorId(long id) {
        productoRepository.deleteById(id);
    }
    
    
    public long contarProductos() {
        return productoRepository.count();
    }
    
    
    public void guardarListaProductos(List<Producto> listaProductos) {
        productoRepository.saveAll(listaProductos);
    }
    
    
    public Page<Producto> obtenerProductosPorMarca(Marca marca, int page, int size) {
        Validacion.validarNotNull(marca, "Marca");
        Pageable pageable = PageRequest.of(page, size, Sort.by("id"));
        return this.obtenerProductosPorMarca(marca, pageable);
    }

    
    public Page<Producto> obtenerProductosPorMarca(Marca marca, Pageable pageable){
        return this.productoRepository.findByMarca(marca, pageable);
    }
    
    
    public List<Producto> obtenerProductosPorMarca(Marca marca){
        return this.productoRepository.findByMarca(marca);
    }
    
    
    public Page<Producto> obtenerProductosPorCategoria(Categoria categoria, Pageable pageable){
        return this.productoRepository.findByCategoria(categoria, pageable);
    }
    
    
    public List<Producto> obtenerProductosPorCategoria(Categoria categoria){
        return this.productoRepository.findByCategoria(categoria);
    }

    
    public List<Producto> obetenerProductosQueContinienen(String nombre){
        return this.productoRepository.findByNombreLikeIgnoreCase("%" + nombre + "%");
    }
    
    
    public Page<Producto> obetenerProductosQueContinienen(String nombre, Pageable pageable){
        return this.productoRepository.findByNombreLikeIgnoreCase("%" + nombre + "%", pageable);
    }
    
    
    public Page<Producto> obetenerProductosQueContinienen(String nombre, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        return obetenerProductosQueContinienen(nombre, pageable);
    }
    
    
    public Page<Producto> obtenerProductosPorMarca_Id(Long id_marca,int page, int size) {
        Marca marca = marcaService.encontrarPorId(id_marca);
        Pageable pageable = PageRequest.of(page, size, Sort.by("id"));
        return this.obtenerProductosPorMarca(marca, pageable);
    }
    
    
    public List<Producto> obtenerProductosPorMarca_Id(Long id_marca) {
        Marca marca = marcaService.encontrarPorId(id_marca);
        return this.obtenerProductosPorMarca(marca);
    }
    
    
    public Page<Producto> obtenerProductosPorCategoria(Categoria categoria, int page, int size) {
        Validacion.validarNotNull(categoria, "Categoria");
        Pageable pageable = PageRequest.of(page, size, Sort.by("id"));
        return productoRepository.findByCategoria(categoria,pageable);
    }
    
    
    public Page<Producto> obtenerProductosPorCategoria_Id(Long id_categoria, int page, int size) {
        Categoria categoria = categoriaService.encontrarPorId(id_categoria);
        Pageable pageable = PageRequest.of(page, size, Sort.by("id"));
        return productoRepository.findByCategoria(categoria,pageable);
    }
    
    
    public List<Producto> obtenerProductosPorCategoria_Id(Long id_categoria) {
        Categoria categoria = categoriaService.encontrarPorId(id_categoria);
        return this.obtenerProductosPorCategoria(categoria);
    }
    
    
    public Page<Producto> findByProdFiltro(ProdFiltro filtro, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id"));
        return findByProdFiltro(filtro, pageable);
    }
    
    
    public Page<Producto> findByProdFiltro(ProdFiltro filtro, Pageable pageable) {
        Specification specProdFiltro;
        Page<Producto> resultado;
        
        if(filtro != null) {
            specProdFiltro = ProductoRepository.specProdFiltro(filtro);
            resultado = productoRepository.findAll(specProdFiltro, pageable);
        } else {
            resultado = this.obtenerTodosLosProductos(pageable);
        }
        
        return resultado;
    }
    
    
    public List<Producto> findByProdFiltro(ProdFiltro filtro) {
        Specification specProdFiltro;
        List<Producto> resultado;
        
        if(filtro != null) {
            specProdFiltro = ProductoRepository.specProdFiltro(filtro);
            resultado = productoRepository.findAll(specProdFiltro);
        } else {
            resultado = this.obtenerTodosLosProductos();
        }
        
        return resultado;
    }
   
    
    public Producto crearProducto(
            String nombre, 
            int stock, 
            double precio, 
            String descripcion,
            Marca marca,
            Categoria categoria
        ) {
        
        Producto prod = new Producto();
        
        prod.setNombre(nombre);
        prod.setStock(stock);
        prod.setPrecio(precio);
        prod.setDescripcion(descripcion);
        prod.setMarca(marca);
        prod.setCategoria(categoria);
        
        return prod;
    }
    
     public Producto crearProducto(Producto prodContainer) {
        return this.crearProducto(
                prodContainer.getNombre(),
                prodContainer.getStock(),
                prodContainer.getPrecio(),
                prodContainer.getDescripcion(),
                prodContainer.getMarca(),
                prodContainer.getCategoria()
            );
    }
    
    
    public void crearGuardarProducto(
            String nombre, 
            int stock, 
            double precio,
            String descripcion,
            Marca marca,
            Categoria categoria
        ) {
        
        Producto prod = this.crearProducto(
                nombre, 
                stock, 
                precio, 
                descripcion,
                marca,
                categoria
            );
        
        this.guardarProducto(prod);
    }
    
    
    public void crearGuardarProducto(Producto prodContainer) {
        this.crearGuardarProducto(
                prodContainer.getNombre(), 
                prodContainer.getStock(), 
                prodContainer.getPrecio(), 
                prodContainer.getDescripcion(),
                prodContainer.getMarca(),
                prodContainer.getCategoria()
        );
    }
    
        
    public void cambiarImagenProducto(Producto producto, MultipartFile imagen) throws IOException {
        ManejadorImgs manejardorImgs = new ManejadorImgs();
        String nombreArchivoImg = "idProd-" + producto.getId();
        String direccion = "src/main/resources/static/images/productos/";
            
        manejardorImgs.guardarImagen(imagen, direccion, nombreArchivoImg);

        nombreArchivoImg = manejardorImgs.colocarExtencion(imagen, nombreArchivoImg);

        producto.setImagen(nombreArchivoImg);
        this.guardarProducto(producto);
    }
    
    
    public void cambiarImagenProducto(Long idProducto, MultipartFile imagen) throws IOException {
        Producto prod = this.encontrarPorId(idProducto);
        this.cambiarImagenProducto(prod, imagen);
    }
    
    
    public void crearGuardarProductoConImg(Producto prodContainer, MultipartFile imagen) throws IOException {
        Producto prod = this.crearProducto(prodContainer);
        //para que lo devuelva con id asignada
        prod = this.guardarDevolverProducto(prod);
        
        this.cambiarImagenProducto(prod.getId(), imagen);
    }
    
    
    public boolean esProdContainerDeProdCorrecto(Producto prodOrig, Producto prodContainer) {
        boolean result = false;
        
        if(
            prodContainer.tieneId() && 
            prodContainer.getId().equals(prodOrig.getId())
          ) {
            result = true;
        }
        
        return result;
    }
    
    
    public void modificarGuardarProducto(Producto prodContainer) {
        Producto prodOrig;
        
        if(!prodContainer.tieneId()) 
            throw new IllegalArgumentException (
                "El prodContainer no tiene id."
            );
        
        prodOrig = this.encontrarPorId(prodContainer.getId());
        
        if(prodOrig == null) 
            throw new ProductoNoExisteException (
                "El producto a modificar con id:" +
                prodContainer.getId() +
                " no existe."
            );
        
        
        this.guardarProducto(prodContainer);
    }
    
    
    public void modificarGuardarProductoConImg(Producto prodContainer, MultipartFile imagen) throws IOException {
        this.modificarGuardarProducto(prodContainer);
        this.cambiarImagenProducto(prodContainer.getId(), imagen);
    }


    public Producto construirProductoDesdeForm(ProdFormContainer form) {
        Categoria categoria;
        Producto prod;
        Marca marca;

        if(form == null) {
            throw new IllegalArgumentException("El formulario de producto no puede ser null.");
        }

        if(form.getPrecio() == null) {
            throw new IllegalArgumentException("El precio del producto no puede estar vacio.");
        }

        categoria = (form.getCategoria() != null)
                ? this.categoriaService.encontrarPorId(form.getCategoria())
                : null;
        marca = (form.getMarca() != null)
                ? this.marcaService.encontrarPorId(form.getMarca())
                : null;

        prod = this.crearProducto(
                form.getNombre(),
                form.getStock(),
                form.getPrecio(),
                form.getDescripcion(),
                marca,
                categoria
            );
        
        return prod;
    }


    public Producto aplicarFormAProducto(ProdFormContainer form, Long id) {
        Producto prod;
        Categoria categoria;
        Marca marca;

        if(form == null) {
            throw new IllegalArgumentException("El formulario de producto no puede ser null.");
        }

        if(id == null) {
            throw new IllegalArgumentException("El id del producto a modificar no puede ser null.");
        }

        prod = this.encontrarPorId(id);
        if(prod == null) {
            throw new ProductoNoExisteException("El producto a modificar con id:" + id + " no existe.");
        }

        if(form.getPrecio() == null) {
            throw new IllegalArgumentException("El precio del producto no puede estar vacio.");
        }

        categoria = (form.getCategoria() != null)
                ? this.categoriaService.encontrarPorId(form.getCategoria())
                : null;
        
        marca = (form.getMarca() != null)
                ? this.marcaService.encontrarPorId(form.getMarca())
                : null;

        prod.setNombre(form.getNombre());
        prod.setDescripcion(form.getDescripcion());
        prod.setPrecio(form.getPrecio());
        prod.setStock(form.getStock());
        prod.setCategoria(categoria);
        prod.setMarca(marca);

        return prod;
    }


    public void crearGuardarProducto(ProdFormContainer form) {
        Producto prod = this.construirProductoDesdeForm(form);
        this.guardarProducto(prod);
    }


    public void crearGuardarProductoConImg(ProdFormContainer form, MultipartFile imagen) throws IOException {
        Producto prod = this.construirProductoDesdeForm(form);
        //para que lo devuelva con id asignada
        prod = this.guardarDevolverProducto(prod);

        this.cambiarImagenProducto(prod.getId(), imagen);
    }


    public void modificarGuardarProducto(ProdFormContainer form, Long id) {
        Producto prod = this.aplicarFormAProducto(form, id);
        this.guardarProducto(prod);
    }


    public void modificarGuardarProductoConImg(ProdFormContainer form, Long id, MultipartFile imagen) throws IOException {
        this.modificarGuardarProducto(form, id);
        this.cambiarImagenProducto(id, imagen);
    }
    
            
    public void modificarGuardarProductoConStockDeBDD(ProdFormContainer form, Long id) {
        Producto prod;
        
        if(id == null) 
            throw new IllegalArgumentException("El id del producto es null.");
       
        prod = this.encontrarPorId(id);
        
        if(prod == null) 
            throw new IllegalArgumentException("No existe producto con ese id.");
        
        form.setStock(prod.getStock());
        
        this.modificarGuardarProducto(form, id);
    }
    
    
    public void modificarGuardarProductoConImgConStockDeBDD(
            ProdFormContainer form, 
            Long id, 
            MultipartFile imagen
    ) throws IOException {
        
        this.modificarGuardarProductoConStockDeBDD(form, id);
        this.cambiarImagenProducto(id, imagen);
    }
    
    
        public int ejecutarAccionStockEnProductoYDevolverNuevoStock(Long id, AccionAritmetica accion, int cantidad) {
        Producto prod;
        
        if(id == null) {
            throw new IllegalArgumentException("El id del producto es null.");
        }
        
        prod = this.encontrarPorId(id);
        
        if(prod == null) 
            throw new IllegalArgumentException("No existe producto con ese id.");
        
        prod.ejecutarAccionStock(accion, cantidad);
        
        prod = this.guardarDevolverProducto(prod);

        return prod.getStock();
    }
    
}


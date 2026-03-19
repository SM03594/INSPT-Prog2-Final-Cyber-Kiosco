package com.cyberkiosco.cyberkiosco_springboot.entity.auxiliar;

import com.cyberkiosco.cyberkiosco_springboot.entity.exceptions.FormatoArchivoIncorrectoException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;


public class ManejadorImgs {
    
    private final List<String> formatosAceptados = List.of(
        "image/png",
        "image/jpg",
        "image/jpeg"
    );
    
    
    public void validarFormato (MultipartFile archivo) {
        String formatoArch = archivo.getContentType();
        
        if(!formatosAceptados.contains(formatoArch)) {
            throw new FormatoArchivoIncorrectoException(formatoArch, formatosAceptados);
        }
    }
    
    
    public void verificarContenido (MultipartFile archivo) {
        if(archivo.isEmpty()) {
            throw new IllegalArgumentException("No se envio ningun archivo");
        }
    }
    
    public String colocarExtencion (MultipartFile archivo, String nombre) {
        int indice = archivo.getContentType().lastIndexOf("/") + 1;
        String extencion = archivo.getContentType().substring(indice);
        
        nombre = nombre + "." + extencion;
        
        return nombre;
    }
    
    public void guardarImagen ( 
            MultipartFile archivo, 
            String direccion, 
            String nombreArch) 
        throws IOException {
        
        verificarContenido(archivo);
        validarFormato(archivo);
        
        nombreArch = this.colocarExtencion(archivo, nombreArch);
        
        Path ruta = Paths.get(direccion, nombreArch);
        Files.copy(archivo.getInputStream(), ruta, StandardCopyOption.REPLACE_EXISTING);
    }
    
}

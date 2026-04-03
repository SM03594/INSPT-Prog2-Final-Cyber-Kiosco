
package com.cyberkiosco.cyberkiosco_springboot.service;

import com.cyberkiosco.cyberkiosco_springboot.entity.Perfil;
import com.cyberkiosco.cyberkiosco_springboot.entity.Usuario;
import com.cyberkiosco.cyberkiosco_springboot.entity.auxiliar.ManejadorImgs;
import com.cyberkiosco.cyberkiosco_springboot.repository.PerfilRepository;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class PerfilService {
    
    @Autowired
    private PerfilRepository perfilRepository;
    
    @Autowired
    private UsuarioService usuarioService;
    
    
    public List<Perfil> obtenerTodos() {
        return perfilRepository.findAll();
    }
    
    
    public Perfil encontrarPorId(long id) {
        return perfilRepository.findById(id).orElse(null);
    }
    
    
    public boolean existePorId(long id) {
        return perfilRepository.existsById(id);
    }
    
    
    public void eliminarPorId(long id) {
        perfilRepository.deleteById(id);
    }
    
    
    public long contar() {
        return perfilRepository.count();
    }
    
    
    public Perfil encontrarPorId_usuario(long id_usuario) {
        Usuario usr = usuarioService.encontrarPorId(id_usuario);
        
        if(usr == null) {
            throw new IllegalArgumentException("El usuario cuyo perfil hay que buscar no existe.");
        }
        
        return encontrarPorUsuario(usr);
    }
    
    
    public Perfil encontrarPorUsuario(Usuario usr) {
        Optional perfil = perfilRepository.findByUsuario(usr);
        
        if(perfil.isEmpty()) {
            throw new IllegalArgumentException("El perfil a buscar no existe.");
        }

        return (Perfil) perfil.get();
    }
    
    
    public Perfil crearPerfil(Usuario usr, String nombre, String foto) {
        Perfil perfil = new Perfil();
        perfil.setUsuario(usr);
        perfil.setNombre(nombre);
        perfil.setFoto(foto);
            
        return perfil;
    }
    
    
    public Perfil crearPerfil(Usuario usr, String nombre) {
        return this.crearPerfil(usr, nombre, null);
    }
    
    
    public void guardar(Perfil perfil) {
        perfilRepository.save(perfil);
    }
    
    
    public void guardar(Usuario usr, String nombre, String foto) {
        this.guardar(this.crearPerfil(usr, nombre, foto));
    }
    
    
    public void guardar(Usuario usr, String nombre) {
        this.guardar(usr, nombre, null);
    }
    
    
    public void cambiarFotoPerfil(Perfil perfil, MultipartFile foto) throws IOException {
        ManejadorImgs manejardorImgs = new ManejadorImgs();
        String nombreArchivo = "fp_" + perfil.getId();
        String direccion = "src/main/resources/static/images/fotos-perfil/";
            
        manejardorImgs.guardarImagen(foto, direccion, nombreArchivo);

        nombreArchivo = manejardorImgs.colocarExtencion(foto, nombreArchivo);

        perfil.setFoto(nombreArchivo);
        this.guardar(perfil);
    }
    
}


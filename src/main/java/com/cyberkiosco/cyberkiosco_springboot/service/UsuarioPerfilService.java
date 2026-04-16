
package com.cyberkiosco.cyberkiosco_springboot.service;

import com.cyberkiosco.cyberkiosco_springboot.entity.Perfil;
import com.cyberkiosco.cyberkiosco_springboot.entity.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UsuarioPerfilService {
    
    @Autowired
    private UsuarioService usuarioService;
    
    @Autowired
    private PerfilService perfilService;
    
    
    public Perfil encontrarPerfilPorId_usuario(long id_usuario) {
        Usuario usr = usuarioService.encontrarPorId(id_usuario);
        
        if(usr == null) {
            throw new IllegalArgumentException("El usuario cuyo perfil hay que buscar no existe.");
        }
        
        return perfilService.encontrarPorUsuario(usr);
    }
    
    
    public Usuario crearGuardarUsuarioConsumidorConPerfil(Usuario usrNuevo, String nombrePerfil) {
        Usuario usr = usuarioService.crearUsuarioConsumidor(usrNuevo);
        Perfil perfil = perfilService.crearPerfil(usr, nombrePerfil);
        
        usuarioService.guardar(usr);
        perfilService.guardar(perfil);
        
        return usr;
    }
    
}

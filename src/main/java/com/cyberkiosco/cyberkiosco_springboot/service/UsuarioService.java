
package com.cyberkiosco.cyberkiosco_springboot.service;

import com.cyberkiosco.cyberkiosco_springboot.entity.Rol;
import com.cyberkiosco.cyberkiosco_springboot.entity.Usuario;
import com.cyberkiosco.cyberkiosco_springboot.entity.auxiliar.AccionAritmetica;
import com.cyberkiosco.cyberkiosco_springboot.entity.exceptions.MailYaRegistadoException;
import com.cyberkiosco.cyberkiosco_springboot.entity.exceptions.UsuarioNoExisteException;
import com.cyberkiosco.cyberkiosco_springboot.repository.UsuarioRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
public class UsuarioService implements UserDetailsService {
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private RolService rolService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    
    public List<Usuario> obtenerTodos() {
        return usuarioRepository.findAll();
    }
    
    
    public Usuario encontrarPorId(long id) {
        return usuarioRepository.findById(id).orElse(null);
    }
    
    
    public boolean existePorId(long id) {
        return usuarioRepository.existsById(id);
    }
    
    
    public void guardar(Usuario usuario) {
        usuarioRepository.save(usuario); //guarda y actualiza si ya existe
    }
    
    
    public void eliminarPorId(long id) {
        usuarioRepository.deleteById(id);
    }
    
    
    public long contar() {
        return usuarioRepository.count();
    }
    
    
    public List<Usuario> obtenerUsuariosPorRol_id(Long rol_id) {
        return usuarioRepository.findByRol_Id(rol_id);
    }
    
    
    public List<Usuario> obtenerUsuariosPorRol(Rol rol) {
        return this.obtenerUsuariosPorRol_id(rol.getId());
    }
    
    
    public List<Usuario> obtenerUsuariosPorMail(String mail) {
        return usuarioRepository.findByMail(mail);
    }
    
    
    public boolean mailRepetido (String mail) {
        boolean repetido = true;
        
        List<Usuario> usuariosMismoMail = this.obtenerUsuariosPorMail(mail);
        
        if(usuariosMismoMail.isEmpty()) {
            repetido = false;
        }
        
        return repetido;
    }
    
    
    public boolean mailRepetido (Usuario usr) {
        return this.mailRepetido(usr.getMail());
    }
    
    
    public Usuario crearUsuario(String nombre, String apellido, String mail, String password, Rol rol) {
        Usuario usr = new Usuario();
        
        usr.setNombre(nombre);
        usr.setApellido(apellido);
        usr.setMail(mail);
        usr.setPassword(passwordEncoder.encode(password));
        usr.setRol(rol);
        
        if(this.mailRepetido(mail)) {
            throw new MailYaRegistadoException(mail);
        }
        
        return usr;
    }
    
    
    public Usuario crearUsuario(String nombre, String apellido, String mail, String password, Long idRol) {
        Rol rol = rolService.encontrarPorId(idRol);
        
        if(rol == null) {
            throw new IllegalArgumentException("No existe rol con id: " + idRol);
        }
        
        return this.crearUsuario(nombre, apellido, mail, password, rol);
    }
    
    
    public Usuario crearUsuarioConsumidor(String nombre, String apellido, String mail, String password) {
        Long idRolUsuarioConsumidor = 2L;
        return this.crearUsuario(nombre, apellido, mail, password, idRolUsuarioConsumidor);
    }
    
    
    public Usuario crearUsuarioConsumidor(Usuario usrNuevo) {
        
        if(usrNuevo == null) {
            throw new RuntimeException("El usuario es null");
        }
        
        return this.crearUsuarioConsumidor(
                usrNuevo.getNombre(), 
                usrNuevo.getApellido(), 
                usrNuevo.getMail(), 
                usrNuevo.getPassword()
            );
    }
    
    /*
    public Usuario buscarUsuarioLogin(String email, String password) {
        Usuario usr = this.obtenerPorMailYPassword(email, password);
        
        if(usr == null) {
            throw new RuntimeException("No existe usuario con esas credenciales");
        }
        
        return usr;
    }
    
    public Usuario obtenerPorMailYPassword(String email, String password) {
        
        Validacion.validarString(email, "email");
        Validacion.validarString(password, "password");
        
        return usuarioRepository.findByMailIgnoreCaseAndPassword(email, password);
    }
    */
    
    private Usuario buscarUsuarioUnicoPorMail(String mail) {
        List<Usuario> usuarios = this.obtenerUsuariosPorMail(mail);

        if (usuarios.isEmpty()) {
            throw new UsuarioNoExisteException("No existe usuario con mail: " + mail);
        } else if (usuarios.size() > 1) {
            throw new UsuarioNoExisteException("Existe más de un usuario con mail: " + mail);
        }

        return usuarios.getFirst();
    }
    
    
    @Override
    public UserDetails loadUserByUsername(String mail) throws UsernameNotFoundException {
        
        Usuario usuario = this.buscarUsuarioUnicoPorMail(mail);
        
        return org.springframework.security.core.userdetails.User
            .withUsername(usuario.getMail())
            .password(usuario.getPassword()) // el hash BCrypt
            .roles(usuario.getRol().getNombre().toUpperCase())
            .build();
    }
    
    
    public boolean verifStatusAdmin(Long idUsuario) {
        boolean usrEsAdmin = false;
        Usuario usr = this.encontrarPorId(idUsuario);
        Rol rolAdmin = this.rolService.encontrarPorNombre("Administrador");
        
        if(usr == null) throw new UsuarioNoExisteException("El usuario no existe");
        
        if(rolAdmin.equals(usr.getRol())){
            usrEsAdmin = true;
        }
        
        return usrEsAdmin;
    }
    
    
    public void ejecutarAccionFondos(Usuario usr, AccionAritmetica accionFondos, Double fondos) {
        
        if(this.encontrarPorId(usr.getId()) == null) throw new UsuarioNoExisteException("El usuario no existe");
        
        if(fondos == null) throw new IllegalArgumentException("Los fondos a " + accionFondos.name() + " son null.");
        
        switch(accionFondos) {
            case AccionAritmetica.SUMAR -> usr.sumarFondos(fondos);
            case AccionAritmetica.RESTAR -> usr.restarFondos(fondos);
            default -> throw new IllegalArgumentException("esa accion no existe.");
        }
        
        this.guardar(usr);
    }
    
}


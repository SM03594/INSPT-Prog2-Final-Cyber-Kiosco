
package com.cyberkiosco.cyberkiosco_springboot.service;

import com.cyberkiosco.cyberkiosco_springboot.entity.Rol;
import com.cyberkiosco.cyberkiosco_springboot.entity.Usuario;
import com.cyberkiosco.cyberkiosco_springboot.entity.auxiliar.AccionAritmetica;
import com.cyberkiosco.cyberkiosco_springboot.entity.exceptions.MailYaRegistadoException;
import com.cyberkiosco.cyberkiosco_springboot.entity.exceptions.UsuarioNoExisteException;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")  // Activa la configuración de H2
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public class UsuarioServiceTest {
    
    @Autowired
    private UsuarioService usuarioService;
    
    @Autowired
    private RolService rolService;
    
    private Usuario crearUsuarioAdminEjemplo() {
        Usuario usr = new Usuario();
        usr.setNombre("Rodrigo");
        usr.setApellido("Perez");
        usr.setMail("rodirgoPerez@email.com");
        usr.setPassword("abc123");
        usr.setFondos(8740.45);
        usr.setRol(rolService.encontrarPorId(1L)); // administrador
        
        return usr;
    }
    
    private Usuario crearUsuarioEjemplo() {
        Usuario usr = new Usuario();
        usr.setNombre("Lucia");
        usr.setApellido("Aragon");
        usr.setMail("luciaAragon@email.com");
        usr.setPassword("def456");
        usr.setFondos(12364.99);
        usr.setRol(rolService.encontrarPorId(2L)); // usuario normal
        
        return usr;
    }

    @Test
    @Order(1) //porque luego si se agregan o eliminan registros con los otros tests falla
    void testObtenerTodosLosUsuarios() {
        ArrayList<Usuario> listaUsuarios;
        listaUsuarios = (ArrayList<Usuario>) this.usuarioService.obtenerTodos();
        
        for(Usuario usr : listaUsuarios) {
            System.out.println(usr.toString());
        }
        
        assertEquals(7, listaUsuarios.size()); //en principio son 7 usuarios en total
    }
    
    @Test
    @Order(2) //porque luego si se agregan o eliminan registros con los otros tests falla
    void testContarUsuarios() {
        Long total = usuarioService.contar(); 
        
        assertEquals(7L, total);
    }
    
    @Test
    void testEncontrarPorIdExistente() {
        Usuario resultado = usuarioService.encontrarPorId(1L);
        
        assertNotNull(resultado);
    }
    
    
    @Test
    void testEncontrarPorIdNoExistente() {
        Usuario resultado = usuarioService.encontrarPorId(996L);
        
        assertNull(resultado);
    }
    
    
    @Test
    void testExistePorId() {
        Boolean resultado = usuarioService.existePorId(2L);
        
        assertTrue(resultado);
    }
    
    
    @Test
    void testNoExistePorId() {
        Boolean resultado = usuarioService.existePorId(9999L);
        
        assertFalse(resultado);
    }
    
    
    @Test
    @Order(3) //porque luego si se agregan o eliminan registros con los otros tests falla
    void testGuardarUsuario() {
        Usuario usrNuevo = this.crearUsuarioEjemplo();

        usuarioService.guardar(usrNuevo);
        
        assertTrue(usuarioService.existePorId(usrNuevo.getId()));
        assertEquals(usrNuevo, usuarioService.encontrarPorId(usrNuevo.getId()));
    }
    
    
    @Test
    @Order(4)
    void testEliminarUsuarioPorId() {
        assertTrue(usuarioService.existePorId(3L));
        
        usuarioService.eliminarPorId(3L);
        
        assertFalse(usuarioService.existePorId(3L));
    }
    
    @Test
    @Order(5)
    void testObtenerUsuariosPorRol() {
        List<Usuario> usrsAdmin;
        
        usrsAdmin = usuarioService.obtenerUsuariosPorRol_id(1L); // obtiene a los admins
        
        assertEquals(usrsAdmin.size(), 1);
        
        usuarioService.guardar(this.crearUsuarioAdminEjemplo()); // agrego un admin
        
        usrsAdmin = usuarioService.obtenerUsuariosPorRol_id(1L); // obtiene a los admins
        
        assertEquals(usrsAdmin.size(), 2);
    }
    /*
    @Test
    void testObtenerPorMailYPassword() {
        Usuario usr1, usr2;
        
        usr1 = usuarioService.obtenerPorMailYPassword("admin@example.com", "admin123");
        usr2 = usuarioService.obtenerPorMailYPassword("usuarioInexistente@email.com", "abc123");
        
        assertEquals(usr1, usuarioService.encontrarPorId(1L)); //se encontro al admin
        assertNull(usr2);
    }
    */
    
    @Test
    void testCrearUsr() {
        String nombre, apellido, mail, password;
        Long idRol;
        Usuario usr1, usr2;
        
        nombre = "Pedro";
        apellido = "Matinez";
        mail = "pedroMartinez@email.com";
        password = "pedro123";
        idRol = 1L;
        
        usr1 = this.usuarioService.crearUsuario(nombre, apellido, mail, password, idRol);
        this.usuarioService.guardar(usr1);
        
        assertEquals(this.usuarioService.obtenerUsuariosPorMail(mail).size(), 1);
        
        usr2 = this.usuarioService.obtenerUsuariosPorMail(mail).getFirst();
        
        assertEquals(usr2, usr1);
        
    }
    
    
    @Test
    void testCrearUsrConMailYaRegistrado() {
        String nombre, apellido, mail, password;
        Long idRol;
        
        nombre = "Pedro";
        apellido = "Matinez";
        mail = "admin@example.com";
        password = "pedro123";
        idRol = 1L;
        
        assertThrows(MailYaRegistadoException.class,
                () -> { this.usuarioService.crearUsuario(nombre, apellido, mail, password, idRol);}
        );
        
    }
    
    
    @Test
    void testVerifStatusAdmin() {
        Rol adm, usuario;
        Usuario usr1, usr2;
        
        adm = rolService.encontrarPorNombre("Administrador");
        usuario = rolService.encontrarPorNombre("Usuario");
        
        usr1 = usuarioService.obtenerUsuariosPorRol(adm).getFirst();
        usr2 = usuarioService.obtenerUsuariosPorRol(usuario).getFirst();
        
        assertTrue(usuarioService.verifStatusAdmin(usr1.getId()));
        assertFalse(usuarioService.verifStatusAdmin(usr2.getId()));
        
        assertThrows(
                UsuarioNoExisteException.class,
                () -> { usuarioService.verifStatusAdmin(36985L); }
        );
    }
    
    @Test
    void TestEjecutarAccionFondos() {
        Usuario usr = new Usuario();
        double fondos, cantidad;
        
        fondos = 1500;
        cantidad = fondos / 3;
        
        usr.setNombre("Augusto");
        usr.setApellido("Santander");
        usr.setMail("hola852@example.com");
        usr.setPassword("pedro123");
        usr.setRol(rolService.encontrarPorId(1L));
        usr.setFondos(fondos);
        
        usuarioService.guardar(usr);
        
        usuarioService.ejecutarAccionFondos(usr, AccionAritmetica.SUMAR, cantidad);
        
        assertEquals(fondos + cantidad, usuarioService.encontrarPorId(usr.getId()).getFondos());
        
        fondos = usuarioService.encontrarPorId(usr.getId()).getFondos();
        cantidad *= 2;
        
        usuarioService.ejecutarAccionFondos(usr, AccionAritmetica.RESTAR, cantidad);
        
        assertEquals(fondos - cantidad, usuarioService.encontrarPorId(usr.getId()).getFondos());
    }
    
}


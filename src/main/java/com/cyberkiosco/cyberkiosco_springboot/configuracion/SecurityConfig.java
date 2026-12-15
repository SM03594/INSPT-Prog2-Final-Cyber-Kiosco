
package com.cyberkiosco.cyberkiosco_springboot.configuracion;

import com.cyberkiosco.cyberkiosco_springboot.security.LoginFailureHandler;
import com.cyberkiosco.cyberkiosco_springboot.security.LoginSuccessHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;


@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String ROL_ADMIN = "ADMINISTRADOR";

    private static final String[] RUTAS_PUBLICAS = {
        "/usuario/**",
        "/contacto",
        "/error",
        "/css/**",
        "/js/**",
        "/images/**"
    };

    private static final String[] RUTAS_ADMIN = {
        "/productos/seccion_crear_producto",
        "/productos/crear_producto",
        "/productos/cambiarStockProdContainer",
        "/productos/seccion_modif_producto/**",
        "/productos/producto_modificar/**",
        "/carrito/lista_compras/vista-admin"
    };
    
    @Autowired
    private LoginSuccessHandler loginSuccessHandler;
    
    @Autowired
    private LoginFailureHandler loginFailureHandler;
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity httpSec) throws Exception {
        this.configurarAutorizacion(httpSec);
        this.configurarLogin(httpSec);

        return httpSec.build();
    }

    private void configurarAutorizacion(HttpSecurity httpSec) throws Exception {
        httpSec.authorizeHttpRequests(auth -> {
            auth.requestMatchers(RUTAS_PUBLICAS).permitAll();
            auth.requestMatchers(RUTAS_ADMIN).hasRole(ROL_ADMIN);
            auth.anyRequest().authenticated();
        });
    }

    private void configurarLogin(HttpSecurity httpSec) throws Exception {
        httpSec.formLogin(form -> {
            form.loginPage("/usuario/login");
            form.loginProcessingUrl("/usuario/login/credenciales"); // a donde hace POST el form
            form.usernameParameter("mail");
            form.passwordParameter("password");
            form.successHandler(loginSuccessHandler);
            form.failureHandler(loginFailureHandler);
        });
    }
    
}

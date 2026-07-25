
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
    
    @Autowired
    private LoginSuccessHandler loginSuccessHandler;
    
    @Autowired
    private LoginFailureHandler loginFailureHandler;
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity httpSec) throws Exception {
        httpSec
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                        "/usuario/**",
                        "/contacto",
                        "/error",
                        "/css/**",
                        "/js/**",
                        "/images/**").permitAll()
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/usuario/login")
                .loginProcessingUrl("/usuario/login/credenciales") // a donde hace POST el form
                .usernameParameter("mail")
                .passwordParameter("password")
                .successHandler(loginSuccessHandler)
                .failureHandler(loginFailureHandler)
            );

        return httpSec.build();
    }
    
}

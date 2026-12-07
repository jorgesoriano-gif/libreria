package com.utp.libreria.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();   // RNF02: contraseñas con hash seguro
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(a -> a
                .requestMatchers("/css/**", "/js/**", "/login", "/error").permitAll()
                // Monitoreo: estado público; métricas y resto de actuator solo Administrador
                .requestMatchers(HttpMethod.GET, "/actuator/health").permitAll()
                .requestMatchers("/actuator/**").hasRole("ADMIN")
                // Panel principal y búsqueda global: cualquier usuario autenticado (el API filtra por rol)
                .requestMatchers(HttpMethod.GET, "/", "/api/busqueda-global").authenticated()
                // Productos: consulta solo lectura (GET /productos) para autenticados; creación/edición/estado (GET/POST/PUT/DELETE) solo Administrador
                .requestMatchers(HttpMethod.GET, "/productos").authenticated()
                .requestMatchers("/productos/**").hasRole("ADMIN")
                // Solo Administrador: categorías, usuarios y reportes (GET, POST, PUT, DELETE)
                .requestMatchers("/categorias/**", "/usuarios/**", "/reportes/**").hasRole("ADMIN")
                // Administrador e Inventario: stock, proveedores y compras (GET, POST, PUT, DELETE)
                .requestMatchers("/inventario/**", "/proveedores/**", "/compras/**").hasAnyRole("ADMIN", "INVENTARIO")
                // Vendedor y Administrador: clientes y ventas (GET, POST, PUT, DELETE)
                .requestMatchers("/clientes/**", "/ventas/**").hasAnyRole("ADMIN", "VENDEDOR")
                // Denegar por defecto todo lo demás si no está autenticado
                .anyRequest().authenticated())
            .formLogin(f -> f
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .failureHandler((request, response, ex) -> {
                    boolean inactivo = ex instanceof DisabledException;
                    response.sendRedirect(request.getContextPath() + "/login?" + (inactivo ? "inactivo" : "error"));
                }))
            .logout(l -> l
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID"));
        return http.build();
    }
}

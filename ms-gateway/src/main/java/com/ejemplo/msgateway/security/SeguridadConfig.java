package com.ejemplo.msgateway.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.MapReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import org.springframework.web.util.pattern.PathPatternParser;
import java.util.List;

@Configuration
@EnableWebFluxSecurity
public class SeguridadConfig {
    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    public CorsWebFilter cors() {
        var config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200", "http://127.0.0.1:4200"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        var source = new UrlBasedCorsConfigurationSource(new PathPatternParser());
        source.registerCorsConfiguration("/**", config);
        return new CorsWebFilter(source);
    }
    @Bean
    public MapReactiveUserDetailsService usuarios(
            @Value("${ADMIN_PASSWORD:admin-demo-2026}") String admin,
            @Value("${CLIENTE_PASSWORD:cliente-demo-2026}") String cliente) {
        var encoder = new BCryptPasswordEncoder();
        return new MapReactiveUserDetailsService(
            User.withUsername("admin").password("{bcrypt}" + encoder.encode(admin)).roles("ADMIN").build(),
            User.withUsername("cliente").password("{bcrypt}" + encoder.encode(cliente)).roles("CLIENTE").build()
        );
    }

    @Bean
    public SecurityWebFilterChain seguridad(ServerHttpSecurity http) {
        return http
            .csrf(ServerHttpSecurity.CsrfSpec::disable)
            .httpBasic(basic -> {})
            .authorizeExchange(reglas -> reglas
                .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .pathMatchers(HttpMethod.GET, "/inventario/disponibilidad").permitAll()
                .pathMatchers(HttpMethod.POST, "/inventario/reservas", "/ventas/invitado").permitAll()
                .pathMatchers(HttpMethod.DELETE, "/inventario/reservas/*").permitAll()
                .pathMatchers("/productos/tienda/opiniones/admin", "/productos/tienda/configuracion/admin").hasRole("ADMIN")
                .pathMatchers(HttpMethod.POST, "/productos/tienda/opiniones").hasAnyRole("ADMIN", "CLIENTE")
                .pathMatchers(HttpMethod.GET, "/ventas/mis-pedidos").hasAnyRole("ADMIN", "CLIENTE")
                .pathMatchers(HttpMethod.GET, "/productos", "/productos/**", "/categorias", "/categorias/**").permitAll()
                .pathMatchers(HttpMethod.POST, "/inventario/reservas", "/ventas/carrito").hasAnyRole("ADMIN", "CLIENTE")
                .pathMatchers(HttpMethod.DELETE, "/inventario/reservas/*").hasAnyRole("ADMIN", "CLIENTE")
                .pathMatchers("/sesion").authenticated()
                .anyExchange().hasRole("ADMIN"))
            .build();
    }
}
